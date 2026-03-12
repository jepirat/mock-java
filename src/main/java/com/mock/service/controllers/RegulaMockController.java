package com.mock.service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.mock.service.service.TemplateReader.readTemplate;

@RestController
@RequiredArgsConstructor
public class RegulaMockController {

    public static final String PATH = "src/main/resources/mock/regula.json";

    @PostMapping("/api/process")
    public String regula() {
        return readTemplate(PATH);
    }
}
