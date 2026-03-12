package com.mock.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Schema(description = "Параметры для проверки существования данных пользователя")
@JsonInclude(Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Accessors(chain = true)
public class UserAccountDataExistReqDto {
    @Schema(description = "Номер телефона (с кодом)")
    private String phoneNumber;
    @Schema(description = "E-mail")
    private String email;
    @Schema(description = "Pin (inn)")
    private String pin;
}
