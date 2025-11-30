package com.mindtrade.backend.database;

import java.util.List;
import java.util.Map;

public interface DbExecutionService {

    Map<String, Object> executeStoredProcedure(String procedureName, Map<String, Object> inParam);

    Object executeFunction(String functionName, Map<String, Object> param);

}
