package com.shopflow.common.module;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ShopFlowModule {

    // Mã module và tên package tương ứng với các feature backend hiện có.
    ACCOUNT("ACCOUNT", "account"),
    CATALOG("CATALOG", "catalog"),
    INVENTORY("INVENTORY", "inventory"),
    CART("CART", "cart"),
    ORDER("ORDER", "order"),
    PAYMENT("PAYMENT", "payment"),
    CHAT("CHAT", "chat"),
    ANALYTICS("ANALYTICS", "analytics");

    private static final String FEATURE_PACKAGE_PREFIX = "com.shopflow.feature.";

    // Mã lưu trong module_code.
    String code;

    // Tên package con và tiền tố URL của phân hệ.
    String packageName;

    // Trả tiền tố URL mặc định theo tên phân hệ, ví dụ /account.
    public String getUrlPrefix() {
        return "/" + packageName;
    }

    // Trả package gốc theo cấu trúc com.shopflow.feature.<packageName>.
    public String getBasePackage() {
        return FEATURE_PACKAGE_PREFIX + packageName;
    }
}
