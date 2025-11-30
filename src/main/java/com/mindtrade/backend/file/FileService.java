package com.mindtrade.backend.file;

import com.mindtrade.backend.topic.DeleteFileObj;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface FileService {
    FileSaveStatus saveFile(MultipartFile file, String source, String folderName, String fileType, Integer userId, Double durationInSeconds);

    void getFile(Integer fileId, HttpServletResponse response) throws IOException;
    void inputToOutputStream(InputStream inputStream, OutputStream outputStream) throws IOException;
    void sendFileToOutputStream(String filename, String filePath, HttpServletResponse response) throws IOException;
    void createDirIfNotExists(String dir) throws IOException;

    String getBaseDir();

    String getVideoLink(String course, String id);

    void download(String course, String file, HttpServletResponse response) throws IOException;

    void deleteFile(String fileType, String folderName, String fileName, String fileExtension, String source);
    void deleteFile(String filePath, String source);
}
