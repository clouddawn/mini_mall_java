package com.minimall.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "请输入昵称") @Size(max = 30, message = "昵称最长 30 字") String name,
            @NotBlank(message = "请输入有效的邮箱地址") @Email(message = "请输入有效的邮箱地址") String email,
            @NotBlank(message = "密码至少 6 位") @Size(min = 6, message = "密码至少 6 位") String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "请输入邮箱或昵称") @Size(max = 100) String login,
            @NotBlank(message = "密码至少 6 位") @Size(min = 6, message = "密码至少 6 位") String password) {
    }

    public record NicknameRequest(
            @NotBlank(message = "请输入昵称") @Size(max = 30, message = "昵称最长 30 字") String name) {
    }
}
