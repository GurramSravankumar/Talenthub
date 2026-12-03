package com.sk.talenthub.experience.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.experience.entity.Resume;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
	
	List<Resume> findByCandidateId(Long CandidateId);
	
	Optional<Resume> findByIdAndCandidateId(Long resumeId,Long candidateId);
	
	Optional<Resume> findByCandidateIdAndPrimaryResumeTrue(Long cnadidateId);
}
