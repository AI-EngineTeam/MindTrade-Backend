package com.mindtrade.backend.file;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileSaveStatus {
    private Boolean isSuccess;
    private String result;
    private String saveName;
    private String extension;
    private String originalName;
    private long size;
    private Integer id;
}
