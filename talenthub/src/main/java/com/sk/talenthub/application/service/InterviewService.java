package com.sk.talenthub.application.service;

import java.util.List;

import com.sk.talenthub.application.dto.InterviewResponse;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateInterviewRequest;
import com.sk.talenthub.user.entity.User;

public interface InterviewService {

    InterviewResponse scheduleInterview(User recruiterUser, ScheduleInterviewRequest request);

    InterviewResponse rescheduleInterview(User recruiterUser, Long interviewId, UpdateInterviewRequest request);

    InterviewResponse completeInterview(User recruiterUser, Long interviewId, String feedback);

    InterviewResponse cancelInterview(User recruiterUser, Long interviewId, String reason);

    InterviewResponse getInterviewById(User user, Long interviewId);

    List<InterviewResponse> getInterviewsByApplication(User user, Long applicationId);

    List<InterviewResponse> getRecruiterInterviews(User recruiterUser);

    List<InterviewResponse> getCandidateInterviews(User candidateUser);
}
