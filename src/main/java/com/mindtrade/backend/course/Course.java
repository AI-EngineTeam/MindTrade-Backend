package com.mindtrade.backend.course;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Course {
    private String id;
    private String title;
    private String desc;
    private Double price;
    private String currency;
    private String about;
    private Double duration;
    private Integer categoryId;
    private Integer languageId;
}
