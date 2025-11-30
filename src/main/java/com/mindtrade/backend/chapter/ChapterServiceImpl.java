package com.mindtrade.backend.chapter;

import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.user.UserService;
import com.mindtrade.backend.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.mindtrade.backend.utils.Utils.isValidNumber;
import static com.mindtrade.backend.utils.Utils.isValidString;
import static org.springframework.http.HttpStatus.OK;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChapterServiceImpl implements ChapterService{

    private final JdbcTemplate jdbcTemplate;
    private final DbExecutionService dbExecutionService;

    private final UserService userService;

    @Override
    public ResponseEntity<?> save(String param, String value, Integer id, String course) {
        if(Arrays.asList("title", "description").contains(param)){
            if(isValidNumber(id) || isValidString(course)){
                Map<String, Object> inParam = new LinkedHashMap<>();
                inParam.put("chapterId", isValidNumber(id) ? id : null);
                inParam.put("courseId", isValidString(course) ? course : null);
                inParam.put("param", param);
                inParam.put("inValue", value);
                inParam.put("inUsername", userService.currentUsername());
                Object result = dbExecutionService.executeFunction("fn_ins_chapter", inParam);
                if(isValidNumber(result)){
                    return Utils.success("Chapter Saved", result);
                }
                return Utils.unauthorized();
            }
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> list(Integer courseId) {
        final String sql = "SELECT * FROM chapter WHERE course_id=?";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, courseId), OK);
    }
}
