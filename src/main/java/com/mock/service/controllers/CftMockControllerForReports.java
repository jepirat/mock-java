package com.mock.service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/adapter/api/cft/prom")
public class CftMockControllerForReports {

    @PostMapping
    public ResponseEntity<String> getCft() {
        return ResponseEntity.ok("<CheckClientForMB>ORA-01403: данные не найдены</CheckClientForMB>");
    }
}
