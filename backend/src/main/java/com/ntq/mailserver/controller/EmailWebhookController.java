//package com.ntq.mailserver.controller;
//
//import com.cloudinary.Cloudinary;
//import com.cloudinary.utils.ObjectUtils;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.ntq.mailserver.dto.EmailsDTO;
//import com.ntq.mailserver.dto.EmailAttachmentDTO;
//import com.ntq.mailserver.entity.EmailAliases;
//import com.ntq.mailserver.entity.Users;
//import com.ntq.mailserver.repository.EmailAliasesRepository;
//import com.ntq.mailserver.repository.UserRepository;
//import com.ntq.mailserver.service.EmailService;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//import org.springframework.web.multipart.support.StandardMultipartHttpServletRequest;
//
//import java.io.BufferedReader;
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.time.ZonedDateTime;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/api/emails")
//@CrossOrigin(origins = "*", allowCredentials = "false")
//public class EmailWebhookController {
//
//    @Autowired
//    private EmailService emailsService;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private EmailAliasesRepository emailAliasesRepository;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private Cloudinary cloudinary; // Inject Cloudinary
//
//    @PostMapping(value = "/inbound", consumes = {"application/json", "multipart/form-data", "application/x-www-form-urlencoded"})
//    public ResponseEntity<String> handleInboundEmail(HttpServletRequest request) {
//        try {
//            System.out.println("=== Start Processing Webhook ===");
//            System.out.println("Received webhook request at /api/emails/inbound");
//
//            String contentType = request.getContentType();
//            System.out.println("Content-Type: " + contentType);
//
//            System.out.println("=== Request Headers ===");
//            Enumeration<String> headerNames = request.getHeaderNames();
//            while (headerNames.hasMoreElements()) {
//                String headerName = headerNames.nextElement();
//                System.out.println(headerName + ": " + request.getHeader(headerName));
//            }
//
//            String sender = null;
//            String to = null;
//            String subject = null;
//            String body = null;
//            LocalDateTime sentAt = null;
//            List<EmailAttachmentDTO> attachmentDTOs = new ArrayList<>();
//            Integer parentEmailId = null;
//
//            if (contentType != null && contentType.contains("application/json")) {
//                System.out.println("Processing payload as application/json");
//                StringBuilder rawPayload = new StringBuilder();
//                try (BufferedReader reader = request.getReader()) {
//                    String line;
//                    while ((line = reader.readLine()) != null) {
//                        rawPayload.append(line);
//                    }
//                }
//                System.out.println("Full raw payload from Mailgun: " + rawPayload);
//
//                Map<String, Object> payload = objectMapper.readValue(rawPayload.toString(), HashMap.class);
//                System.out.println("Parsed JSON payload: " + objectMapper.writeValueAsString(payload));
//
//                Map<String, Object> message = (Map<String, Object>) payload.get("message");
//                if (message == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'message' field is missing in payload");
//                }
//
//                Map<String, Object> headers = (Map<String, Object>) message.get("headers");
//                if (headers == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'headers' field is missing in payload");
//                }
//
//                sender = (String) headers.get("from");
//                if (sender == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'from' header is missing in payload");
//                }
//                if (sender.contains("<")) {
//                    sender = sender.substring(sender.indexOf("<") + 1, sender.indexOf(">"));
//                }
//                System.out.println("Extracted sender: " + sender);
//
//                subject = (String) headers.get("subject");
//                if (subject == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'subject' header is missing in payload");
//                }
//                System.out.println("Extracted subject: " + subject);
//
//                to = (String) headers.get("to");
//                if (to == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'to' header is missing in payload");
//                }
//                if (to.contains("<")) {
//                    to = to.substring(to.indexOf("<") + 1, to.indexOf(">"));
//                }
//                System.out.println("Extracted recipient: " + to);
//
//                String bodyHtml = (String) message.get("body-html");
//                String bodyPlain = (String) message.get("body-plain");
//                body = bodyHtml != null && !bodyHtml.trim().isEmpty() ? bodyHtml : (bodyPlain != null ? bodyPlain : "No body available");
//                System.out.println("Extracted body: " + body);
//
//                String timestampStr = (String) payload.get("timestamp");
//                if (timestampStr == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'timestamp' field is missing in payload");
//                }
//                long unixTimestamp = Long.parseLong(timestampStr);
//                ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(unixTimestamp), ZoneId.of("Asia/Ho_Chi_Minh"));
//                sentAt = zonedDateTime.toLocalDateTime();
//                System.out.println("Parsed SentAt (Vietnam time): " + sentAt);
//
//                List<Map<String, Object>> attachments = (List<Map<String, Object>>) message.get("attachments");
//                if (attachments != null) {
//                    Map<String, Object> storage = (Map<String, Object>) payload.get("storage");
//                    List<String> storageUrls = storage != null ? (List<String>) storage.get("url") : null;
//                    String fileUrl = storageUrls != null && !storageUrls.isEmpty() ? storageUrls.get(0) : null;
//                    for (Map<String, Object> attachment : attachments) {
//                        EmailAttachmentDTO dto = new EmailAttachmentDTO();
//                        dto.setFileName((String) attachment.get("filename"));
//                        dto.setFileType((String) attachment.get("content-type"));
//                        dto.setFileSize(attachment.get("size") != null ? Long.parseLong(attachment.get("size").toString()) : 0L);
//                        dto.setFileUrl(fileUrl);
//                        dto.setInline(true);
//                        dto.setCid("image_" + UUID.randomUUID().toString());
//                        attachmentDTOs.add(dto);
//                    }
//                    System.out.println("Extracted attachments from JSON: " + attachmentDTOs);
//                }
//
//                Map<String, Object> userVariables = (Map<String, Object>) payload.get("user-variables");
//                if (userVariables != null && userVariables.containsKey("parentEmailId")) {
//                    parentEmailId = Integer.parseInt(userVariables.get("parentEmailId").toString());
//                }
//                System.out.println("Extracted parentEmailId: " + parentEmailId);
//
//            } else if (contentType != null && contentType.contains("multipart/form-data")) {
//                System.out.println("Processing payload as multipart/form-data");
//                StandardMultipartHttpServletRequest multipartRequest = new StandardMultipartHttpServletRequest(request);
//
//                System.out.println("=== Form Data Parts ===");
//                multipartRequest.getParameterMap().forEach((key, values) -> {
//                    System.out.println(key + ": " + Arrays.toString(values));
//                });
//
//                sender = multipartRequest.getParameter("from");
//                if (sender == null) {
//                    sender = multipartRequest.getParameter("From");
//                }
//                if (sender != null && sender.contains("<")) {
//                    sender = sender.substring(sender.indexOf("<") + 1, sender.indexOf(">"));
//                }
//                if (sender == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'from' field is missing in multipart payload");
//                }
//                System.out.println("Extracted sender: " + sender);
//
//                subject = multipartRequest.getParameter("subject");
//                if (subject == null) {
//                    subject = multipartRequest.getParameter("Subject");
//                }
//                if (subject == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'subject' field is missing in multipart payload");
//                }
//                System.out.println("Extracted subject: " + subject);
//
//                to = multipartRequest.getParameter("to");
//                if (to == null) {
//                    to = multipartRequest.getParameter("To");
//                }
//                if (to == null) {
//                    to = multipartRequest.getParameter("recipient");
//                }
//                if (to != null && to.contains("<")) {
//                    to = to.substring(to.indexOf("<") + 1, to.indexOf(">"));
//                }
//                if (to == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'to' field is missing in multipart payload");
//                }
//                System.out.println("Extracted recipient: " + to);
//
//                String bodyHtml = multipartRequest.getParameter("body-html");
//                String bodyPlain = multipartRequest.getParameter("body-plain");
//                String strippedText = multipartRequest.getParameter("stripped-text");
//                body = bodyHtml != null && !bodyHtml.trim().isEmpty() ? bodyHtml : (bodyPlain != null ? bodyPlain : strippedText);
//                if (body == null) body = "No body available";
//                System.out.println("Extracted body: " + body);
//
//                String timestampStr = multipartRequest.getParameter("timestamp");
//                if (timestampStr == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'timestamp' field is missing in multipart payload");
//                }
//                long unixTimestamp = Long.parseLong(timestampStr);
//                ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(unixTimestamp), ZoneId.of("Asia/Ho_Chi_Minh"));
//                sentAt = zonedDateTime.toLocalDateTime();
//                System.out.println("Parsed SentAt (Vietnam time): " + sentAt);
//
//                System.out.println("=== Processing Attachments ===");
//                Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
//                fileMap.forEach((key, file) -> {
//                    System.out.println("Attachment found: " + key);
//                    System.out.println("File name: " + file.getOriginalFilename());
//                    System.out.println("Content type: " + file.getContentType());
//                    System.out.println("Size: " + file.getSize());
//
//                    EmailAttachmentDTO dto = new EmailAttachmentDTO();
//                    dto.setFileName(file.getOriginalFilename());
//                    dto.setFileType(file.getContentType());
//                    dto.setFileSize(file.getSize());
//                    try {
//                        // Upload file lên Cloudinary
//                        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
//                                "resource_type", "auto"
//                        ));
//                        String fileUrl = (String) uploadResult.get("url");
//                        dto.setFileUrl(fileUrl);
//                        System.out.println("Uploaded to Cloudinary: " + fileUrl);
//                    } catch (Exception e) {
//                        System.err.println("Error uploading to Cloudinary: " + e.getMessage());
//                        e.printStackTrace();
//                        dto.setFileUrl("https://placeholder-url.com/" + file.getOriginalFilename()); // Fallback
//                    }
//                    dto.setInline(true);
//                    dto.setCid("image_" + UUID.randomUUID().toString());
//                    attachmentDTOs.add(dto);
//                });
//                System.out.println("Extracted attachments from multipart: " + attachmentDTOs);
//
//                String parentEmailIdStr = multipartRequest.getParameter("parentEmailId");
//                if (parentEmailIdStr != null) {
//                    parentEmailId = Integer.parseInt(parentEmailIdStr);
//                }
//                System.out.println("Extracted parentEmailId: " + parentEmailId);
//
//            } else if (contentType != null && contentType.contains("application/x-www-form-urlencoded")) {
//                System.out.println("Processing payload as application/x-www-form-urlencoded");
//                Map<String, String[]> parameterMap = request.getParameterMap();
//                System.out.println("=== Form Parameters ===");
//                parameterMap.forEach((key, values) -> {
//                    System.out.println(key + ": " + Arrays.toString(values));
//                });
//
//                sender = parameterMap.get("from") != null ? parameterMap.get("from")[0] : null;
//                if (sender == null) {
//                    sender = parameterMap.get("From") != null ? parameterMap.get("From")[0] : null;
//                }
//                if (sender != null && sender.contains("<")) {
//                    sender = sender.substring(sender.indexOf("<") + 1, sender.indexOf(">"));
//                }
//                if (sender == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'from' field is missing in payload");
//                }
//                System.out.println("Extracted sender: " + sender);
//
//                subject = parameterMap.get("subject") != null ? parameterMap.get("subject")[0] : null;
//                if (subject == null) {
//                    subject = parameterMap.get("Subject") != null ? parameterMap.get("Subject")[0] : null;
//                }
//                if (subject == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'subject' field is missing in payload");
//                }
//                System.out.println("Extracted subject: " + subject);
//
//                to = parameterMap.get("to") != null ? parameterMap.get("to")[0] : null;
//                if (to == null) {
//                    to = parameterMap.get("To") != null ? parameterMap.get("To")[0] : null;
//                }
//                if (to == null) {
//                    to = parameterMap.get("recipient") != null ? parameterMap.get("recipient")[0] : null;
//                }
//                if (to != null && to.contains("<")) {
//                    to = to.substring(to.indexOf("<") + 1, to.indexOf(">"));
//                }
//                if (to == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'to' field is missing in payload");
//                }
//                System.out.println("Extracted recipient: " + to);
//
//                String bodyHtml = parameterMap.get("body-html") != null ? parameterMap.get("body-html")[0] : null;
//                String bodyPlain = parameterMap.get("body-plain") != null ? parameterMap.get("body-plain")[0] : null;
//                String strippedText = parameterMap.get("stripped-text") != null ? parameterMap.get("stripped-text")[0] : null;
//                body = bodyHtml != null && !bodyHtml.trim().isEmpty() ? bodyHtml : (bodyPlain != null ? bodyPlain : (strippedText != null ? strippedText : "No body available"));
//                System.out.println("Extracted body: " + body);
//
//                String timestampStr = parameterMap.get("timestamp") != null ? parameterMap.get("timestamp")[0] : null;
//                if (timestampStr == null) {
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                            .body("Error: 'timestamp' field is missing in payload");
//                }
//                long unixTimestamp = Long.parseLong(timestampStr);
//                ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(unixTimestamp), ZoneId.of("Asia/Ho_Chi_Minh"));
//                sentAt = zonedDateTime.toLocalDateTime();
//                System.out.println("Parsed SentAt (Vietnam time): " + sentAt);
//
//                // Xử lý attachments (nếu có trong form-urlencoded, thường không phổ biến)
//                String[] attachmentNames = parameterMap.get("attachment") != null ? parameterMap.get("attachment") : new String[0];
//                for (String attachmentName : attachmentNames) {
//                    EmailAttachmentDTO dto = new EmailAttachmentDTO();
//                    dto.setFileName(attachmentName);
//                    dto.setFileType("application/octet-stream"); // Giả định nếu không có type
//                    dto.setFileSize(0L); // Giả định nếu không có size
//                    dto.setFileUrl("https://placeholder-url.com/" + attachmentName); // Fallback
//                    dto.setInline(true);
//                    dto.setCid("image_" + UUID.randomUUID().toString());
//                    attachmentDTOs.add(dto);
//                }
//                System.out.println("Extracted attachments from form-urlencoded: " + attachmentDTOs);
//
//                String parentEmailIdStr = parameterMap.get("parentEmailId") != null ? parameterMap.get("parentEmailId")[0] : null;
//                if (parentEmailIdStr != null) {
//                    parentEmailId = Integer.parseInt(parentEmailIdStr);
//                }
//                System.out.println("Extracted parentEmailId: " + parentEmailId);
//
//            } else {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body("Error: Unsupported Content-Type: " + contentType);
//            }
//
//            System.out.println("=== Validating Sender and Recipient ===");
//            if (to.equalsIgnoreCase(sender)) {
//                System.out.println("Skipping INBOX save because recipient email is the same as sender email: " + to);
//                return ResponseEntity.ok("Email processed (skipped saving to INBOX because recipient is sender)");
//            }
//
//            Users recipient = userRepository.findByEmail(to).orElse(null);
//            if (recipient == null) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body("Error: Recipient not found: " + to);
//            }
//            Integer recipientId = recipient.getUserId();
//            System.out.println("Recipient ID: " + recipientId);
//
//            Users senderUser = userRepository.findByEmail(sender).orElse(null);
//            Integer senderId = senderUser != null ? senderUser.getUserId() : null;
//            if (senderId == null) {
//                Optional<EmailAliases> senderAlias = emailAliasesRepository.findByAliasEmail(sender);
//                senderId = senderAlias.map(alias -> alias.getUser().getUserId()).orElse(null);
//            }
//            System.out.println("Sender ID: " + senderId);
//
//            if (senderId != null && senderId.equals(recipientId)) {
//                System.out.println("Skipping INBOX save because recipient user_id is the same as sender user_id: " + to);
//                return ResponseEntity.ok("Email processed (skipped saving to INBOX for sender)");
//            }
//
//            if (parentEmailId != null) {
//                System.out.println("Fetching parent email with ID: " + parentEmailId);
//                EmailsDTO originalEmailDTO = emailsService.getEmailById(parentEmailId);
//                if (originalEmailDTO != null && originalEmailDTO.getAttachments() != null) {
//                    List<EmailAttachmentDTO> newAttachmentDTOs = originalEmailDTO.getAttachments().stream().map(attachment -> {
//                        EmailAttachmentDTO dto = new EmailAttachmentDTO();
//                        dto.setFileName(attachment.getFileName());
//                        dto.setFileUrl(attachment.getFileUrl());
//                        dto.setFileType(attachment.getFileType());
//                        dto.setFileSize(attachment.getFileSize());
//                        dto.setInline(attachment.getInline());
//                        dto.setCid(attachment.getCid());
//                        return dto;
//                    }).collect(Collectors.toList());
//                    attachmentDTOs.addAll(newAttachmentDTOs);
//                    System.out.println("Copied attachments from parent email: " + attachmentDTOs);
//                }
//            }
//
//            System.out.println("=== Creating EmailsDTO ===");
//            EmailsDTO emailsDTO = new EmailsDTO();
//            emailsDTO.setSenderId(recipientId);
//            emailsDTO.setSenderEmail(sender);
//            emailsDTO.setSubject(subject);
//            emailsDTO.setBody(body);
//            emailsDTO.setFolder("INBOX");
//            emailsDTO.setSentAt(sentAt);
//            emailsDTO.setCreatedAt(LocalDateTime.now());
//            emailsDTO.setToEmails(List.of(to));
//            emailsDTO.setAttachments(attachmentDTOs);
//            emailsDTO.setParentEmailId(parentEmailId);
//            emailsDTO.setRead(false); // Sửa từ setRead thành setIsRead
//            System.out.println("EmailsDTO created: " + emailsDTO);
//
//            System.out.println("=== Saving Email ===");
//            EmailsDTO savedEmail = emailsService.createEmail(emailsDTO);
//            System.out.println("Saved email ID: " + savedEmail.getEmailId());
//
//            return ResponseEntity.ok("Email processed");
//        } catch (IllegalArgumentException e) {
//            System.err.println("Validation error: " + e.getMessage());
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body("Validation error: " + e.getMessage());
//        } catch (NullPointerException e) {
//            System.err.println("Null pointer error: " + e.getMessage());
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Null pointer error: " + e.getMessage());
//        } catch (Exception e) {
//            System.err.println("=== Error Processing Inbound Email ===");
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error: " + e.getMessage());
//        } finally {
//            System.out.println("=== End Processing Webhook ===");
//        }
//    }
//}