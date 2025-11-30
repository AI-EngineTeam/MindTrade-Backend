package com.mindtrade.backend.question;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class Question {
    private Integer id;
    private Integer topicId;
    private String questionSetId;
    private String question;
    private String explanation;
    private String title;
    private String desc;
    private String inputType;
    private Double marks;
    private List<String> options;
    private List<String> answers;
}
