package com.example.springboot.controller;

import com.example.springboot.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    @Autowired
    private DatabaseService databaseService;

    @GetMapping("/totalRowCount")
    public Long getTotalRowCount() {
        return databaseService.getTotalRowCount();
    }

}
