package com.mock.service.magent;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RemoteIdentificationTests {

    RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private WireMockServer regulaMockServer;


    void uploadPassportTest() {

    }

    @BeforeEach
    void prepareResponses() {

    }



}
