package com.sk.talenthub.skill.repository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.skill.entity.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

	Set<Skill> findByCandidatesId(Long candidateId);
	
	Optional<Skill> findByName(String name);
}
