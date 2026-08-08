package com.minimall;

import com.minimall.common.CurrentUser;
import com.minimall.entity.User;
import com.minimall.mapper.UserMapper;
import com.minimall.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UploadImageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Test
    void 管理员上传成功返回url且文件落盘() throws Exception {
        User admin = createUser("upload-admin", "ADMIN");
        Cookie cookie = adminCookie(admin);
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1, 2, 3});

        String body = mockMvc.perform(multipart("/api/admin/images").file(file).cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value(org.hamcrest.Matchers.startsWith("/uploads/")))
                .andReturn().getResponse().getContentAsString();

        JsonNode json = objectMapper.readTree(body);
        String url = json.path("data").path("url").asText();
        String filename = url.substring("/uploads/".length());
        assertThat(Files.exists(Path.of(uploadDir).resolve(filename))).isTrue();
    }

    @Test
    void 未登录上传返回401() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1});
        mockMvc.perform(multipart("/api/admin/images").file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 普通用户上传返回403() throws Exception {
        User user = createUser("upload-user", "USER");
        Cookie cookie = new Cookie("token", jwtService.createToken(new CurrentUser(user.getId(), user.getRole())));
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1});
        mockMvc.perform(multipart("/api/admin/images").file(file).cookie(cookie))
                .andExpect(status().isForbidden());
    }

    @Test
    void 非法类型上传返回400() throws Exception {
        User admin = createUser("upload-admin-2", "ADMIN");
        Cookie cookie = adminCookie(admin);
        MockMultipartFile file = new MockMultipartFile("file", "bad.svg", "image/svg+xml", new byte[]{1});
        mockMvc.perform(multipart("/api/admin/images").file(file).cookie(cookie))
                .andExpect(status().isBadRequest());
    }

    private Cookie adminCookie(User admin) {
        return new Cookie("token", jwtService.createToken(new CurrentUser(admin.getId(), admin.getRole())));
    }

    private User createUser(String name, String role) {
        User user = new User();
        user.setEmail(name + "@minimall.dev");
        user.setName(name);
        user.setPassword(encoder.encode("password123"));
        user.setRole(role);
        user.setTotalSpent(0);
        user.setMembershipLevel(0);
        userMapper.insert(user);
        return user;
    }
}
