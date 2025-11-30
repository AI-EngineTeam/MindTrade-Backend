package com.mindtrade.backend.questionBank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.mindtrade.backend.assessment.model.response.AssessmentEvaluatedResponse;
import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.mindtrade.backend.assessment.model.submission.SubmittedAnswer;
import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.file.FileSaveStatus;
import com.mindtrade.backend.file.FileService;
import com.mindtrade.backend.question.Question;
import com.mindtrade.backend.user.UserService;
import com.mindtrade.backend.utils.Utils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;

import static com.mindtrade.backend.utils.Utils.isValidNumber;
import static com.mindtrade.backend.utils.Utils.isValidString;
import static org.springframework.http.HttpStatus.OK;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionsServiceImpl implements QuestionsService {

    private final DbExecutionService databaseService;
    private final UserService userService;
    private final FileService fileService;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public ResponseEntity<?> get(String id) {
        String sql =
                "SELECT " +
                "BIN_TO_UUID(`qb`.`id`) AS 'id', " +
                "`qb`.`title`, " +
                "`qb`.`desc`, " +
                "`qb`.`about`, " +
                "`qb`.`price`, " +
                "`qb`.`currency`, " +
                "`qb`.`file_id` AS 'fileId', " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisherName', " +
                "u.designation AS 'publisherDesignation', " +
                "u.profile_link AS 'publisherProfile', " +
                "fn_get_video_link(`qb`.`video_id`) AS 'videoLink', " +
                "ca.obj_name AS 'category', " +
                "ca.id AS 'categoryId', " +
                "la.id AS 'languageId', " +
                "la.obj_name AS 'language', " +
                "COUNT( qs.id ) AS 'totalQuestionSet', " +
                "SUM(( SELECT COUNT(id) FROM question q WHERE q.question_set_id = qs.id )) AS 'totalQuestions' " +
                "FROM `question_bank` qb " +
                "INNER JOIN users u ON u.id = qb.created_by " +
                "LEFT JOIN question_set qs ON qs.question_bank_id = qb.id " +
                "LEFT JOIN categories ca ON ca.id = qb.category_id " +
                "LEFT JOIN languages la ON la.id = qb.language_id " +
                "WHERE BIN_TO_UUID(`qb`.`id`) = ? " +
                "GROUP BY qb.id";
        return new ResponseEntity<>(jdbcTemplate.queryForMap(sql, id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> learn(String id) {
        Map<String, Object> params = new HashMap<>();
        params.put("questionBankId", id);
        params.put("userId", userService.currentUserId());
        params.put("pType", "view");
        Map<String, Object> response = databaseService.executeStoredProcedure("sp_get_question_bank", params);
        Map<String, Object> result = ((List<Map<String, Object>>) response.get("#result-set-1")).get(0);
        result.put("questionSets", Objects.nonNull(response.get("#result-set-2"))? response.get("#result-set-2") : new ArrayList<>());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @Override
    public void image(String id, HttpServletResponse response) {
        try{
            final String sql = "SELECT CONCAT(source, '/', folder_name, '/', `file_type`, '/', file_name, file_extension) AS 'path' FROM files WHERE id = ?";
            String file = jdbcTemplate.queryForObject(sql, String.class, id);
            fileService.sendFileToOutputStream("img",  fileService.getBaseDir() + File.separator + file, response);
        } catch (Exception e){
        }
    }

    @Override
    public ResponseEntity<?> published(Map<String, Object> filter) {
        final String sql =
                "SELECT " +
                "BIN_TO_UUID(`qb`.`id`) AS 'id', " +
                "`qb`.`title`, " +
                "`qb`.`desc`, " +
                "`qb`.`price`, " +
                "`qb`.`currency`, " +
                "`qb`.`file_id` AS 'fileId', " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "fn_get_video_link(`qb`.`video_id`) AS 'videoLink', " +
                "ca.obj_name AS 'category', " +
                "la.obj_name AS 'language', " +
                "COUNT( qs.id ) AS 'totalQuestionSet', " +
                "SUM(( SELECT COUNT(id) FROM question q WHERE q.question_set_id = qs.id )) AS 'totalQuestions' " +
                "FROM `question_bank` qb " +
                "INNER JOIN users u ON u.id = qb.created_by " +
                "LEFT JOIN question_set qs ON qs.question_bank_id = qb.id " +
                "LEFT JOIN categories ca ON ca.id = qb.category_id " +
                "LEFT JOIN languages la ON la.id = qb.language_id " +
                "WHERE `qb`.`is_active`=TRUE " +
                "GROUP BY qb.id";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql), OK);
    }

    @Override
    public ResponseEntity<?> creations() {
        final String sql =
                "SELECT " +
                "BIN_TO_UUID(`qb`.`id`) AS 'id', " +
                "`qb`.`title`, " +
                "`qb`.`desc`, " +
                "`qb`.`price`, " +
                "`qb`.`currency`, " +
                "`qb`.`file_id` AS 'fileId', " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "fn_get_video_link(`qb`.`video_id`) AS 'videoLink', " +
                "ca.obj_name AS 'category', " +
                "la.obj_name AS 'language', " +
                "COUNT( qs.id ) AS 'totalQuestionSet', " +
                "SUM(( SELECT COUNT(id) FROM question q WHERE q.question_set_id = qs.id )) AS 'totalQuestions' " +
                "FROM `question_bank` qb " +
                "INNER JOIN users u ON u.id = qb.created_by " +
                "LEFT JOIN question_set qs ON qs.question_bank_id = qb.id " +
                "LEFT JOIN categories ca ON ca.id = qb.category_id " +
                "LEFT JOIN languages la ON la.id = qb.language_id " +
                "WHERE qb.created_by = ? " +
                "GROUP BY qb.id";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, userService.currentUserId()), OK);
    }

    @Override
    public ResponseEntity<?> subscriptions() {
        final String sql =
                "SELECT " +
                "BIN_TO_UUID(`qb`.`id`) AS 'id', " +
                "`qb`.`title`, " +
                "`qb`.`desc`, " +
                "`qb`.`price`, " +
                "`qb`.`currency`, " +
                "`qb`.`file_id` AS 'fileId', " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'publisher', " +
                "fn_get_video_link(`qb`.`video_id`) AS 'videoLink', " +
                "ca.obj_name AS 'category', " +
                "la.obj_name AS 'language', " +
                "COUNT( qs.id ) AS 'totalQuestionSet', " +
                "SUM(( SELECT COUNT(id) FROM question q WHERE q.question_set_id = qs.id )) AS 'totalQuestions' " +
                "FROM `user_question_bank` uqb " +
                "INNER JOIN `question_bank` qb ON uqb.question_bank_id =qb.id " +
                "INNER JOIN users u ON u.id = qb.created_by " +
                "LEFT JOIN question_set qs ON qs.question_bank_id = qb.id " +
                "LEFT JOIN categories ca ON ca.id = qb.category_id " +
                "LEFT JOIN languages la ON la.id = qb.language_id " +
                "WHERE uqb.user_id = ? " +
                "GROUP BY qb.id";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, userService.currentUserId()), OK);

    }

    @Override
    public ResponseEntity<?> save(String param, Object data, String id) {
        if(Arrays.asList("title", "desc", "price", "currency", "categoryId", "languageId", "about").contains(param)){
            if(isValidString(id)){
                jdbcTemplate.update("UPDATE `question_bank` SET `"+cleanParam(param)+"`= ? WHERE BIN_TO_UUID(`id`) = ? AND created_by = ?", data, id, userService.currentUserId() );
                return Utils.success("Saved", id);
            } else {
                String genId = UUID.randomUUID().toString();
                int saved = jdbcTemplate.update("INSERT INTO `question_bank` (id, created_by) VALUES( UUID_TO_BIN(?), ? )", genId, userService.currentUserId() );
                return Utils.success("Saved", genId);
            }
        }
        return Utils.badRequest();
    }

    private String cleanParam(String param) {
        return switch (param) {
            case "title", "question" -> "title";
            case "desc", "explanation" -> "desc";
            case "marks" -> "marks";
            case "inputType" -> "input_type";
            case "options" -> "options";
            case "answers" -> "answers";
            case "categoryId" -> "category_id";
            case "languageId" -> "language_id";
            case "about" -> "about";
            case "price" -> "price";
            case "currency" -> "currency";
            default -> null;
        };
    }

    @Override
    public ResponseEntity<?> upload(MultipartFile file, String id, String type) {
        if(Objects.equals(type, "image")){
            Integer currentUser = userService.currentUserId();
            FileSaveStatus saveStatus = fileService.saveFile(file, "question_bank", id, "image", currentUser, null);
            if(saveStatus.getIsSuccess()){
                jdbcTemplate.update("UPDATE `question_bank` SET `file_id`=?, `updated_by`=? WHERE `id`=uuid_to_bin(?)", saveStatus.getId(),  currentUser, id);
                return Utils.success("Uploaded", saveStatus.getId());
            }
            return ResponseEntity.badRequest().body(saveStatus.getResult());
        } else if(Objects.equals(type, "video")) {
            FileSaveStatus saveStatus = fileService.saveFile(file, "question_bank", id, "video", userService.currentUserId(), null);
            if(saveStatus.getIsSuccess()){
                jdbcTemplate.update("UPDATE `question_bank` SET `video_id`=? WHERE `id`=UUID_TO_BIN(?)", saveStatus.getId(),  id);
                return Utils.success("Uploaded", fileService.getVideoLink(id, saveStatus.getResult()));
            }
            return ResponseEntity.badRequest().body(saveStatus.getResult());
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> publish(String id) {
        int updated = jdbcTemplate.update("UPDATE `question_bank` SET `is_active`= ? WHERE BIN_TO_UUID(`id`) = ? AND created_by = ?", true, id, userService.currentUserId() );

        return updated > 0 ? Utils.success("Question Bank Published", null) : Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> purchase(String id) {
        return null;
    }

    @Override
    public ResponseEntity<?> saveQuestionSet(String param, Object data, String id, String questionBank, Integer topic) {
        int saved = 0;
        if(Arrays.asList("title", "desc", "duration").contains(param)){
            if(isValidString(id)){
                saved = jdbcTemplate.update("UPDATE `question_set` SET `"+param+"`= ? WHERE BIN_TO_UUID(`id`) = ? AND created_by = ?", data, id, userService.currentUserId() );
            } else if(isValidString(questionBank)) {
                id = UUID.randomUUID().toString();
                saved = jdbcTemplate.update("INSERT INTO `question_set` (id, question_bank_id, title, created_by) VALUES( UUID_TO_BIN(?), UUID_TO_BIN(?), ?, ? )", id, questionBank, data, userService.currentUserId() );
            } else if(isValidNumber(topic)) {
//                id = UUID.randomUUID().toString();
//                saved = jdbcTemplate.update("INSERT INTO `question_set` (id, question_bank_id, created_by) VALUES( UUID_TO_BIN(?), UUID_TO_BIN(?), ? )", id, questionBank, userService.currentUserId() );
            }
        }
        return saved > 0 ? Utils.success("Saved", id) : Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> saveQuestion(String param, Question question) {
        int saved = 0;
        if(isValidString(question.getQuestionSetId())){
            if(isValidNumber(question.getId())){
                if(Arrays.asList("question", "explanation", "marks", "inputType", "options", "answers").contains(param)){
                    var data = switch (param) {
                        case "question" -> question.getQuestion();
                        case "explanation" -> question.getExplanation();
                        case "marks" -> question.getMarks();
                        case "inputType" -> question.getInputType();
                        case "options" -> new Gson().toJson(question.getOptions());
                        case "answers" -> new Gson().toJson(question.getAnswers());
                        default -> null;
                    };
                    saved = jdbcTemplate.update(
                            "UPDATE `question` SET `"+cleanParam(param)+"`= ? WHERE `id` = ? AND BIN_TO_UUID(`question_set_id`) = ?",
                            data, question.getId(), question.getQuestionSetId()
                    );
                }
            } else {
                saved = jdbcTemplate.update("INSERT INTO `question` (question_set_id, created_by) VALUES( UUID_TO_BIN(?), ? )", question.getQuestionSetId(), userService.currentUserId());
                if(saved > 0){
                    question.setId(jdbcTemplate.queryForObject( "select last_insert_id()", Integer.class ));
                }
            }
        }
        return saved > 0 ? Utils.success("Saved", question.getId()) : Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> getQuestionListForSet(String questionSetId) {
        return new ResponseEntity<>(jdbcTemplate.queryForList("SELECT id " +
                    "FROM `question` WHERE BIN_TO_UUID(question_set_id) = ?"
                , questionSetId
        ), OK);
    }

    @Override
    public ResponseEntity<?> getQuestion(Integer questionId, String questionSetId) {
        return new ResponseEntity<>(jdbcTemplate.queryForMap("SELECT * " +
                        "FROM `question` WHERE id = ? AND BIN_TO_UUID(question_set_id) = ?"
                , questionId, questionSetId
        ), OK);
    }

    @Override
    public ResponseEntity<?> getQuestionSets(String questionBankId) {
        return new ResponseEntity<>(
            jdbcTemplate.queryForList(
                "SELECT  " +
                "BIN_TO_UUID(qs.id) AS 'id', " +
                "qs.title,  " +
                "qs.duration, " +
                "COUNT(q.id) AS 'questionCount' " +
                "FROM question_set qs " +
                "LEFT JOIN question q ON q.question_set_id = qs.id " +
                "WHERE BIN_TO_UUID(qs.question_bank_id) = ? AND qs.created_by = ? " +
                "GROUP BY qs.id", questionBankId, userService.currentUserId()
            ),
        OK);
    }

    @Override
    public ResponseEntity<?> ownsQuestionBank(String id) {
        List list = jdbcTemplate.queryForList("SELECT * FROM user_question_bank where user_id = ? AND BIN_TO_UUID(question_bank_id) = ?", userService.currentUserId(), id);
        return Utils.success("Status Checked",  !list.isEmpty());
    }

    @Override
    public ResponseEntity<?> attemptQuestionSet(String id) {
        final String sql =
        "SELECT " +
        "q.id, " +
        "q.title, " +
        "q.input_type AS 'inputType', " +
        "q.marks, " +
        "q.`options` " +
        "FROM user_question_bank uqb " +
        "INNER JOIN `question_set` qs ON qs.question_bank_id = uqb.question_bank_id " +
        "INNER JOIN question q ON q.question_set_id = qs.id " +
        "WHERE BIN_TO_UUID(qs.id) = ? AND uqb.user_id = ?;";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, id, userService.currentUserId()), OK);
    }

    @Override
    public ResponseEntity<?> getSubmissions(String setId) {
        final String sql =
                "SELECT " +
                "ss.id, " +
                "DATE_FORMAT(ss.submission_date, '%h:%m %p, %M %d %Y') AS 'date', " +
                "ss.obtained_marks AS 'obtainedMarks', " +
                "ss.duration AS 'timeTaken' " +
                "FROM `solution_submissions` ss " +
                "WHERE BIN_TO_UUID(ss.question_set_id) = ? AND ss.user_id = ?;";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, setId, userService.currentUserId()), OK);
    }

    @Override
    public ResponseEntity<?> submitAssessment(AssessmentSubmission submission) throws JsonProcessingException {
        final String sql = "SELECT * FROM `question` WHERE BIN_TO_UUID(`question_set_id`) = ?";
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
                try{

                    AssessmentEvaluatedResponse response = new AssessmentEvaluatedResponse();
                    response.setExplanation(Objects.isNull(question.get("desc")) ? "" :question.get("desc").toString());
                    response.setQuestion(Objects.isNull(question.get("title")) ? "" :question.get("title").toString());
                    response.setQuestionType(Objects.isNull(question.get("input_type")) ? "textbox" :question.get("input_type").toString());
                    response.setMarks(Objects.isNull(question.get("marks")) ? 0D :Double.valueOf(question.get("marks").toString()));
                    totalMarks += response.getMarks();
                    if(Objects.equals(response.getQuestionType(), "textbox") || Objects.isNull(response.getQuestionType())){
                        response.setGivenSolution(solution.getAnswer());
                    } else {
                        List<Object> answers = Objects.nonNull(question.get("answers")) ? Arrays.asList(mapper.readValue(question.get("answers").toString(), String[].class)) : new ArrayList<>();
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
                } catch (Exception e){
                    log.error(e.getMessage(), e.getCause());
                }
            }
        }
        Integer currentUser = userService.currentUserId();
        jdbcTemplate.update("" +
                        "INSERT INTO `solution_submissions` " +
                        "(`question_set_id`, `obtained_marks`, `duration`, `submission`, `user_id`) " +
                        "VALUES (UUID_TO_BIN(?), ?, ?, ?,?)",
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

    @Override
    public void message(String id, String message, String receiver) {

        Map<String, Object> param = new LinkedHashMap<>();
        param.put("questionBankId", id);
        param.put("userId", userService.currentUserId());
        param.put("receiverId", receiver);
        param.put("inMessage", message);
        databaseService.executeFunction("fn_send_question_bank_message", param);
    }

    @Override
    public ResponseEntity<?> messageList(String questionBank, String profile, String param) {
        Map<String, Object> spParam = new LinkedHashMap<>();
        spParam.put("questionBankId", questionBank);
        spParam.put("userId", userService.currentUserId());
        spParam.put("profile", profile);
        spParam.put("param", isValidString(profile) ? "specific" : isValidString(param) ? "all" : "self");
        Map<String, Object> res = databaseService.executeStoredProcedure("sp_get_question_bank_messages", spParam);
        return new ResponseEntity<>(Objects.nonNull(res.get("#result-set-1"))? res.get("#result-set-1"): new ArrayList<>(), OK);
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
            "FROM question_bank c  \n" +
            "INNER JOIN payment_info pi ON pi.content_id = c.id \n" +
            "AND pi.content_type = 'questionBank' \n" +
            "AND pi.payment_status = 'APPROVED'\n" +
            "WHERE BIN_TO_UUID(c.id) = ? AND c.created_by = ?\n" +
            "GROUP BY c.id, c.currency, c.title ";
        return new ResponseEntity<>(jdbcTemplate.queryForMap(sql, id, userService.currentUserId()), OK);
    }
}
