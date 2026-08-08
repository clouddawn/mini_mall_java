package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.common.CurrentUser;
import com.minimall.common.PageResult;
import com.minimall.dto.AdminDtos.CategoryRequest;
import com.minimall.dto.AdminDtos.ProductRequest;
import com.minimall.dto.AdminDtos.StatusRequest;
import com.minimall.dto.AdminDtos.UpdateUserRequest;
import com.minimall.dto.ViewDtos.AdminStatsView;
import com.minimall.dto.ViewDtos.CategoryView;
import com.minimall.dto.ViewDtos.OrderView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.dto.ViewDtos.UserAdminView;
import com.minimall.dto.ViewDtos.UserDetailView;
import com.minimall.dto.ViewDtos.UploadedImageView;
import com.minimall.security.CurrentUserHolder;
import com.minimall.service.AdminService;
import com.minimall.service.UploadService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final UploadService uploadService;

    public AdminController(AdminService adminService, UploadService uploadService) {
        this.adminService = adminService;
        this.uploadService = uploadService;
    }

    @PostMapping("/images")
    public ApiResponse<UploadedImageView> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(new UploadedImageView(uploadService.save(file)));
    }

    @GetMapping("/stats")
    public ApiResponse<AdminStatsView> stats() {
        return ApiResponse.ok(adminService.stats());
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<ProductView>> products(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminService.products(page, size));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductView> productDetail(@PathVariable Integer id) {
        return ApiResponse.ok(adminService.productDetail(id));
    }

    @PostMapping("/products")
    public ApiResponse<ProductView> createProduct(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(adminService.createProduct(request));
    }

    @PutMapping("/products/{id}")
    public ApiResponse<ProductView> updateProduct(@PathVariable Integer id,
                                                  @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(adminService.updateProduct(id, request));
    }

    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Integer id) {
        adminService.deleteProduct(id);
        return ApiResponse.ok();
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryView>> categories() {
        return ApiResponse.ok(adminService.categories());
    }

    @GetMapping("/categories/{id}")
    public ApiResponse<CategoryView> categoryDetail(@PathVariable Integer id) {
        return ApiResponse.ok(adminService.categoryDetail(id));
    }

    @PostMapping("/categories")
    public ApiResponse<CategoryView> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok(adminService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<CategoryView> updateCategory(@PathVariable Integer id,
                                                    @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok(adminService.updateCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Integer id) {
        adminService.deleteCategory(id);
        return ApiResponse.ok();
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderView>> orders() {
        return ApiResponse.ok(adminService.orders());
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<OrderView> orderDetail(@PathVariable Integer id) {
        return ApiResponse.ok(adminService.orderDetail(id));
    }

    @PatchMapping("/orders/{id}/status")
    public ApiResponse<Void> updateOrderStatus(@PathVariable Integer id,
                                               @Valid @RequestBody StatusRequest request) {
        adminService.updateOrderStatus(id, request);
        return ApiResponse.ok();
    }

    @GetMapping("/users")
    public ApiResponse<List<UserAdminView>> users() {
        return ApiResponse.ok(adminService.users());
    }

    @GetMapping("/users/{id}")
    public ApiResponse<UserDetailView> userDetail(@PathVariable Integer id) {
        return ApiResponse.ok(adminService.userDetail(id));
    }

    @PutMapping("/users/{id}")
    public ApiResponse<Void> updateUser(@PathVariable Integer id,
                                        @Valid @RequestBody UpdateUserRequest request) {
        CurrentUser current = CurrentUserHolder.get();
        adminService.updateUser(current.id(), id, request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Integer id) {
        CurrentUser current = CurrentUserHolder.get();
        adminService.deleteUser(current.id(), id);
        return ApiResponse.ok();
    }
}
