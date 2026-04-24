package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.TagsDTO;
import com.ntq.mailserver.service.TagsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagsController {

    @Autowired
    private TagsService tagsService;

    // ✅ Tạo tag - lấy user từ cookie
    @PostMapping
    public ResponseEntity<TagsDTO> createTag(
            @RequestBody TagsDTO tagsDTO,
            @AuthenticationPrincipal String refId) {
        TagsDTO createdTag = tagsService.createTagByRefId(tagsDTO, refId);
        return ResponseEntity.ok(createdTag);
    }

    // ✅ Cập nhật tag
    @PutMapping("/{tagId}")
    public ResponseEntity<TagsDTO> updateTag(
            @PathVariable Integer tagId,
            @RequestBody TagsDTO tagsDTO,
            @AuthenticationPrincipal String refId) {
        TagsDTO updatedTag = tagsService.updateTagByRefId(tagId, tagsDTO, refId);
        return ResponseEntity.ok(updatedTag);
    }

    // ✅ Xóa tag
    @DeleteMapping("/{tagId}")
    public ResponseEntity<Void> deleteTag(
            @PathVariable Integer tagId,
            @AuthenticationPrincipal String refId) {
        tagsService.deleteTagByRefId(tagId, refId);
        return ResponseEntity.ok().build();
    }

    // ✅ Lấy tất cả tags của user hiện tại - ENDPOINT MỚI
    @GetMapping("/me")
    public ResponseEntity<List<TagsDTO>> getMyTags(@AuthenticationPrincipal String refId) {
        List<TagsDTO> tags = tagsService.getTagsByRefId(refId);
        return ResponseEntity.ok(tags);
    }

    // ✅ Giữ endpoint cũ để backward compatible (nếu cần)
    @GetMapping("/user/{userId}")
    @Deprecated
    public ResponseEntity<List<TagsDTO>> getTagsByUserId(@PathVariable Integer userId) {
        List<TagsDTO> tags = tagsService.getTagsByUserId(userId);
        return ResponseEntity.ok(tags);
    }

    // ✅ Lấy email IDs theo tag
    @GetMapping("/{tagId}/emails")
    public ResponseEntity<Page<Integer>> getEmailIdsByTag(
            @PathVariable Integer tagId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String refId) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Integer> emailIds = tagsService.getEmailIdsByTagAndRefId(tagId, refId, pageable);
        return ResponseEntity.ok(emailIds);
    }
}