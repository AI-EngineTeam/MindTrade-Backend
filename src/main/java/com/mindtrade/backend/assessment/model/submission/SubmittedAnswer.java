package com.mindtrade.backend.assessment.model.submission;

import com.mindtrade.backend.assessment.model.Options;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SubmittedAnswer {
    private Integer id;
    private Double marks;
    private String answer;
    private List<String> answers;
}
