package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.common.CurrentUser;
import com.minimall.dto.AuthDtos.LoginRequest;
import com.minimall.dto.AuthDtos.NicknameRequest;
import com.minimall.dto.AuthDtos.RegisterRequest;
import com.minimall.dto.ViewDtos.UserView;
import com.minimall.security.CurrentUserHolder;
import com.minimall.security.JwtService;
import com.minimall.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/auth/register")
    public ApiResponse<UserView> register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        UserView user = authService.register(request);
        setTokenCookie(response, user);
        return ApiResponse.ok(user);
    }

    @PostMapping("/auth/login")
    public ApiResponse<UserView> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        UserView user = authService.login(request);
        setTokenCookie(response, user);
        return ApiResponse.ok(user);
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me() {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(authService.me(current.id()));
    }

    @PutMapping("/me/nickname")
    public ApiResponse<UserView> updateNickname(@Valid @RequestBody NicknameRequest request) {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(authService.updateNickname(current.id(), request.name()));
    }

    private void setTokenCookie(HttpServletResponse response, UserView user) {
        String token = jwtService.createToken(new CurrentUser(user.id(), user.role()));
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
