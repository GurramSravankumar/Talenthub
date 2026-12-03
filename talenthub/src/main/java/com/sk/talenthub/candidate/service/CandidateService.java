package com.sk.talenthub.candidate.service;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.profile.dto.ProfileRequest;
import com.sk.talenthub.user.entity.User;

public interface CandidateService {
	
	Candidate getCandidateById(Long candidateId);
	
	Candidate getMyCandidate(User user);
	
	Candidate saveMyCandidate(User user, ProfileRequest request);
	

}
