package com.sk.talenthub.experience.serivce;

import java.util.List;

import com.sk.talenthub.experience.dto.ResumeRequest;
import com.sk.talenthub.experience.dto.ResumeResponse;
import com.sk.talenthub.user.entity.User;

public interface ResumeService {

    ResumeResponse uploadResume(User user, ResumeRequest request);

    ResumeResponse getResumeById(Long resumeId);

    List<ResumeResponse> getMyResumes(User user);

    ResumeResponse setPrimaryResume(User user, Long resumeId);

    void deleteResume(User user, Long resumeId);
}
