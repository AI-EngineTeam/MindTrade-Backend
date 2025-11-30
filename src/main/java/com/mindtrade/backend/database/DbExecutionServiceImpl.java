package com.mindtrade.backend.database;

import com.mindtrade.backend.database.DbExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class DbExecutionServiceImpl implements DbExecutionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Value("${database}")
    private String database;

    @Override
    public Map<String, Object> executeStoredProcedure(String procedureName, Map<String, Object> inParam) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName(procedureName)
                .withCatalogName(database)
                .execute(new MapSqlParameterSource(inParam));
    }

    @Override
    public Object executeFunction(String functionName, Map<String, Object> param) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withFunctionName(functionName)
                .withCatalogName(database)
                .executeFunction(Object.class, new MapSqlParameterSource(param));
    }

}
