package com.sk.talenthub.education.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.education.entity.Certification;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {
           
	List<Certification> findByCandidateId(Long candidateId);
	
	Optional<Certification> findByIdAndCandidateId(Long certificationId, Long candidateId);
}
