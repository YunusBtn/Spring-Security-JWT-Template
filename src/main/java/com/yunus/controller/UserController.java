package com.yunus.controller;

import com.yunus.dto.*;
import com.yunus.model.UserPrincipal;
import com.yunus.service.JwtService;
import com.yunus.service.MyUserDetailsService;
import com.yunus.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yunus.model.User;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private MyUserDetailsService userDetailsService;


    @PostMapping("/register")
    public UserResponseDTO saveUser(@RequestBody @Valid AuthRequestDTO requestDTO) {

        User savedUser = userService.saveUser(requestDTO);
        UserResponseDTO responseDTO = new UserResponseDTO();

        responseDTO.setId(savedUser.getId());
        responseDTO.setUsername(savedUser.getUsername());
        responseDTO.setSurname(savedUser.getSurname());
        return responseDTO;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody @Valid AuthRequestDTO requestDTO) {

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                requestDTO.getUsername(),
                requestDTO.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(requestDTO.getUsername());

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("roles", roles);

        String accessToken = jwtService.generateToken(extraClaims, userDetails.getUsername());
        String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername());

        UserPrincipal userPrincipal = (UserPrincipal) userDetails;
        String surname = userPrincipal.getSurname();

        LoginResponseDTO responseDTO = new LoginResponseDTO(
                accessToken,
                refreshToken,
                userDetails.getUsername(),
                surname,
                roles
        );

        return responseDTO;

    }

    @PostMapping("refresh")
    public TokenResponseDTO refreshToken(@RequestBody @Valid RefreshRequestDTO refreshDTO) {

        String refreshToken = refreshDTO.getRefreshToken();

        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new IllegalArgumentException("Refresh token boş olamaz.");
        }

        try {
            // 1. Token'dan 'username'i al
            String username = jwtService.extractUsername(refreshToken);

            // 2. Kullanıcıyı DB'den yükle
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 3. Refresh token'ın geçerliliğini kontrol et
            if (jwtService.validateToken(refreshToken, userDetails)) {

                // 4. KRİTİK GÜNCELLEME: (Rollerin kaybolmaması için)
                // 'login' metodundaki gibi, rolleri tekrar al
                List<String> roles = userDetails.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList());

                Map<String, Object> extraClaims = new HashMap<>();
                extraClaims.put("roles", roles);

                // 5. Yeni Access Token'ı 'extraClaims' ile (roller dahil) üret
                String newAccessToken = jwtService.generateToken(extraClaims, userDetails.getUsername());

                // 6. Yanıtı 'Map' yerine DTO olarak döndür
                return new TokenResponseDTO(newAccessToken, refreshToken);
            }

        } catch (Exception e) {
            throw new RuntimeException("Refresh Token geçersiz veya süresi dolmuş.");
        }

        throw new RuntimeException("Refresh Token doğrulanamadı.");
    }
}
