package com.sk.talenthub.company.entity;

import java.time.LocalDateTime;

import com.sk.talenthub.company.enums.CompanyRequestStatus;
import com.sk.talenthub.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "company_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by_user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 200)
    private String companyName;

    @Column(length = 2000)
    private String description;

    @Column(length = 500)
    private String websiteUrl;

    @Column(length = 200)
    private String industry;

    @Column(length = 100)
    private String companySize;

    @Column(length = 500)
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompanyRequestStatus status;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;

        if (status == null) {
            status = CompanyRequestStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (status == CompanyRequestStatus.APPROVED
                || status == CompanyRequestStatus.REJECTED) {
            if (reviewedAt == null) {
                reviewedAt = LocalDateTime.now();
            }
        }
    }
}
