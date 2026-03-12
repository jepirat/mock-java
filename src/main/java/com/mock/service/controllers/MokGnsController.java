package com.mock.service.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MokGnsController {

    @PostMapping("/inner-api/passport-info")
    public void minfo(@RequestBody String xml, @RequestHeader Map<String, String> map) {
        System.out.println(xml);
        map.forEach((k,v)->{
            System.out.println(k + ":" + v);
        });
    }

}
