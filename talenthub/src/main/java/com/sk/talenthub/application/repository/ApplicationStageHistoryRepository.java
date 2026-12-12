package com.sk.talenthub.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.application.entity.ApplicationStageHistory;

@Repository
public interface ApplicationStageHistoryRepository
        extends JpaRepository<ApplicationStageHistory, Long> {

    List<ApplicationStageHistory> findByApplicationIdOrderByStartedAtAsc(Long applicationId);

    Optional<ApplicationStageHistory> findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(Long applicationId);
}