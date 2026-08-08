package com.minimall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShippingRequest(
        @NotBlank(message = "请填写收货人姓名") @Size(max = 30, message = "收货人姓名最长 30 字") String name,
        @NotBlank(message = "请填写完整收货地址") @Size(min = 5, max = 200, message = "请填写完整收货地址") String address,
        @NotBlank(message = "请填写有效电话") @Size(min = 5, max = 20, message = "请填写有效电话") String phone) {
}
