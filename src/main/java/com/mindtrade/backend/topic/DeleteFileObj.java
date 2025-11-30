package com.mindtrade.backend.topic;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeleteFileObj {
    private Integer videoId;
    private Integer createdBy;
    private String fileType;
    private String folderName;
    private String fileName;
    private String fileExtension;

}
