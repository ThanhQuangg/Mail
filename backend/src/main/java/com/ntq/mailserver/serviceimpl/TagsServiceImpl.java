package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.TagsDTO;
import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.entity.Tags;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.EmailRepository;
import com.ntq.mailserver.repository.TagsRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.TagsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TagsServiceImpl implements TagsService {

    @Autowired
    private TagsRepository tagsRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailRepository emailRepository;

    // ========== METHODS MỚI SỬ DỤNG REFID ==========

    @Override
    public TagsDTO createTagByRefId(TagsDTO tagsDTO, String refId) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        // Kiểm tra xem tag name đã tồn tại cho user này chưa
        if (tagsRepository.existsByUser_UserIdAndTagName(user.getUserId(), tagsDTO.getTagName())) {
            throw new RuntimeException("Tag name already exists for this user: " + tagsDTO.getTagName());
        }

        Tags tag = new Tags();
        tag.setUser(user);
        tag.setTagName(tagsDTO.getTagName());
        tag.setKeyword(tagsDTO.getKeyword());

        Tags savedTag = tagsRepository.save(tag);
        return toDTO(savedTag);
    }

    @Override
    public TagsDTO updateTagByRefId(Integer tagId, TagsDTO tagsDTO, String refId) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));

        // Kiểm tra quyền sở hữu
        if (!tag.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("You do not have permission to update this tag");
        }

        // Kiểm tra xem tag name mới đã tồn tại chưa
        if (!tag.getTagName().equals(tagsDTO.getTagName()) &&
                tagsRepository.existsByUser_UserIdAndTagName(user.getUserId(), tagsDTO.getTagName())) {
            throw new RuntimeException("Tag name already exists for this user: " + tagsDTO.getTagName());
        }

        tag.setTagName(tagsDTO.getTagName());
        tag.setKeyword(tagsDTO.getKeyword());

        Tags updatedTag = tagsRepository.save(tag);
        return toDTO(updatedTag);
    }

    @Override
    public void deleteTagByRefId(Integer tagId, String refId) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));

        // Kiểm tra quyền sở hữu
        if (!tag.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("You do not have permission to delete this tag");
        }

        tagsRepository.delete(tag);
    }

    @Override
    public List<TagsDTO> getTagsByRefId(String refId) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        return tagsRepository.findByUser_UserId(user.getUserId()).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Integer> getEmailIdsByTagAndRefId(Integer tagId, String refId, Pageable pageable) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));

        // Kiểm tra quyền sở hữu
        if (!tag.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("You do not have permission to view this tag");
        }

        String keyword = tag.getKeyword();
        if (keyword == null || keyword.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // Lấy tất cả email của user
        List<Emails> allEmails = emailRepository.findBySender_UserId(user.getUserId());
        allEmails.addAll(emailRepository.findByRecipients_RecipientEmail(user.getEmail()));

        // Lọc email theo từ khóa
        List<Integer> matchingEmailIds = allEmails.stream()
                .filter(email -> (email.getSubject() != null && email.getSubject().toLowerCase().contains(keyword.toLowerCase())) ||
                        (email.getBody() != null && email.getBody().toLowerCase().contains(keyword.toLowerCase())))
                .map(Emails::getEmailId)
                .sorted()
                .collect(Collectors.toList());

        // Áp dụng phân trang
        int pageSize = pageable.getPageSize();
        int currentPage = pageable.getPageNumber();
        int startItem = currentPage * pageSize;
        int endItem = Math.min(startItem + pageSize, matchingEmailIds.size());

        List<Integer> paginatedList = matchingEmailIds.subList(
                Math.min(startItem, matchingEmailIds.size()),
                endItem
        );

        return new PageImpl<>(paginatedList, pageable, matchingEmailIds.size());
    }

    // ========== METHODS CŨ - GIỮ LẠI ĐỂ BACKWARD COMPATIBLE ==========

    @Override
    @Deprecated
    public TagsDTO createTag(TagsDTO tagsDTO) {
        Users user = userRepository.findById(tagsDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + tagsDTO.getUserId()));

        if (tagsRepository.existsByUser_UserIdAndTagName(tagsDTO.getUserId(), tagsDTO.getTagName())) {
            throw new RuntimeException("Tag name already exists for this user: " + tagsDTO.getTagName());
        }

        Tags tag = new Tags();
        tag.setUser(user);
        tag.setTagName(tagsDTO.getTagName());
        tag.setKeyword(tagsDTO.getKeyword());

        Tags savedTag = tagsRepository.save(tag);
        return toDTO(savedTag);
    }

    @Override
    @Deprecated
    public TagsDTO updateTag(Integer tagId, TagsDTO tagsDTO) {
        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));

        if (!tag.getUser().getUserId().equals(tagsDTO.getUserId())) {
            throw new RuntimeException("You do not have permission to update this tag");
        }

        if (!tag.getTagName().equals(tagsDTO.getTagName()) &&
                tagsRepository.existsByUser_UserIdAndTagName(tagsDTO.getUserId(), tagsDTO.getTagName())) {
            throw new RuntimeException("Tag name already exists for this user: " + tagsDTO.getTagName());
        }

        tag.setTagName(tagsDTO.getTagName());
        tag.setKeyword(tagsDTO.getKeyword());

        Tags updatedTag = tagsRepository.save(tag);
        return toDTO(updatedTag);
    }

    @Override
    @Deprecated
    public void deleteTag(Integer tagId) {
        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));
        tagsRepository.delete(tag);
    }

    @Override
    @Deprecated
    public List<TagsDTO> getTagsByUserId(Integer userId) {
        return tagsRepository.findByUser_UserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Deprecated
    public Page<Integer> getEmailIdsByTag(Integer tagId, Pageable pageable) {
        Tags tag = tagsRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found with ID: " + tagId));

        String keyword = tag.getKeyword();
        if (keyword == null || keyword.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        List<Emails> allEmails = emailRepository.findBySender_UserId(tag.getUser().getUserId());
        allEmails.addAll(emailRepository.findByRecipients_RecipientEmail(tag.getUser().getEmail()));

        List<Integer> matchingEmailIds = allEmails.stream()
                .filter(email -> (email.getSubject() != null && email.getSubject().toLowerCase().contains(keyword.toLowerCase())) ||
                        (email.getBody() != null && email.getBody().toLowerCase().contains(keyword.toLowerCase())))
                .map(Emails::getEmailId)
                .sorted()
                .collect(Collectors.toList());

        int pageSize = pageable.getPageSize();
        int currentPage = pageable.getPageNumber();
        int startItem = currentPage * pageSize;
        int endItem = Math.min(startItem + pageSize, matchingEmailIds.size());

        List<Integer> paginatedList = matchingEmailIds.subList(
                Math.min(startItem, matchingEmailIds.size()),
                endItem
        );

        return new PageImpl<>(paginatedList, pageable, matchingEmailIds.size());
    }

    // ========== HELPER METHOD ==========

    private TagsDTO toDTO(Tags tag) {
        TagsDTO dto = new TagsDTO();
        dto.setTagId(tag.getTagId());
        dto.setUserId(tag.getUser().getUserId());
        dto.setTagName(tag.getTagName());
        dto.setKeyword(tag.getKeyword());
        return dto;
    }
}