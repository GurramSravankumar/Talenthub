package com.sk.talenthub.education.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.education.entity.Education;
@Repository
public interface EducationRepository extends JpaRepository<Education, Long> {

	List<Education> findByCandidateId (Long candidateId);
	
	Optional<Education> findByIdAndCandidateId(Long educationId, Long candidateId);
}
