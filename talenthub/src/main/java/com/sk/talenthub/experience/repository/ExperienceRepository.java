package com.sk.talenthub.experience.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.experience.entity.Experience;

@Repository
public interface ExperienceRepository extends JpaRepository<Experience, Long> {
	
	List<Experience> findByCandidateId(Long candidateId);
	
	Optional<Experience> findByIdAndCandidateId(Long experienceId, Long candidateId);

}
