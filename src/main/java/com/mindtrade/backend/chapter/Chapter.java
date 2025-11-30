package com.mindtrade.backend.chapter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Chapter {
    private Integer id;
    private String courseId;
    private String title;
    private String desc;
}
