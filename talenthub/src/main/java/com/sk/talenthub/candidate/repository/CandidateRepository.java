package com.sk.talenthub.candidate.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.user.entity.User;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

	Optional<Candidate> findByUser(User user);
}
