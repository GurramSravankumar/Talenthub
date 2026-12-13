package com.sk.talenthub.company.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.company.entity.Job;

@Repository
public interface JobRepositroy extends JpaRepository<Job, Long> {

    List<Job> findByActiveTrueOrderByCreatedAtDesc();

    List<Job> findByCompanyIdAndActiveTrueOrderByCreatedAtDesc(Long companyId);

    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);

    @Query("SELECT j FROM Job j WHERE j.active = true AND (" +
           "LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Job> searchActiveJobs(@Param("keyword") String keyword);
}
