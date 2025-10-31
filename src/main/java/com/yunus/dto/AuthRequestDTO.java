package com.yunus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestDTO {

    @NotBlank(message = "Kullanıcı adı boş olamaz")
    @Size(min = 3, message = "Kullanıcı adı en az 3 karakter olmalıdır")
    private String username;


    @NotBlank(message = "soyad kısmı boş olamaz")
    @Size(min = 3, message = "soyadı en az 3 karakter olmalıdır")
    private String surname;

    @NotBlank(message = "Şifre boş olamaz") //
    @Size(min = 6, message = "Şifre en az 6 karakter olmalıdır")
    private String password;
}


