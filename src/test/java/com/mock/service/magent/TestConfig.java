package com.mock.service.magent;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class TestConfig {
    @Bean(initMethod = "start", destroyMethod = "stop")
    public WireMockServer mbankGatewayMockServer() {
        return new WireMockServer(40000);
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public WireMockServer authProviderMockServer() {
        return new WireMockServer(40050);
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public WireMockServer regulaMockServer() {return new WireMockServer(40051);}

}
