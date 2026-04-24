package com.ntq.mailserver.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "storage_usage")
public class StorageUsage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private Users user;

    @Column(name = "used_space", nullable = false)
    private Long usedSpace = 0L;

    @Column(name = "allocated_space", nullable = false)
    private Long allocatedSpace;

    @Column(name = "email_count", nullable = false)
    private Integer emailCount = 0;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Users getUserId() {
        return this.user;
    }

    public void setUserId(Users userId) {
        this.user = userId;
    }

    public Long getUsedSpace() {
        return this.usedSpace;
    }

    public void setUsedSpace(Long usedSpace) {
        this.usedSpace = usedSpace;
    }

    public Long getAllocatedSpace() {
        return this.allocatedSpace;
    }

    public void setAllocatedSpace(Long allocatedSpace) {
        this.allocatedSpace = allocatedSpace;
    }

    public Integer getEmailCount() {
        return this.emailCount;
    }

    public void setEmailCount(Integer emailCount) {
        this.emailCount = emailCount;
    }
}
