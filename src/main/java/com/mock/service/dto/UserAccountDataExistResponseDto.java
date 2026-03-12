package com.mock.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAccountDataExistResponseDto {
    @Schema(description = "Существует ли номер телефона")
    private Boolean phoneNumberExist;
    @Schema(description = "Существует ли email")
    private Boolean emailExist;@Schema(description = "Существует ли pin")
    private Boolean pinExist;
}
