package com.minimall;

import com.minimall.common.BizException;
import com.minimall.common.CurrentUser;
import com.minimall.entity.User;
import com.minimall.mapper.UserMapper;
import com.minimall.security.JwtService;
import com.minimall.service.UploadService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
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

    @MockBean
    private UploadService uploadService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Test
    void 管理员上传成功返回图片URL() throws Exception {
        User admin = createUser("upload-admin", "ADMIN");
        when(uploadService.save(any(MultipartFile.class))).thenReturn("/uploads/mock.jpg");

        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/api/admin/images").file(file).cookie(adminCookie(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("/uploads/mock.jpg"));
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
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1});
        mockMvc.perform(multipart("/api/admin/images").file(file).cookie(adminCookie(user)))
                .andExpect(status().isForbidden());
    }

    @Test
    void 服务校验失败返回400并透传提示() throws Exception {
        User admin = createUser("upload-admin-2", "ADMIN");
        doThrow(BizException.badRequest("仅支持 jpg/jpeg/png/webp/gif 格式"))
                .when(uploadService).save(any(MultipartFile.class));

        MockMultipartFile file = new MockMultipartFile("file", "bad.svg", "image/svg+xml", new byte[]{1});
        mockMvc.perform(multipart("/api/admin/images").file(file).cookie(adminCookie(admin)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("仅支持 jpg/jpeg/png/webp/gif 格式"));
    }

    private Cookie adminCookie(User user) {
        return new Cookie("token", jwtService.createToken(new CurrentUser(user.getId(), user.getRole())));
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
