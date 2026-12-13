package com.sk.talenthub.application.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.application.entity.Interview;
import com.sk.talenthub.application.enums.InterviewStatus;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByApplicationIdOrderByScheduledAtAsc(Long applicationId);

    List<Interview> findByRecruiterIdOrderByScheduledAtAsc(Long recruiterId);

    List<Interview> findByApplicationJobCompanyIdOrderByScheduledAtAsc(Long companyId);

    List<Interview> findByApplicationCandidateIdOrderByScheduledAtAsc(Long candidateId);

    List<Interview> findByRecruiterIdAndStatusOrderByScheduledAtAsc(Long recruiterId, InterviewStatus status);
}
