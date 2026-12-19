package com.example.springboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DatabaseService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Long getTotalRowCount() {
        String query = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'honey2024'";
        List<Map<String, Object>> tables = jdbcTemplate.queryForList(query);
        long totalRowCount = 0;
        for (Map<String, Object> table : tables) {
            String tableName = (String) table.get("TABLE_NAME");
            long rowCount = getRowCount(tableName);
            totalRowCount += rowCount;
        }
        return totalRowCount;
    }

    private long getRowCount(String tableName) {
        String query = "SELECT COUNT(*) FROM " + tableName;
        return jdbcTemplate.queryForObject(query, Long.class);
    }
}
