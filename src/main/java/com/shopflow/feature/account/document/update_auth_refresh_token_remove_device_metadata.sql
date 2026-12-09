-- Xóa metadata thiết bị và IP khỏi các phiên refresh token.
IF OBJECT_ID(N'ShopFlow.auth_refresh_token', N'U') IS NOT NULL
BEGIN
    IF COL_LENGTH(N'ShopFlow.auth_refresh_token', N'device_name') IS NOT NULL
    BEGIN
        ALTER TABLE ShopFlow.auth_refresh_token DROP COLUMN device_name;
    END;

    IF COL_LENGTH(N'ShopFlow.auth_refresh_token', N'ip_address') IS NOT NULL
    BEGIN
        ALTER TABLE ShopFlow.auth_refresh_token DROP COLUMN ip_address;
    END;
END;
