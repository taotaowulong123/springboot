package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.service.AlarmWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/alarm")
public class AlarmWorkflowController {

    @Autowired
    private AlarmWorkflowService alarmWorkflowService;

    @GetMapping("/dashboard")
    public Result dashboard() {
        return Result.success(alarmWorkflowService.dashboard());
    }

    @GetMapping("/issues")
    public Result issues() {
        return Result.success(alarmWorkflowService.issues());
    }

    @GetMapping("/issues/{issueGroupId}")
    public Result issueDetail(@PathVariable String issueGroupId) {
        return Result.success(alarmWorkflowService.issueDetail(issueGroupId));
    }

    @PostMapping("/replay")
    public Result replay() {
        return Result.success(alarmWorkflowService.replayMockAlarms());
    }

    @PostMapping("/group")
    public Result group() {
        return Result.success(alarmWorkflowService.groupRawAlarms());
    }

    @PostMapping("/recommendation/{issueGroupId}")
    public Result saveRecommendation(@PathVariable String issueGroupId, @RequestBody Map<String, Object> payload) {
        return Result.success(alarmWorkflowService.saveRecommendation(issueGroupId, payload));
    }

    @PostMapping("/package")
    public Result generatePackage(@RequestBody Map<String, Object> payload) {
        return Result.success(alarmWorkflowService.generatePackage(payload));
    }

    @GetMapping("/packages")
    public Result packages() {
        return Result.success(alarmWorkflowService.packages());
    }

    @GetMapping("/packages/{packageId}")
    public Result packageDetail(@PathVariable String packageId) {
        return Result.success(alarmWorkflowService.packageDetail(packageId));
    }

    @PostMapping("/feedback")
    public Result feedback(@RequestBody Map<String, Object> payload) {
        return Result.success(alarmWorkflowService.submitFeedback(payload));
    }

    @GetMapping("/feedback-stats")
    public Result feedbackStats() {
        return Result.success(alarmWorkflowService.feedbackStats());
    }
}
