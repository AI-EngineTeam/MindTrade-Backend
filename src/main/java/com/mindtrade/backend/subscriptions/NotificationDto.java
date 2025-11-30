package com.mindtrade.backend.subscriptions;

import com.google.gson.GsonBuilder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
public class NotificationDto {
    private Integer id;
    private String message;
    private String url;
    private String source;
    private String date;
    private Boolean read;
    public String toString() {
        return new GsonBuilder().create().toJson(this);
    }
}
