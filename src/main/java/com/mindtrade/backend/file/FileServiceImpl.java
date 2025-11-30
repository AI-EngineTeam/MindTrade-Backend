package com.mindtrade.backend.file;

import com.mindtrade.backend.topic.DeleteFileObj;
import com.mindtrade.backend.utils.Utils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static com.mindtrade.backend.utils.Utils.isValidString;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService{
    @Value("${baseDir}")
    private String baseDir;
    @Value("${streamEndpoint}")
    private String streamEndpoint;

    private final JdbcTemplate jdbcTemplate;

    private final List<String> IMAGE_FILE_TYPE = Arrays.asList(".png", ".jpg", ".jpeg");
    private final List<String> DOCUMENT_FILE_TYPE = Arrays.asList(".doc", ".docx", ".xlsx", ".txt", ".pdf", ".ppt");
    private final List<String> VIDEO_FILE_TYPE = Arrays.asList(".mp4", ".mpeg");


    @Override
    public FileSaveStatus saveFile(MultipartFile file, String source, String folderName, String fileType, Integer userId, Double durationInSeconds) {
        if(Objects.isNull(file)){
            return FileSaveStatus.builder().isSuccess(false).result("No File Found").build();
        }
        String fileName = file.getOriginalFilename();
        if(Objects.isNull(fileName)){
            return FileSaveStatus.builder().isSuccess(false).result("Invalid File").build();
        }
        String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        if (!(
                Objects.equals(fileType, "image")
                        ? IMAGE_FILE_TYPE.contains(extension)
                        : Objects.equals(fileType, "document")
                        ? DOCUMENT_FILE_TYPE.contains(extension)
                        : Objects.equals(fileType, "video")
                        && VIDEO_FILE_TYPE.contains(extension)
        )){
            return FileSaveStatus.builder().isSuccess(false).result("Invalid File Extension").build();
        }
        String uploadName = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        try {
            createDirIfNotExists(baseDir);
            createDirIfNotExists(baseDir + File.separator + source);
            createDirIfNotExists(baseDir + File.separator + source + File.separator + folderName);
            createDirIfNotExists(baseDir + File.separator + source + File.separator + folderName + File.separator + fileType);
            String uploadPath = baseDir + File.separator + source + File.separator + folderName + File.separator + fileType + File.separator + uploadName.concat(extension);
            Files.write(Paths.get(uploadPath), file.getBytes());
            SimpleJdbcInsert insertActor = new SimpleJdbcInsert(jdbcTemplate)
                    .usingColumns("original_name", "file_name", "folder_name", "file_extension", "file_size", "file_type", "source", "duration",  "uploaded_by")
                    .withTableName("files").usingGeneratedKeyColumns("id");
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("original_name", fileName);
            parameters.put("file_name", uploadName);
            parameters.put("folder_name", folderName);
            parameters.put("file_extension", extension);
            parameters.put("file_size", file.getSize());
            parameters.put("file_path", uploadPath);
            parameters.put("file_type", fileType);
            parameters.put("source", source);
            parameters.put("duration", durationInSeconds);
            parameters.put("uploaded_by", userId);
            Number id = insertActor.executeAndReturnKey(parameters).intValue();
            return FileSaveStatus.builder().isSuccess(true).result(uploadName).saveName(uploadName).id(id.intValue()).extension(extension).size(file.getSize()).originalName(fileName).build();
        } catch (Exception e) {
            return FileSaveStatus.builder().isSuccess(false).result(e.getMessage()).build();
        }
    }

    @Override
    public void getFile(Integer fileId, HttpServletResponse response) throws IOException {
        final String sql = "SELECT CONCAT(source, '/', folder_name, '/', `file_type`, '/', file_name, file_extension) AS 'path' FROM files WHERE id = ?";
        String file = jdbcTemplate.queryForObject(sql, String.class, fileId);
        if(isValidString(file)){
            sendFileToOutputStream("file",  baseDir + File.separator + file, response);
        } else {
            throw new FileNotFoundException();
        }
    }

    @Override
    public void inputToOutputStream(InputStream inputStream, OutputStream outputStream) throws IOException {
        int read = -1;
        byte[] limit = new byte[1024];
        try {
            while ((read = inputStream.read(limit)) != -1) {
                outputStream.write(limit, 0, read);
            }
        } finally {
            inputStream.close();
            outputStream.close();
        }
    }

    @Override
    public void sendFileToOutputStream(String filename, String filePath, HttpServletResponse response) throws IOException {
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + filename);
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentLength(Math.toIntExact(file.length()));
            inputToOutputStream(new FileInputStream(filePath), response.getOutputStream());
        } else {
            throw new IOException();
        }
    }

    @Override
    public void createDirIfNotExists(String dir) throws IOException {
        File file = new File(dir);
        if (!file.exists()) {
            Files.createDirectories(Paths.get(file.getPath()));
        }
    }

    @Override
    public String getBaseDir() {
        return baseDir;
    }

    @Override
    public String getVideoLink(String course, String id) {
        return streamEndpoint+"/"+course+"/"+id;
    }

    @Override
    public void download(String course, String fileName, HttpServletResponse response) throws IOException {
        final String sql = "SELECT CONCAT(source, '/', folder_name, '/', `file_type`, '/', file_name, file_extension) AS 'path' FROM files WHERE folder_name = ? AND file_name = ?";
        String filePath = jdbcTemplate.queryForObject(sql, String.class, course, fileName);
        if(!isValidString(filePath)){
            throw new FileNotFoundException();
        }
        sendFileToOutputStream("", baseDir+File.separator+filePath, response);
    }

    @Override
    public void deleteFile(String fileType, String folderName, String fileName, String fileExtension, String source) {
         try{
             File file = new File(baseDir + File.separator + source + File.separator +
                     folderName + File.separator +fileType + File.separator + fileName + fileExtension);
             FileUtils.forceDelete(file);
         } catch (Exception e){
             log.error(e.getMessage(), e.getCause());
         }
    }

    @Override
    public void deleteFile(String filePath, String source) {
        try{
            FileUtils.forceDelete( new File(baseDir + File.separator + source + File.separator + filePath));
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
        }
    }
}
