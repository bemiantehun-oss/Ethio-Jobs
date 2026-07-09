package com.but.ethiojobsconnect.interview;

import com.but.ethiojobsconnect.interview.dto.InterviewResponse;

public final class InterviewMapper {

    private InterviewMapper() {
    }

    public static InterviewResponse toResponse(Interview interview) {
        return new InterviewResponse(
                interview.getId(),
                interview.getApplication().getId(),
                interview.getApplication().getJob().getTitle(),
                interview.getApplication().getApplicant().getUser().getFullName(),
                interview.getScheduledAt(),
                interview.getType(),
                interview.getLocationOrLink(),
                interview.getNotes(),
                interview.getCreatedAt()
        );
    }
}
