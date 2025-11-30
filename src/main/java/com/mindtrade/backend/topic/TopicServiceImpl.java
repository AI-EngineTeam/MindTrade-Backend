package com.mindtrade.backend.topic;

import com.google.gson.Gson;
import com.mindtrade.backend.assessment.model.response.AssessmentEvaluatedResponse;
import com.mindtrade.backend.assessment.model.submission.SubmittedAnswer;
import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.mindtrade.backend.file.FileSaveStatus;
import com.mindtrade.backend.file.FileService;
import com.mindtrade.backend.user.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mindtrade.backend.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static com.mindtrade.backend.utils.Utils.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.OK;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService{
    private final JdbcTemplate jdbcTemplate;
    private final UserService userService;
    private final DbExecutionService dbService;
    private final FileService fileService;

    @Override
    public ResponseEntity<?> getTopic(Integer id, String sourceType, String param) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userService.currentUserId());
        params.put("topicId", id);
        params.put("sourceType", sourceType);
        params.put("param", param);
        List<?> result = (List<?>) dbService.executeStoredProcedure("sp_get_topic", params).get("#result-set-1");
        return new ResponseEntity<>(Objects.nonNull(result) && !result.isEmpty()? result.get(0): null, OK);
    }

    @Override
    public ResponseEntity<?> saveTopic(Integer id, Integer chapterId, String param, String value) {
        // TODO: NEEDS PERMISSION CHECK
        if(Arrays.asList("title", "description", "reading", "readingDuration", "assignmentDuration", "quizDuration", "assignment").contains(param)){
            if(isValidNumber(id)){
                jdbcTemplate.update("UPDATE `topic` SET `"+cleanParam(param)+"`= ? WHERE `id` = ?",value, id );
                return Utils.success("Topic Saved", null);
            } else if(isValidNumber(chapterId)){
                SimpleJdbcInsert insertActor = new SimpleJdbcInsert(jdbcTemplate)
                        .usingColumns( "chapter_id", "title")
                        .withTableName("topic").usingGeneratedKeyColumns("id");
                Map<String, Object> parameters = new HashMap<>();
                parameters.put("chapter_id", chapterId);
                parameters.put("title", value);
                return Utils.success("Topic Saved", insertActor.executeAndReturnKey(parameters));
            }
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> list(Integer chapterId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("chapterId", chapterId);
        return new ResponseEntity<>(dbService.executeStoredProcedure("sp_get_topics", params).get("#result-set-1"), OK);
    }


    @Override
    public ResponseEntity<?> fileUpload(MultipartFile file, Integer topicId, String param, Double durationInSeconds) {
        final String sql = "SELECT BIN_TO_UUID(c.course_id) AS 'courseId' " +
                "FROM topic t INNER JOIN chapter c ON t.chapter_id = c.id WHERE t.id = ?";
        Map<String, Object> res = jdbcTemplate.queryForMap(sql, topicId);
        String course = Objects.nonNull(res) && Objects.nonNull(res.get("courseId")) ? res.get("courseId").toString() : null;
        if(isValidString(course)){
            FileSaveStatus saveStatus = fileService.saveFile(file, "courses", course, Objects.equals(param, "video")? "video": "document", userService.currentUserId(), durationInSeconds);
            if(saveStatus.getIsSuccess()){
                switch (param) {
                    case "video" -> {
                        jdbcTemplate.update("UPDATE `topic` SET `video_id`=? WHERE `id`=?", saveStatus.getId(), topicId);
                        return Utils.success("Uploaded", fileService.getVideoLink(course, saveStatus.getResult()));
                    }
                    case "reading" -> {
                        jdbcTemplate.update("INSERT INTO `topic_reading_files` (`topic_id`, `file_id`) VALUES(?, ?)", topicId, saveStatus.getId());
                    }
                }
                Map<String, Object> response = new HashMap<>();
                response.put("id", saveStatus.getSaveName());
                response.put("name", saveStatus.getOriginalName());
                response.put("extension", saveStatus.getExtension());
                response.put("size", saveStatus.getSize());
                return Utils.success("Uploaded", response);
            }
            return new ResponseEntity<>(saveStatus.getResult(), BAD_REQUEST);
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> fileDelete(Integer id) {
        Map<String, Object> deleteObj = jdbcTemplate.queryForMap(
                "SELECT \n" +
                "CONCAT(f.folder_name, '/', f.file_type, '/', f.file_name, f.file_extension) filePath,\n" +
                "c.created_by as createdBy\n" +
                "FROM topic_reading_files trf\n" +
                "INNER JOIN files f ON trf.file_id = f.id\n" +
                "INNER JOIN topic t ON trf.topic_id = t.id\n" +
                "INNER JOIN chapter ch ON ch.id = t.chapter_id\n" +
                "INNER JOIN course c ON c.id = ch.course_id\n" +
                "WHERE trf.id = ?;", id );

        if(Objects.equals(deleteObj.get("createdBy"), userService.currentUserId())){
            if(isValidString(deleteObj.get("filePath"))){
                fileService.deleteFile( deleteObj.get("filePath").toString(), "courses");
                jdbcTemplate.update("DELETE FROM topic_reading_files where id = ?", id);
                return success("File Deleted", null);

            }
        } else {
            return unauthorized();
        }
        return badRequest();
    }

    @Override
    public void completeTopic(Integer id) {
        int up = jdbcTemplate.update("UPDATE topic_progress SET completed = true WHERE topic_id = ? and user_id = ? ", id, userService.currentUserId());
        if(up == 0){
            jdbcTemplate.update("INSERT INTO topic_progress(completed, completion, topic_id, user_id) values(TRUE, 100, ?, ?) ", id, userService.currentUserId());
        }
    }

    @Override
    public ResponseEntity<?> deleteVideo(Integer topicId) {
        Map<String, Object> deleteObj = jdbcTemplate.queryForMap(
                "SELECT \n" +
                "t.video_id as videoId, \n" +
                "co.created_by as createdBy,\n" +
                "f.file_type as fileType,\n" +
                "f.folder_name as folderName,\n" +
                "f.file_name as fileName,\n" +
                "f.file_extension as fileExtension\n" +
                "FROM topic t\n" +
                "LEFT JOIN files f ON t.video_id = f.id\n" +
                "INNER JOIN chapter c ON c.id = t.chapter_id\n" +
                "INNER JOIN course co ON c.course_id = co.id\n" +
                "WHERE t.id = ?", topicId );
        if(Objects.nonNull(deleteObj)){
            if(Objects.equals(deleteObj.get("createdBy"), userService.currentUserId())){
                if(isValidString(deleteObj.get("fileType")) &&
                    isValidString(deleteObj.get("folderName")) &&
                    isValidString(deleteObj.get("fileName")) &&
                    isValidString(deleteObj.get("fileExtension"))){
                    fileService.deleteFile(deleteObj.get("fileType").toString(), deleteObj.get("folderName").toString(),
                            deleteObj.get("fileName").toString(), deleteObj.get("fileExtension").toString() , "courses");
                    jdbcTemplate.update("UPDATE topic set video_id = null where id = ?", topicId);
                    return success("File Deleted", null);

                }
            } else {
                return unauthorized();
            }
        }
        return badRequest();
    }

    @Override
    public ResponseEntity<?> deleteTopic(Integer id) {
        Integer currentUser = userService.currentUserId();
        if(ownsTopic(currentUser, id)){
            // Delete All Questions
            jdbcTemplate.update("DELETE FROM question WHERE topic_id = ?", id);
            // Delete All Attachments
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                    "SELECT \n" +
                    "CONCAT(folder_name,'/',file_type,'/',file_name,file_extension) AS filePath\n" +
                    "FROM topic_reading_files trf \n" +
                    "INNER JOIN files f ON f.id = trf.file_id\n" +
                    "WHERE trf.topic_id = ?\n" +
                    "UNION\n" +
                    "SELECT \n" +
                    "CONCAT(folder_name,'/',file_type,'/',file_name,file_extension) AS filePath\n" +
                    "FROM topic t \n" +
                    "INNER JOIN files f ON f.id = t.video_id\n" +
                    "WHERE t.id = ?", id, id);
            for(Map<String, Object> file : list){
                if(isValidString(file.get("filePath"))){
                    fileService.deleteFile(file.get("filePath").toString(), "courses");
                }
            }
            jdbcTemplate.update("DELETE FROM topic_reading_files WHERE topic_id = ?", id);
            // Delete Topic
            jdbcTemplate.update("DELETE FROM topic WHERE id = ?", id);
            return Utils.success("Topic Deleted", null);
        } else {
            return Utils.unauthorized();
        }
    }

    private boolean ownsTopic(Integer currentUser, Integer topicId) {
        Integer createdBy = jdbcTemplate.queryForObject(
                "SELECT co.created_by AS createdBy \n" +
                "FROM topic t \n" +
                "INNER JOIN chapter c ON c.id = t.chapter_id\n" +
                "INNER JOIN course co ON co.id = c.course_id\n" +
                "WHERE t.id = ?\n", Integer.class, topicId);
        return Objects.nonNull(createdBy) && Objects.equals(createdBy, currentUser);
    }

    @Override
    public ResponseEntity<?> practiceQuestions(Integer id) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("uid", userService.currentUserId());
        params.put("topicId", id);
        List<Map<String, Object>> result = (List<Map<String, Object>>) dbService.executeStoredProcedure("sp_get_assessment_questions", params).get("#result-set-1");
        Map<String, Object> response = Objects.nonNull(result) && !result.isEmpty()? result.get(0): null;
        if(Objects.nonNull(response)){
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            try {
                List<Map<String, Object>> questions = mapper.readValue(response.get("questions").toString(), List.class);
                for(Map<String, Object> question : questions){
                   question.put("options",  mapper.readValue(question.get("options").toString(), String[].class));
                }
                response.put("questions", questions);
            }catch (Exception e){
                log.error(e.getMessage() , e.getCause());
            }

        }
        return new ResponseEntity<>(response, OK);
    }

    @Override
    public ResponseEntity<?> practiceSubmit(AssessmentSubmission submission) throws JsonProcessingException {
        final String sql = "SELECT * FROM question WHERE topic_id = ?";
        Map<String, Map<String, Object>> questions = new HashMap<>();
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, submission.getId());
        result.forEach(res-> questions.put(res.get("id").toString(), res));
        ObjectMapper mapper = new ObjectMapper();
        Double totalMarks = 0D;
        Double obtainedMarks = 0D;
        Integer totalQuestions = result.size();
        int correctQuestions = 0;
        List<AssessmentEvaluatedResponse> evaluation = new ArrayList<>();
        for(SubmittedAnswer solution : submission.getSolutions()){
            Map<String, Object> question = questions.get(solution.getId().toString());
            if(Objects.nonNull(question)){
                AssessmentEvaluatedResponse response = new AssessmentEvaluatedResponse();
                response.setExplanation(Objects.isNull(question.get("desc")) ? "" :question.get("desc").toString());
                response.setQuestion(Objects.isNull(question.get("title")) ? "" :question.get("title").toString());
                response.setQuestionType(Objects.isNull(question.get("input_type")) ? "textbox" :question.get("input_type").toString());
                response.setMarks(Objects.isNull(question.get("marks")) ? 0D :Double.valueOf(question.get("marks").toString()));
                totalMarks += response.getMarks();
                if(Objects.equals(response.getQuestionType(), "textbox") || Objects.isNull(response.getQuestionType())){
                    response.setGivenSolution(solution.getAnswer());
                } else {
                    List<Object> answers = Arrays.asList(mapper.readValue(question.get("answers").toString(), String[].class));
                    response.setIsCorrect(answers.equals(solution.getAnswers()));
                    response.setCorrectOptions(answers);
                    response.setSelectedOptions(solution.getAnswers());
                    response.setOptions(Arrays.asList(mapper.readValue(question.get("options").toString(), String[].class)));
                }
                response.setObtainedMarks(Objects.equals(response.getIsCorrect(), Boolean.TRUE)? response.getMarks() :  0);
                obtainedMarks += response.getObtainedMarks();
                correctQuestions += Objects.equals(response.getIsCorrect(), Boolean.TRUE)? 1 :  0;
                evaluation.add(response);
                solution.setMarks(response.getMarks());
            }
        }
        Integer currentUser = userService.currentUserId();
        jdbcTemplate.update("" +
            "INSERT INTO " +
            "practice_submission (topic_id, obtained_marks, duration, submission, created_by) " +
            "VALUES (?, ?, ?, ?,?)",
            submission.getId(), obtainedMarks, submission.getDuration(), new Gson().toJson(submission.getSolutions()), currentUser
        );
        Map<String, Object> response = new HashMap<>();
        response.put("obtainedMarks", obtainedMarks);
        response.put("totalMarks", totalMarks);
        response.put("totalQuestions", totalQuestions);
        response.put("correctQuestions", correctQuestions);
        response.put("solution", evaluation);
       return new ResponseEntity<>(response, OK);
    }


    private String cleanParam(String param) {
        return switch (param) {
            case "title" -> "title";
            case "description" -> "desc";
            case "assignment" -> "assignment_content";
            case "reading" -> "reading_content";
            case "assignmentDuration" -> "assignment_duration";
            case "readingDuration" -> "reading_duration";
            case "quizDuration" -> "quiz_duration";
            default -> null;
        };
    }
}
