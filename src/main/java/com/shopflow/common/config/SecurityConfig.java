package com.shopflow.common.config;

import com.shopflow.common.security.AppJwtAuthenticationConverter;
import com.shopflow.common.security.RestSecurityExceptionHandler;
import com.shopflow.feature.account.constant.AccountConst;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// SecurityConfig — cấu hình bảo mật tầng FILTER.
// Mọi request đi qua chuỗi filter này TRƯỚC khi tới controller:
// verify JWT -> dựng Authentication (kèm roles/permission) -> quyết định cho qua hay chặn.
@Configuration               // class định nghĩa bean
@EnableWebSecurity           // bật Spring Security web -> cho phép tự định nghĩa SecurityFilterChain
@EnableMethodSecurity        // bật @PreAuthorize / @PostAuthorize (không có -> các annotation đó bị bỏ qua)
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppJwtAuthenticationConverter appJwtAuthenticationConverter;
    private final RestSecurityExceptionHandler restSecurityExceptionHandler;
    private final CorsProperties  corsProperties;
    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    private static final String[] PUBLIC_ENDPOINTS = {
            "/actuator/health/**",
            "/actuator/info",
            "/actuator/prometheus",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    // Cấu hình xác thực Bearer JWT, các URL công khai và chính sách stateless cho HTTP request.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Bước 1: Cấu hình CORS, REST stateless và tắt CSRF cho xác thực bằng Bearer token.
        http
                // Tắt CSRF: REST stateless dùng Bearer token -> CSRF không áp dụng.
                .csrf(AbstractHttpConfigurer::disable)
                // Bật CORS: tìm bean CorsConfigurationSource theo type.
                .cors(Customizer.withDefaults())
                // Stateless: không tạo session; mỗi request tự mang token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!securityEnabled) {
            // Bước 2: Cho phép request qua trong môi trường đã tắt bảo mật.
            // Tắt xác thực trong môi trường local/test; các request vẫn đi qua bộ lọc ghi log.
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
        // Bước 3: Mở endpoint công khai, xác thực Bearer JWT và gắn handler cho lỗi bảo mật.
        // Rule phân quyền theo URL: khai báo cụ thể trước, anyRequest() để cuối làm mặc định.
        http.authorizeHttpRequests(auth -> auth
                        // Endpoint công khai của luồng auth không cần access JWT; API nghiệp vụ vẫn cần JWT.
                        .requestMatchers(
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_LOGIN_PATH,
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_REFRESH_PATH,
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_LOGOUT_PATH,
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_REGISTER_PATH,
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_FORGOT_PASSWORD_PATH,
                                AccountConst.AUTH_API_BASE_PATH + AccountConst.AUTH_RESET_PASSWORD_PATH
                        ).permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(appJwtAuthenticationConverter))
                        .authenticationEntryPoint(restSecurityExceptionHandler)
                        .accessDeniedHandler(restSecurityExceptionHandler))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restSecurityExceptionHandler)
                        .accessDeniedHandler(restSecurityExceptionHandler));

        // Bước 4: Hoàn tất và trả chuỗi filter đã cấu hình.
        return http.build();
    }

    // Khai báo origin, method và header Angular được phép dùng khi gọi API khác origin.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        // Bước 1: Khai báo các origin, HTTP method và header được phép.
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        // Bước 2: Áp dụng cấu hình cho mọi endpoint và trả nguồn CORS cho Spring Security.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
