package com.minimall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.minimall.common.BizException;
import com.minimall.dto.AuthDtos.LoginRequest;
import com.minimall.dto.AuthDtos.RegisterRequest;
import com.minimall.dto.ViewDtos.UserView;
import com.minimall.entity.User;
import com.minimall.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final ViewFactory viewFactory;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    public AuthService(UserMapper userMapper, ViewFactory viewFactory) {
        this.userMapper = userMapper;
        this.viewFactory = viewFactory;
    }

    public UserView register(RegisterRequest request) {
        String name = request.name().trim();
        String email = request.email().trim().toLowerCase();

        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .or()
                .eq(User::getName, name));
        if (exists > 0) {
            throw BizException.conflict("该邮箱或昵称已被注册");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        user.setTotalSpent(0);
        user.setMembershipLevel(0);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw BizException.conflict("该邮箱或昵称已被注册");
        }
        return viewFactory.user(user);
    }

    public UserView login(LoginRequest request) {
        String login = request.login().trim();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, login)
                .or()
                .eq(User::getName, login));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw BizException.badRequest("邮箱/昵称或密码不正确");
        }
        return viewFactory.user(user);
    }

    public UserView me(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        return viewFactory.user(user);
    }

    public UserView updateNickname(Integer userId, String name) {
        String trimmed = name.trim();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        if (trimmed.equals(user.getName())) {
            throw BizException.badRequest("昵称未变化");
        }
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getName, trimmed)
                .ne(User::getId, userId));
        if (exists > 0) {
            throw BizException.conflict("该昵称已被使用");
        }
        User update = new User();
        update.setId(userId);
        update.setName(trimmed);
        try {
            userMapper.updateById(update);
        } catch (DuplicateKeyException ex) {
            throw BizException.conflict("该昵称已被使用");
        }
        return viewFactory.user(userMapper.selectById(userId));
    }
}
