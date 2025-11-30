package com.mindtrade.backend.assessment.model.submission;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class AssessmentSubmission {

    private String id;
    private Double duration;
    private List<SubmittedAnswer> solutions;

}
