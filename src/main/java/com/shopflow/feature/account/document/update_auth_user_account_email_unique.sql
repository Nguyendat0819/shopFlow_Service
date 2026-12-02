-- Chạy trong SQL Server để đặt email bắt buộc và duy nhất cho account chưa xóa mềm.
-- Nếu email NULL hoặc trùng ở account đang hiệu lực, script dừng để dữ liệu được xử lý thủ công.
USE [ShopFlow];

SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    IF OBJECT_ID(N'ShopFlow.auth_user_account', N'U') IS NULL
    BEGIN
        ;THROW 51010, N'Không tìm thấy bảng ShopFlow.auth_user_account.', 1;
    END;

    IF COL_LENGTH(N'ShopFlow.auth_user_account', N'email') IS NULL
    BEGIN
        ;THROW 51011, N'Không tìm thấy cột auth_user_account.email.', 1;
    END;

    IF EXISTS (SELECT 1 FROM ShopFlow.auth_user_account WHERE email IS NULL)
    BEGIN
        ;THROW 51012, N'Có email NULL; hãy bổ sung email hợp lệ trước khi chạy migration.', 1;
    END;

    IF EXISTS (
        SELECT 1
        FROM sys.columns
        WHERE object_id = OBJECT_ID(N'ShopFlow.auth_user_account', N'U')
          AND name = N'email'
          AND (is_nullable = 1 OR user_type_id <> TYPE_ID(N'nvarchar') OR max_length <> 508)
    )
    BEGIN
        IF EXISTS (
            SELECT 1
            FROM ShopFlow.auth_user_account
            WHERE LEN(email) > 254
        )
        BEGIN
            ;THROW 51013, N'Có email dài hơn 254 ký tự; hãy xử lý dữ liệu trước khi đổi kiểu cột.', 1;
        END;

        ALTER TABLE ShopFlow.auth_user_account
            ALTER COLUMN email NVARCHAR(254) NOT NULL;
    END;

    IF EXISTS (
        SELECT email
        FROM ShopFlow.auth_user_account
        WHERE is_deleted = 0
        GROUP BY email
        HAVING COUNT(*) > 1
    )
    BEGIN
        ;THROW 51014, N'Có email trùng ở các tài khoản chưa xóa mềm; hãy xử lý dữ liệu trước khi tạo unique index.', 1;
    END;

    IF NOT EXISTS (
        SELECT 1
        FROM sys.indexes
        WHERE object_id = OBJECT_ID(N'ShopFlow.auth_user_account', N'U')
          AND name = N'UX_auth_user_account_email_active'
    )
    BEGIN
        CREATE UNIQUE INDEX UX_auth_user_account_email_active
            ON ShopFlow.auth_user_account (email)
            WHERE is_deleted = 0;
    END;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
