package com.ntq.mailserver.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "email_attachments")
public class EmailAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer attachmentId;

    @ManyToOne
    @JoinColumn(name = "email_id", nullable = false)
    private Emails email;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_url")
    private String fileUrl; // URL từ Cloudinary

    @Column(name = "file_type")
    private String fileType; // image/jpeg, application/pdf, etc.

    @Column(name = "file_size")
    private Long fileSize; // Kích thước tệp (bytes)

    @Column(name = "is_inline")
    private Boolean isInline; // true nếu là ảnh inline, false nếu là tệp đính kèm

    @Column(name = "cid")
    private String cid; // Content-ID cho ảnh inline

    public Integer getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Integer attachmentId) {
        this.attachmentId = attachmentId;
    }

    public Emails getEmail() {
        return email;
    }

    public void setEmail(Emails email) {
        this.email = email;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Boolean getInline() {
        return isInline;
    }

    public void setInline(Boolean inline) {
        isInline = inline;
    }

    public String getCid() {
        return cid;
    }

    public void setCid(String cid) {
        this.cid = cid;
    }

    // Getters, setters
}
