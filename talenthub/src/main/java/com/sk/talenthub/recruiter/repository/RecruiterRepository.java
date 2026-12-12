package com.sk.talenthub.recruiter.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.recruiter.entity.Recruiter;

@Repository
public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {

	Optional<Recruiter> findByUserId(Long userId);

	List<Recruiter> findByCompanyId(Long companyId);

	List<Recruiter> findByCompanyIdAndApprovedTrue(Long companyId);
}
