package com.mock.service.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class JiraMock {

    @PostMapping(value = "/rest/api/latest/issue")
    public Map<String, Object> createJiraIssue(@RequestBody Map<String, Object> inputData) {
        inputData.forEach((key, value) -> System.out.println(key + " : " + value));
        return inputData;
    }

    @PostMapping(value = "/inner-api/jira/post-issue")
    public Map<String, Object> createJiraIssue2(@RequestBody Map<String, Object> inputData) {
        inputData.forEach((key, value) -> System.out.println(key + " : " + value));
        return inputData;
    }

}
