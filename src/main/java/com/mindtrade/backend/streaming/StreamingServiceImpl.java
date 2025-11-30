package com.mindtrade.backend.streaming;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import static com.mindtrade.backend.utils.Utils.isValidString;

@Slf4j
@Service
@RequiredArgsConstructor
public class StreamingServiceImpl implements StreamingService{

    private final ResourceLoader resourceLoader;
    private final DbExecutionService dbExecutionService;
    private final UserService userService;

    @Value("${baseDir}")
    private String baseDir;
    @Override
    public Mono<Resource> streamVideo(String folder, String video) {
        try{
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("folderName", folder);
            params.put("fileName", video);
            params.put("userId", userService.currentUserId());
            Object filePath = dbExecutionService.executeFunction("fn_get_video_path", params);
            if(isValidString(filePath)){
                File file  = new File(baseDir + filePath);
                Resource resource = new FileSystemResource(file.getPath());
                return Mono.fromSupplier(()->resource);
            }
        } catch (Exception exception) {
            log.error(exception.getMessage(), exception.getCause());
        }
        return Mono.empty();
    }
}
