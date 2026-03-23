package com.yezongxi.batch.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SqlExecutor {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void executeSql(String sql) throws Exception {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL cannot be empty");
        }
        String[] sqlStatements = sql.split(";");
        for (String sqlStatement : sqlStatements) {
            String trimmedSql = sqlStatement.trim();
            if (!trimmedSql.isEmpty()) {
                try {
                    log.info("Executing SQL: {}", trimmedSql);
                    jdbcTemplate.execute(trimmedSql);
                    log.info("SQL executed successfully");
                } catch (Exception e) {
                    log.error("Error executing SQL", e);
                    throw e;
                }
            }
        }
    }
}
