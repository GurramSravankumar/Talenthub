package com.sk.talenthub.application.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.application.entity.Interview;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

}
