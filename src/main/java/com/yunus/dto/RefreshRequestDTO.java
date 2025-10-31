package com.yunus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshRequestDTO {

    @NotBlank(message = "Refresh token boş olamaz")
    private String refreshToken;
}
