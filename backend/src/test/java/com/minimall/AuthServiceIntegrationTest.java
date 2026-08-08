package com.minimall;

import com.minimall.common.BizException;
import com.minimall.dto.AuthDtos.LoginRequest;
import com.minimall.dto.AuthDtos.RegisterRequest;
import com.minimall.dto.ViewDtos.UserView;
import com.minimall.entity.User;
import com.minimall.mapper.UserMapper;
import com.minimall.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Test
    void 注册成功并默认普通用户角色() {
        UserView user = authService.register(new RegisterRequest("测试用户", "test@minimall.dev", "password123"));
        assertThat(user.id()).isNotNull();
        assertThat(user.role()).isEqualTo("USER");
        assertThat(user.name()).isEqualTo("测试用户");
    }

    @Test
    void 重复邮箱或昵称注册被拒绝() {
        authService.register(new RegisterRequest("张三", "zhang@minimall.dev", "password123"));
        assertThatThrownBy(() -> authService.register(new RegisterRequest("李四", "zhang@minimall.dev", "password123")))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("已被注册");
        assertThatThrownBy(() -> authService.register(new RegisterRequest("张三", "li@minimall.dev", "password123")))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("已被注册");
    }

    @Test
    void 支持邮箱或昵称登录且密码错误被拒绝() {
        authService.register(new RegisterRequest("王五", "wang@minimall.dev", "password123"));
        assertThat(authService.login(new LoginRequest("wang@minimall.dev", "password123")).name()).isEqualTo("王五");
        assertThat(authService.login(new LoginRequest("王五", "password123")).name()).isEqualTo("王五");
        assertThatThrownBy(() -> authService.login(new LoginRequest("王五", "wrongpass")))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("不正确");
    }

    @Test
    void 修改昵称成功且重名被拒绝() {
        UserView user = authService.register(new RegisterRequest("赵六", "zhao@minimall.dev", "password123"));
        authService.register(new RegisterRequest("已占用", "occupy@minimall.dev", "password123"));

        UserView updated = authService.updateNickname(user.id(), "新昵称");
        assertThat(updated.name()).isEqualTo("新昵称");

        assertThatThrownBy(() -> authService.updateNickname(user.id(), "已占用"))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("已被使用");
        assertThatThrownBy(() -> authService.updateNickname(user.id(), "新昵称"))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("未变化");
    }

    @Test
    void 密码以bcrypt存储() {
        authService.register(new RegisterRequest("密码用户", "hash@minimall.dev", "password123"));
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getEmail, "hash@minimall.dev"));
        assertThat(user.getPassword()).startsWith("$2");
        assertThat(encoder.matches("password123", user.getPassword())).isTrue();
    }
}
