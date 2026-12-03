package com.sk.talenthub.company.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.company.entity.CompanyRequest;
import com.sk.talenthub.company.enums.CompanyRequestStatus;

@Repository
public interface CompanyRequestRepository extends JpaRepository<CompanyRequest, Long> {

    List<CompanyRequest> findByStatusOrderByCreatedAtAsc(CompanyRequestStatus status);

    List<CompanyRequest> findByRequestedByIdOrderByCreatedAtDesc(Long userId);
}
