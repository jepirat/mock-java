package com.mock.service.controllers;

import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RestController("/api/search/clients/accounts")
public class CftMockControllerForClient
{
    @GetMapping
    public void getClients() {
       log.info("Получение клиентов");
    }
}
