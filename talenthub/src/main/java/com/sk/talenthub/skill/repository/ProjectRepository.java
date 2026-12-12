package com.sk.talenthub.skill.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.skill.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

	List<Project> findBySkillsId(Long skillId);

	Optional<Project> findByIdAndSkillsId(Long projectId, Long skillId);

	List<Project> findByCandidateId(Long candidateId);

	Optional<Project> findByIdAndCandidateId(Long projectId, Long candidateId);
}



