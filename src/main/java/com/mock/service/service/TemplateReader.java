package com.mock.service.service;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
public class TemplateReader {

    public static String readTemplate(String path) {
        String s;
        try {
            s = Files.readString(Path.of(path));
            if (s.length() > 3000) {
                log.info(s.substring(0, 2999));
            } else {
                log.info(s);
            }

            return s;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
