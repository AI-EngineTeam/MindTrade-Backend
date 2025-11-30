package com.mindtrade.backend.topic;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Topic {
    private Integer id;
    private Integer chapterId;
    private String title;
    private String desc;
    private Double assessmentDuration;
    private String param;
    private Integer fileId;
}
