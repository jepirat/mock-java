package com.mock.service.controllers;

import com.mock.service.defs.MagentDefs;
import com.mock.service.dto.UserAccountDataExistReqDto;
import com.mock.service.dto.UserAccountDataExistResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.mock.service.controllers.MbankController.EXIST_IN_MBANK_AND_NO_EXIST_IN_MBUSINESS;
import static com.mock.service.service.TemplateReader.readTemplate;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AuthProviderMockController {

    public static final String PATH = "src/main/resources/mock/autch-provider-by-pin.json";

    @GetMapping(value = "/inner-api/user-account/user-info", produces = MediaType.APPLICATION_JSON_VALUE)
    public String byPin() {
        return readTemplate(PATH);
    }

    @PostMapping(value = "/inner-api/user-account/exists/response")
    public ResponseEntity<UserAccountDataExistResponseDto> existsByPin(@RequestBody UserAccountDataExistReqDto reqDto) {
        if (MagentDefs.NOT_FOUND_IN_MBANK_AND_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(false));
        }

        if (MagentDefs.NOT_FOUND_IN_MBANK_AND_FOUND_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPhoneNumberExist(true).setPinExist(true));
        }

        if (MagentDefs.ONLY_PHONE_EXIST_IN_MBUSINESS.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(true));
        }

        if (MagentDefs.ONLY_PIN_EXIST_IN_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(true).setEmailExist(false).setPhoneNumberExist(false));
        }

        if (MagentDefs.ONLY_EMAIL_EXIST_IN_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(true).setPhoneNumberExist(false));
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_1.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(true));
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_2.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(true).setEmailExist(false).setPhoneNumberExist(false));
        }

        if (MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_3.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(true).setPhoneNumberExist(false));
        }

        if (MagentDefs.EXIST_IN_MBANK_NOT_EXIST_IN_MBUSINESS_NUMBER.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(false));
        }

        if (MagentDefs.PIN_NOT_EQUALS_NUMBER_EXIST_IN_MBUSINESS.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(true).setEmailExist(true).setPhoneNumberExist(true));
        }

        if (MagentDefs.PIN_NOT_EQUALS_NUMBER_NOT_EXIST_IN_MBUSINESS.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(false));
        }

        if (MagentDefs.EXIST_IN_MBANK_AND_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(true).setEmailExist(true).setPhoneNumberExist(true));
        }

        if (MagentDefs.EMAIL_EXIST_IN_MBUSINESS_PHONE.equals(reqDto.getPhoneNumber())) {
            if (reqDto.getEmail().equals("email@email.com")) {
                return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(true).setPhoneNumberExist(false));
            } else {
                return ResponseEntity.ok(new UserAccountDataExistResponseDto().setPinExist(false).setEmailExist(false).setPhoneNumberExist(false));
            }
        }
        return ResponseEntity.notFound().build();
    }

}
