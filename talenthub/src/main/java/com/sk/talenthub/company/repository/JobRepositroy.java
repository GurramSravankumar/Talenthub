package com.sk.talenthub.company.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.company.entity.Job;

@Repository
public interface JobRepositroy extends JpaRepository<Job, Long> {

}
