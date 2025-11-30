package com.mindtrade.backend.question;

import com.google.gson.Gson;
import com.mindtrade.backend.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.OK;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService{
    private final JdbcTemplate jdbcTemplate;

    @Override
    public ResponseEntity<?> save(Question question) {
        if(!Utils.isValidNumber(question.getId())){
            SimpleJdbcInsert insertActor = new SimpleJdbcInsert(jdbcTemplate)
                    .usingColumns( "topic_id", "title")
                    .withTableName("question").usingGeneratedKeyColumns("id");
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("topic_id", Utils.isValidNumber(question.getTopicId()) ? question.getTopicId() : null);
            parameters.put("title", Utils.isValidString(question.getTitle()) ? question.getTitle() : "");
            Number id = insertActor.executeAndReturnKey(parameters);
            return new ResponseEntity<>(id, OK);
        } else {
            final String sql = "UPDATE `question` SET `title`=?, `input_type`=?, `desc`=?, `marks`=?, `options`=?, `answers`=? WHERE `id`=?";
            String options = new Gson().toJson(question.getOptions());
            String answers = new Gson().toJson(question.getAnswers());
            jdbcTemplate.update(sql, question.getTitle(), question.getInputType(), question.getDesc(), Utils.isValidNumber(question.getMarks()) ? question.getMarks() : 0, options, answers,  question.getId());
            return new ResponseEntity<>(question.getId(), OK);
        }
    }

    @Override
    public ResponseEntity<?> list(Integer topicId) {
        final String sql = "SELECT * FROM question WHERE topic_Id=?";
        return new ResponseEntity<>(jdbcTemplate.queryForList(sql, topicId), OK);
    }

    @Override
    public ResponseEntity<?> delete(Integer id) {
        final String sql = "DELETE FROM question WHERE id=?";
        jdbcTemplate.update(sql, id);
        return Utils.success("Deleted", null);
    }
}
