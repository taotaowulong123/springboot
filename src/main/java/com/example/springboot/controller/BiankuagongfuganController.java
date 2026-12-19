package com.example.springboot.controller;

import com.example.springboot.entity.Biankuagongfugan;
import com.example.springboot.service.BiankuagongfuganService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
public class BiankuagongfuganController {

    @Resource
    private BiankuagongfuganService biankuagongfuganService;

    @GetMapping("/getDataByComponentNameAndId")
    public List<Biankuagongfugan> getDataByComponentNameAndId(@RequestParam String componentName, @RequestParam Long componentId) {
        return biankuagongfuganService.getDataByComponentNameAndId(componentName, componentId);
    }
}
