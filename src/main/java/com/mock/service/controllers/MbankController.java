package com.mock.service.controllers;

import com.mock.service.defs.MagentDefs;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.mock.service.service.TemplateReader.readTemplate;

@RestController
@RequiredArgsConstructor
public class MbankController {

    public static final String EXIST_IN_MBANK_AND_NO_EXIST_IN_MBUSINESS = "src/main/resources/mock/magent/exist-in-mbank-not-exist-in-mbusiness.json";
    public static final String VIDEO_IDENT_PATH = "src/main/resources/mock/magent/mbank-video-ident.json";
    public static final String PHONE_EXIST_PATH = "src/main/resources/mock/magent/mbank-ok-1.json";
    public static final String PIN_EXIST_PATH = "src/main/resources/mock/magent/mbank-ok-2.json";
    public static final String EMAIL_EXIST_PATH = "src/main/resources/mock/magent/mbank-ok-3.json";
    public static final String EXIST_IN_MBANK_AND_MBUSINESS_PATH = "src/main/resources/mock/magent/exist-in-mbank-and-exist-in-mbusiness.json";
    public static final String EMAIL_EXIST_PATH_USER_NOT_EXIST = "src/main/resources/mock/magent/emai-exist.json";


    @GetMapping("/inner-api/clients/info/byPhone")
    public ResponseEntity<String> minfo(@RequestParam String phone) {
        if (MagentDefs.UNSUPPORTED_ROLE_PHONE.equals(phone)) {
            return ResponseEntity.ok(readTemplate(VIDEO_IDENT_PATH));
        }
        if (MagentDefs.NOT_FOUND_IN_MBANK_AND_MBUSINESS_PHONE.equals(phone)) {
            return ResponseEntity.notFound().build();
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_1.equals(phone)) {
            return ResponseEntity.ok(readTemplate(PHONE_EXIST_PATH));
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_2.equals(phone)) {
            return ResponseEntity.ok(readTemplate(PIN_EXIST_PATH));
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_3.equals(phone)) {
            return ResponseEntity.ok(readTemplate(EMAIL_EXIST_PATH));
        }

        if (MagentDefs.EXIST_IN_MBANK_NOT_EXIST_IN_MBUSINESS_NUMBER.equals(phone)) {
            return ResponseEntity.ok(readTemplate(EXIST_IN_MBANK_AND_NO_EXIST_IN_MBUSINESS));
        }

        if (MagentDefs.PIN_NOT_EQUALS_NUMBER_EXIST_IN_MBUSINESS.equals(phone)) {
            return ResponseEntity.ok(readTemplate(PHONE_EXIST_PATH));
        }

        if (MagentDefs.PIN_NOT_EQUALS_NUMBER_NOT_EXIST_IN_MBUSINESS.equals(phone)) {
            return ResponseEntity.ok(readTemplate(PHONE_EXIST_PATH));
        }

        if (MagentDefs.EXIST_IN_MBANK_AND_MBUSINESS_PHONE.equals(phone)) {
            return ResponseEntity.ok(readTemplate(EXIST_IN_MBANK_AND_MBUSINESS_PATH));
        }

        if (MagentDefs.EMAIL_EXIST_IN_MBUSINESS_PHONE.equals(phone)) {
            return ResponseEntity.ok(readTemplate(EMAIL_EXIST_PATH_USER_NOT_EXIST));
        }

        return ResponseEntity.notFound().build();
    }
}
