package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.TagsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TagsService {
    // ✅ Các method mới sử dụng refId
    TagsDTO createTagByRefId(TagsDTO tagsDTO, String refId);
    TagsDTO updateTagByRefId(Integer tagId, TagsDTO tagsDTO, String refId);
    void deleteTagByRefId(Integer tagId, String refId);
    List<TagsDTO> getTagsByRefId(String refId);
    Page<Integer> getEmailIdsByTagAndRefId(Integer tagId, String refId, Pageable pageable);

    // ✅ Các method cũ - giữ lại để backward compatible
    @Deprecated
    TagsDTO createTag(TagsDTO tagsDTO);
    @Deprecated
    TagsDTO updateTag(Integer tagId, TagsDTO tagsDTO);
    @Deprecated
    void deleteTag(Integer tagId);
    @Deprecated
    List<TagsDTO> getTagsByUserId(Integer userId);
    @Deprecated
    Page<Integer> getEmailIdsByTag(Integer tagId, Pageable pageable);
}