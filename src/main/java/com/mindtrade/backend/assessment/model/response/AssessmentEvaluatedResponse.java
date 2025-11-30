package com.mindtrade.backend.assessment.model.response;

import com.mindtrade.backend.assessment.model.Options;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AssessmentEvaluatedResponse {
    private String question;
    private String questionType;
    private List<String> options;
    private Double obtainedMarks;
    private Double marks;
    private Boolean isCorrect;
    private String givenSolution;
    private String explanation;
    private List<?> selectedOptions;
    private List<?> correctOptions;
}
