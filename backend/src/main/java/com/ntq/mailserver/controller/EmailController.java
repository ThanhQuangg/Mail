package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.EmailsDTO;
import com.ntq.mailserver.dto.ForwardEmailRequest;
import com.ntq.mailserver.dto.UpdateEmailRequest;
import com.ntq.mailserver.dto.EmailAttachmentDTO;
import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.enums.Folder;
import com.ntq.mailserver.repository.EmailRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.CloudinaryService;
import com.ntq.mailserver.service.EmailService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/emails")
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class EmailController {

    @Autowired
    private EmailService emailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private EmailRepository emailRepository;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createEmail(
            @RequestPart(value = "senderId") String senderId,
            @RequestPart(value = "senderEmail") String senderEmail,
            @RequestPart(value = "subject") String subject,
            @RequestPart(value = "body") String body,
            @RequestPart(value = "toEmails", required = false) String toEmails, // Đổi thành String
            @RequestPart(value = "ccEmails", required = false) String ccEmails, // Đổi thành String
            @RequestPart(value = "bccEmails", required = false) String bccEmails, // Đổi thành String
            @RequestPart(value = "folder", required = false) String folder,
            @RequestPart(value = "isStarred", required = false) String isStarred,
            @RequestPart(value = "isDeleted", required = false) String isDeleted,
            @RequestPart(value = "isSpam", required = false) String isSpam,
            @RequestPart(value = "signatureId", required = false) String signatureId,
            @RequestPart(value = "scheduledAt", required = false) String scheduledAt,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
        try {
            System.out.println("Received request to create email");

            System.out.println("Parsed senderId: " + senderId);
            System.out.println("Parsed senderEmail: " + senderEmail);
            System.out.println("Parsed subject: " + subject);
            System.out.println("Parsed body: " + body);

            // Parse toEmails, ccEmails, bccEmails từ String thành List<String>
            List<String> toEmailsList = toEmails != null && !toEmails.isEmpty()
                    ? Arrays.asList(toEmails.split(","))
                    : new ArrayList<>();
            System.out.println("Parsed toEmails: " + toEmailsList);

            List<String> ccEmailsList = ccEmails != null && !ccEmails.isEmpty()
                    ? Arrays.asList(ccEmails.split(","))
                    : new ArrayList<>();
            System.out.println("Parsed ccEmails: " + ccEmailsList);

            List<String> bccEmailsList = bccEmails != null && !bccEmails.isEmpty()
                    ? Arrays.asList(bccEmails.split(","))
                    : new ArrayList<>();
            System.out.println("Parsed bccEmails: " + bccEmailsList);

            String folderValue = folder != null ? folder : "DRAFTS";
            System.out.println("Parsed folder: " + folderValue);

            String isStarredValue = isStarred != null ? isStarred : "false";
            System.out.println("Parsed isStarred: " + isStarredValue);

            String isDeletedValue = isDeleted != null ? isDeleted : "false";
            System.out.println("Parsed isDeleted: " + isDeletedValue);

            String isSpamValue = isSpam != null ? isSpam : "false";
            System.out.println("Parsed isSpam: " + isSpamValue);

            String signatureIdValue = signatureId != null ? signatureId : null;
            System.out.println("Parsed signatureId: " + signatureIdValue);

            String scheduledAtValue = scheduledAt != null ? scheduledAt : null;
            System.out.println("Parsed scheduledAt: " + scheduledAtValue);

            EmailsDTO emailsDTO = new EmailsDTO();
            emailsDTO.setSenderId(Integer.parseInt(senderId));
            emailsDTO.setSenderEmail(senderEmail);
            emailsDTO.setSubject(subject);
            emailsDTO.setBody(body);
            emailsDTO.setToEmails(toEmailsList);
            emailsDTO.setCcEmails(ccEmailsList);
            emailsDTO.setBccEmails(bccEmailsList);
            emailsDTO.setFolder(folderValue);
            emailsDTO.setIsStarred(Boolean.parseBoolean(isStarredValue));
            emailsDTO.setIsDeleted(Boolean.parseBoolean(isDeletedValue));
            emailsDTO.setIsSpam(Boolean.parseBoolean(isSpamValue));
            if (signatureIdValue != null) {
                emailsDTO.setSignatureId(Long.parseLong(signatureIdValue));
            }
            if (scheduledAtValue != null) {
                LocalDateTime localDateTime = LocalDateTime.parse(scheduledAtValue, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                emailsDTO.setScheduledAt(ZonedDateTime.of(localDateTime, ZoneId.of("Asia/Ho_Chi_Minh")));
            }

            if (attachments != null && !attachments.isEmpty()) {
                System.out.println("Processing " + attachments.size() + " attachments");
                List<EmailAttachmentDTO> attachmentDTOs = new ArrayList<>();
                for (MultipartFile file : attachments) {
                    EmailAttachmentDTO attachmentDTO = processAttachment(file);
                    attachmentDTOs.add(attachmentDTO);
                }
                emailsDTO.setAttachments(attachmentDTOs);
            } else {
                System.out.println("No attachments provided");
            }

            EmailsDTO createdEmail = emailsService.createEmail(emailsDTO);
            System.out.println("Email created successfully with emailId: " + createdEmail.getEmailId());
            return new ResponseEntity<>(createdEmail, HttpStatus.CREATED);



        } catch (NumberFormatException e) {
            System.out.println("Number format error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Định dạng số không hợp lệ: " + e.getMessage());
            errorResponse.put("debugInfo", "Ensure that 'senderId' and 'signatureId' are valid numbers.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (DateTimeParseException e) {
            System.out.println("Date parse error for scheduledAt: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Định dạng ngày không hợp lệ cho scheduledAt: " + e.getMessage());
            errorResponse.put("debugInfo", "scheduledAt must be in ISO format, e.g., '2025-05-21T09:00:00'.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (MultipartException e) {
            System.out.println("Multipart request error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Lỗi xử lý multipart request: " + e.getMessage());
            errorResponse.put("debugInfo", "Check multipart/form-data configuration and file sizes.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @PostMapping("/sync1")
    public ResponseEntity<?> syncEmails() {
        try {
            emailService.syncEmails1();
            return ResponseEntity.ok("Sync thành công");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Sync thất bại: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createEmail(@Valid @RequestBody EmailsDTO emailsDTO) {
        try {
            System.out.println("Received JSON request to create email: " + emailsDTO);
            EmailsDTO createdEmail = emailsService.createEmail(emailsDTO);
            System.out.println("Email created successfully with emailId: " + createdEmail.getEmailId());
            return new ResponseEntity<>(createdEmail, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "An unexpected error occurred: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(value = "/send-to-group", consumes = "multipart/form-data")
    public ResponseEntity<?> sendEmailToGroup(
            @RequestParam Integer groupId,
            @RequestPart("email") @Valid EmailsDTO emailsDTO,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
        try {
            System.out.println("Sending email to groupId: " + groupId);
            if (attachments != null && !attachments.isEmpty()) {
                System.out.println("Processing " + attachments.size() + " attachments");
                List<EmailAttachmentDTO> attachmentDTOs = new ArrayList<>();
                for (MultipartFile file : attachments) {
                    EmailAttachmentDTO attachmentDTO = processAttachment(file);
                    attachmentDTOs.add(attachmentDTO);
                }
                emailsDTO.setAttachments(attachmentDTOs);
            } else {
                System.out.println("No attachments provided for group email");
            }
            EmailsDTO sentEmail = emailsService.sendEmailToGroup(groupId, emailsDTO);
            System.out.println("Email sent to group successfully with emailId: " + sentEmail.getEmailId());
            return new ResponseEntity<>(sentEmail, HttpStatus.OK);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/send/miab")
    public ResponseEntity<EmailsDTO> sendEmailViaMIAB(@RequestBody EmailsDTO emailsDTO) {
        EmailsDTO sentEmail = emailService.sendEmailViaMIAB(emailsDTO);
        return ResponseEntity.ok(sentEmail);
    }

    @PostMapping(value = "/send/miab", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> sendEmailViaMIABWithAttachments(
            @RequestPart("email") @Valid EmailsDTO emailsDTO,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
        try {
            System.out.println("Sending email via MIAB with attachments");

            // Xử lý attachments nếu có
            if (attachments != null && !attachments.isEmpty()) {
                System.out.println("Processing " + attachments.size() + " attachments");
                List<EmailAttachmentDTO> attachmentDTOs = new ArrayList<>();
                for (MultipartFile file : attachments) {
                    EmailAttachmentDTO attachmentDTO = processAttachment(file);
                    attachmentDTOs.add(attachmentDTO);
                }
                emailsDTO.setAttachments(attachmentDTOs);
            }

            EmailsDTO sentEmail = emailService.sendEmailViaMIAB(emailsDTO);
            System.out.println("Email sent successfully via MIAB");
            return new ResponseEntity<>(sentEmail, HttpStatus.OK);

        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{emailId}/forward")
    public ResponseEntity<?> forwardEmail(
            @PathVariable Integer emailId,
            @Valid @RequestBody ForwardEmailRequest forwardRequest) {
        try {
            System.out.println("Forwarding email with emailId: " + emailId);
            emailsService.forwardEmail(emailId, forwardRequest);
            System.out.println("Email forwarded successfully");
            return new ResponseEntity<>("Email forwarded successfully", HttpStatus.OK);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "An unexpected error occurred: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{emailId}")
    public ResponseEntity<?> updateEmail(
            @PathVariable Integer emailId,
            @RequestBody UpdateEmailRequest updateRequest) {
        try {
            System.out.println("Updating email with emailId: " + emailId);
            EmailsDTO updatedEmail = emailsService.updateEmail(emailId, updateRequest);
            System.out.println("Email updated successfully with emailId: " + updatedEmail.getEmailId());
            return ResponseEntity.ok(updatedEmail);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/counts")
    public ResponseEntity<?> getEmailCounts(@AuthenticationPrincipal String refId) {
        try {
            System.out.println("Fetching email counts for refId: " + refId);
            Map<String, Long> counts = emailsService.getEmailCountsByRefId(refId);
            System.out.println("Email counts retrieved: " + counts);
            return ResponseEntity.ok(counts);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadEmailCount(
            @RequestParam String folder,
            @AuthenticationPrincipal String refId) {
        try {
            System.out.println("Fetching unread email count for refId: " + refId + ", folder: " + folder);
            Long count = emailsService.getUnreadEmailCountByRefId(refId, folder);
            System.out.println("Unread email count retrieved: " + count);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @DeleteMapping("/{emailId}")
    public ResponseEntity<?> deleteEmail(@PathVariable Integer emailId) {
        try {
            System.out.println("Deleting email with emailId: " + emailId);
            emailsService.deleteEmail(emailId);
            System.out.println("Email deleted successfully");
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/{emailId}")
    public ResponseEntity<?> getEmailById(@PathVariable Integer emailId) {
        try {
            System.out.println("Fetching email with emailId: " + emailId);
            EmailsDTO email = emailsService.getEmailById(emailId);
            System.out.println("Email retrieved successfully: " + email);
            return new ResponseEntity<>(email, HttpStatus.OK);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @GetMapping
    public ResponseEntity<Page<EmailsDTO>> getEmailsByFolder(
            @RequestParam String folder,
            Pageable pageable,
            @AuthenticationPrincipal String refId
    ) {
        return ResponseEntity.ok(
                emailsService.getEmailsByRefIdAndFolder(refId, folder, pageable)
        );
    }


    @PostMapping("/{emailId}/send")
    public ResponseEntity<?> sendEmail(@PathVariable Integer emailId) {
        try {
            System.out.println("Sending email with emailId: " + emailId);
            emailsService.sendEmail(emailId);
            System.out.println("Email sent successfully");
            return new ResponseEntity<>("Email sent successfully", HttpStatus.OK);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "An unexpected error occurred: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @PostMapping(value = "/schedule", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> scheduleEmail(
            @RequestPart("email") @Valid EmailsDTO emailsDTO,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
        try {
            System.out.println("Scheduling email: " + emailsDTO);
            if (attachments != null && !attachments.isEmpty()) {
                System.out.println("Processing " + attachments.size() + " attachments");
                List<EmailAttachmentDTO> attachmentDTOs = new ArrayList<>();
                for (MultipartFile file : attachments) {
                    EmailAttachmentDTO attachmentDTO = processAttachment(file);
                    attachmentDTOs.add(attachmentDTO);
                }
                emailsDTO.setAttachments(attachmentDTOs);
            } else {
                System.out.println("No attachments provided for scheduled email");
            }
            EmailsDTO scheduledEmail = emailsService.scheduleEmail(emailsDTO);
            System.out.println("Email scheduled successfully with emailId: " + scheduledEmail.getEmailId());
            return new ResponseEntity<>(scheduledEmail, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("debugInfo", "A runtime error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
            errorResponse.put("debugInfo", "An unexpected error occurred. Check server logs for details.");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{emailId}/read")
    public ResponseEntity<?> markEmailAsRead(
            @PathVariable Integer emailId,
            @RequestParam Boolean isRead) {
        try {
            System.out.println("Marking email with emailId: " + emailId + " as read: " + isRead);
            EmailsDTO updatedEmail = emailsService.markEmailAsRead(emailId, isRead);
            System.out.println("Email read status updated successfully with emailId: " + updatedEmail.getEmailId());
            return ResponseEntity.ok(updatedEmail);
        } catch (RuntimeException e) {
            System.out.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    private String extractRefIdFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No cookies found"
            );
        }

        return Arrays.stream(request.getCookies())
                .filter(c -> "refId".equals(c.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "refId cookie not found"
                        )
                );
    }


    private EmailAttachmentDTO processAttachment(MultipartFile file) {
        try {
            String contentType = file.getContentType();
            String fileName = file.getOriginalFilename();
            long fileSize = file.getSize();

            System.out.println("Initial processing: filename=" + fileName + ", contentType=" + contentType + ", size=" + fileSize);

            // Xác định contentType dựa trên phần mở rộng file
            boolean isImage = contentType != null && contentType.startsWith("image/");
            if (contentType == null || contentType.equals("application/octet-stream") || contentType.isEmpty()) {
                if (fileName != null) {
                    String lowerCaseFileName = fileName.toLowerCase();
                    System.out.println("Determining contentType based on extension for file: " + fileName);
                    if (lowerCaseFileName.endsWith(".jpg") || lowerCaseFileName.endsWith(".jpeg")) {
                        contentType = "image/jpeg";
                        isImage = true;
                    } else if (lowerCaseFileName.endsWith(".png")) {
                        contentType = "image/png";
                        isImage = true;
                    } else if (lowerCaseFileName.endsWith(".gif")) {
                        contentType = "image/gif";
                        isImage = true;
                    } else if (lowerCaseFileName.endsWith(".pdf")) {
                        contentType = "application/pdf";
                        isImage = false;
                    } else if (lowerCaseFileName.endsWith(".txt")) {
                        contentType = "text/plain";
                        isImage = false;
                    } else if (lowerCaseFileName.endsWith(".doc") || lowerCaseFileName.endsWith(".docx")) {
                        contentType = "application/msword";
                        isImage = false;
                    } else if (lowerCaseFileName.endsWith(".xls") || lowerCaseFileName.endsWith(".xlsx")) {
                        contentType = "application/vnd.ms-excel";
                        isImage = false;
                    } else {
                        contentType = "application/octet-stream";
                        isImage = false;
                        System.out.println("Warning: File " + fileName + " has unsupported extension, treated as octet-stream.");
                    }
                } else {
                    contentType = "application/octet-stream";
                    isImage = false;
                    System.out.println("Warning: File name is null, treated as octet-stream.");
                }
            }

            System.out.println("Final determined contentType=" + contentType + ", isImage=" + isImage);

            // Upload file lên Cloudinary
            Map<String, Object> uploadResult;
            try {
                uploadResult = cloudinaryService.uploadFile(file, isImage);
            } catch (Exception e) {
                System.out.println("Cloudinary upload failed: " + e.getMessage());
                throw new RuntimeException("Lỗi khi upload tệp lên Cloudinary: " + e.getMessage());
            }
            String fileUrl = cloudinaryService.getFileUrl(uploadResult);

            System.out.println("Upload result: fileUrl=" + fileUrl);

            EmailAttachmentDTO attachmentDTO = new EmailAttachmentDTO();
            attachmentDTO.setFileName(fileName);
            attachmentDTO.setFileUrl(fileUrl);
            attachmentDTO.setFileType(contentType);
            attachmentDTO.setFileSize(fileSize);
            attachmentDTO.setInline(isImage);
            attachmentDTO.setCid("image_" + UUID.randomUUID().toString());

            System.out.println("AttachmentDTO created: " + attachmentDTO);

            return attachmentDTO;
        } catch (Exception e) {
            System.out.println("Unexpected error processing attachment: " + e.getMessage());
            throw new RuntimeException("Lỗi không mong muốn khi xử lý tệp: " + e.getMessage());
        }
    }
}