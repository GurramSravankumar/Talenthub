package com.sk.talenthub.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.application.entity.Application;
import com.sk.talenthub.application.enums.ApplicationStatus;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    boolean existsByJobId(Long jobId);

    boolean existsByResumeId(Long resumeId);

    List<Application> findByCandidateIdOrderByAppliedAtDesc(Long candidateId);

    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);

    List<Application> findByJobIdAndStatusOrderByAppliedAtDesc(Long jobId, ApplicationStatus status);

    Optional<Application> findByIdAndCandidateId(Long id, Long candidateId);
}