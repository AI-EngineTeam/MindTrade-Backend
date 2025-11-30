package com.mindtrade.backend.course;

import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.file.FileSaveStatus;
import com.mindtrade.backend.file.FileService;
import com.mindtrade.backend.user.UserService;
import com.mindtrade.backend.utils.Utils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

import static com.mindtrade.backend.utils.Utils.isValidString;
import static org.springframework.http.HttpStatus.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService{

    private final JdbcTemplate jdbcTemplate;

    private final UserService userService;
    private final DbExecutionService dbService;
    private final FileService fileService;


    @Value("${baseDir}")
    private String baseDir;

    @Value("${streamEndpoint}")
    private String streamEndpoint;

    @Override
    public ResponseEntity<?> get(String id) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userService.currentUserId());
        params.put("courseId", id);
        List<Object> result = (List<Object>) dbService.executeStoredProcedure("sp_get_course", params).get("#result-set-1");
        return new ResponseEntity<>(Objects.nonNull(result) && !result.isEmpty()? result.get(0): null, OK);
    }

    @Override
    public ResponseEntity<?> save(Course course) {
        Map<String, Object> inParam = new LinkedHashMap<>();
        inParam.put("inUsername", userService.currentUsername());
        inParam.put("inId", course.getId());
        inParam.put("inTitle", course.getTitle());
        inParam.put("inDesc", course.getDesc());
        inParam.put("inPrice", course.getPrice());
        inParam.put("inCurrency", course.getCurrency());
        inParam.put("inDuration", course.getDuration());
        inParam.put("inAbout", course.getAbout());
        inParam.put("inCategoryId", course.getCategoryId());
        inParam.put("inLanguageId", course.getLanguageId());
        Map<String, Object> result = dbService.executeStoredProcedure("sp_ins_course", inParam);
        if(Objects.nonNull(result.get("savedId"))){
            return Utils.success("Course Saved", result.get("savedId"));
        }
        return Utils.unauthorized();
    }

    @Override
    public ResponseEntity<?> list() {
        final String sql = "SELECT * FROM course WHERE created_by=? AND is_active=false";
        Map<String, Object> response = new HashMap<>();
        response.put("unpublished", jdbcTemplate.queryForList(sql, userService.currentUserId()));
        response.put("published", new ArrayList<>());
        return new ResponseEntity<>(response, OK);
    }

    @Override
    public ResponseEntity<?> published() {
        final String sql = "SELECT " +
                "bin_to_uuid(c.id) as 'id', " +
                "c.title, " +
                "c.`desc`, " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "ca.obj_name AS 'category', " +
                "la.obj_name AS 'language', " +
                "c.duration, " +
                "c.price, " +
                "c.currency, " +
                "c.file_id AS fileId " +
                "FROM course c " +
                "INNER JOIN users u ON u.id = c.created_by " +
                "INNER JOIN categories ca ON ca.id = c.category_id " +
                "INNER JOIN languages la ON la.id = c.language_id " +
                "WHERE c.is_active=true";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql), OK);
    }

    @Override
    public ResponseEntity<?> unpublished() {
        final String sql = "SELECT " +
                "bin_to_uuid(c.id) as 'id', " +
                "c.title, " +
                "c.`desc`, " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "ca.obj_name AS 'category', " +
                "la.obj_name AS 'language', " +
                "c.duration, " +
                "c.price, " +
                "c.currency, " +
                "c.file_id AS fileId " +
                "FROM course c " +
                "INNER JOIN users u ON u.id = c.created_by " +
                "LEFT JOIN categories ca ON ca.id = c.category_id " +
                "LEFT JOIN languages la ON la.id = c.language_id " +
                "WHERE created_by=?";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, userService.currentUserId()), OK);
    }

    @Override
    public ResponseEntity<?> publish(String id) {
        final String sql = "UPDATE `course` SET `is_active`=TRUE, `updated_by`=? WHERE `id`=UUID_TO_BIN(?)";
        jdbcTemplate.update(sql, userService.currentUserId(), id);
        return new ResponseEntity<>("Course Published", OK);
    }

    @Override
    public ResponseEntity<?> ownedCourses() {
        final String sql = "SELECT " +
                "bin_to_uuid(c.id) as 'id', " +
                "c.title AS 'name', " +
                "c.`desc`, " +
                "c.duration, " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "(SELECT count(tpp.id) " +
                "FROM chapter ch " +
                "INNER JOIN topic tp ON ch.id = tp.chapter_id " +
                "INNER JOIN topic_progress tpp ON (tpp.topic_id = tp.id) AND (tpp.user_id = uc.user_id) AND (tpp.completed = TRUE) " +
                "WHERE ch.course_id = c.id " +
                "GROUP BY ch.course_id ) AS completed, " +
                "(SELECT count(tp.id) " +
                "FROM chapter ch " +
                "INNER JOIN topic tp ON ch.id = tp.chapter_id " +
                "WHERE ch.course_id = c.id " +
                "GROUP BY ch.course_id) AS total, " +
                "c.file_id AS fileId " +
                "FROM user_course uc " +
                "INNER JOIN course c ON uc.course_id = c.id " +
                "INNER JOIN users u ON u.id = c.created_by " +
                "WHERE uc.user_id = ?";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, userService.currentUserId()), OK);
    }



    @Override
    public ResponseEntity<?> ownsCourse(String id) {
        Integer userId = userService.currentUserId();
        if((userId > 0) && jdbcTemplate.queryForList("SELECT * FROM user_course WHERE user_id=? AND course_id=UUID_TO_BIN(?)", userId, id).size() > 0){

            return Utils.success("User owns this course", true);
        }

        return Utils.success("User Does not own this course", false);
    }

    @Override
    public ResponseEntity<?> uploadIntro(MultipartFile file, String id) {
        FileSaveStatus saveStatus = fileService.saveFile(file, "courses", id, "video", userService.currentUserId(), null);
        if(saveStatus.getIsSuccess()){
            jdbcTemplate.update("UPDATE `course` SET `intro_id`=? WHERE `id`=UUID_TO_BIN(?)", saveStatus.getId(),  id);
            return Utils.success("Uploaded", streamEndpoint+"/"+id+"/"+saveStatus.getResult());
        }
        return new ResponseEntity<>(saveStatus.getResult(), BAD_REQUEST);
    }

    @Override
    public ResponseEntity<?> update(String type, Object data, String id) {
        if(Arrays.asList("about","outcomes", "opportunities").contains(type)){
            String sql = "UPDATE `course` SET "+type+" = ? WHERE id = UUID_TO_BIN(?)";
            jdbcTemplate.update(sql, data, id);
            return new ResponseEntity<>("Updated", OK);
        }
        return Utils.badRequest();
    }


    @Override
    public ResponseEntity<?> downloadFile(String course, String file, HttpServletResponse response) {
        try{
            fileService.download(course, file, response);
            return new ResponseEntity<>(OK);
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
            return new ResponseEntity<>("File not found", BAD_REQUEST);
        }
    }

    @Override
    public ResponseEntity<?> learnCourse(String course) {
        if(isValidString(course)){
            Integer userId = userService.currentUserId();
            if(userId != 0){ // Not Anonymous user
                Map<String, Object> param = new LinkedHashMap<>();
                param.put("courseId", course);
                param.put("userId", userId);
                return new ResponseEntity<>(dbService.executeFunction("fn_learn_course", param), OK);
            }
        }
        return Utils.badRequest();
    }

    @Override
    public void message(String course, String message, String receiver) {
        Map<String, Object> param = new LinkedHashMap<>();
        param.put("courseId", course);
        param.put("userId", userService.currentUserId());
        param.put("receiverId", receiver);
        param.put("inMessage", message);
        dbService.executeFunction("fn_send_course_message", param);
    }
    @Override
    public ResponseEntity<?> messageList(String course, String profile, String param) {
        Map<String, Object> spParam = new LinkedHashMap<>();
        spParam.put("courseId", course);
        spParam.put("userId", userService.currentUserId());
        spParam.put("profile", profile);
        spParam.put("param", isValidString(profile) ? "specific" : isValidString(param) ? "all" : "self");
        Map<String, Object> res = dbService.executeStoredProcedure("sp_get_course_messages", spParam);
        return new ResponseEntity<>(Objects.nonNull(res.get("#result-set-1"))? res.get("#result-set-1"): new ArrayList<>(), OK);
    }
    @Override
    public ResponseEntity<?> userMessageList(Integer conversationId) {
        Integer user = userService.currentUserId();
        String sql =
                "SELECT \n" +
                "message,\n" +
                "IF(sent_by = ?, TRUE, NULL) AS 'sentByMe',\n" +
                "sent_at AS 'date'\n" +
                "FROM course_conversation_messages ccm\n" +
                "WHERE ccm.convo_id = ?";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, user,  conversationId), OK);
    }

    @Override
    public ResponseEntity<?> statistics(String id) {
        String sql =
                "SELECT \n" +
                "c.title, " +
                "SUM(pi.payable_amount) AS 'totalEarning',\n" +
                "c.currency,\n" +
                "c.currency,\n" +
                "COUNT(pi.id) AS 'totalStudents'\n" +
                "FROM course c  \n" +
                "INNER JOIN payment_info pi ON pi.content_id = c.id \n" +
                "AND pi.content_type = 'course' \n" +
                "AND pi.payment_status = 'APPROVED'\n" +
                "WHERE BIN_TO_UUID(c.id) = ? AND c.created_by = ?\n" +
                "GROUP BY c.id, c.currency, c.title ";
        return new ResponseEntity<>(jdbcTemplate.queryForMap(sql, id, userService.currentUserId()), OK);
    }


    @Override
    public ResponseEntity<?> getCourseCategories() {
        final String sql = "SELECT id, `obj_name` AS 'name' FROM categories";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql), OK);
    }

    @Override
    public ResponseEntity<?> upload(MultipartFile file, String id) {
        Integer currentUser = userService.currentUserId();
        FileSaveStatus saveStatus = fileService.saveFile(file, "courses", id, "image", currentUser, null);
        if(saveStatus.getIsSuccess()){
            jdbcTemplate.update("UPDATE `course` SET `file_id`=?, `updated_by`=? WHERE `id`=uuid_to_bin(?)", saveStatus.getId(),  currentUser, id);
            return Utils.success("Uploaded", saveStatus.getId());
        }
        return ResponseEntity.badRequest().body(saveStatus.getResult());
    }

    @Override
    public void getImage(String id, HttpServletResponse response) {
        try{
            final String sql = "SELECT CONCAT(source, '/', folder_name, '/', `file_type`, '/', file_name, file_extension) AS 'path' FROM files WHERE id = ?";
            String file = jdbcTemplate.queryForObject(sql, String.class, id);
            fileService.sendFileToOutputStream("img",  baseDir + File.separator + file, response);
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
        }
    }
}
