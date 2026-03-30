package com.example.demo.config;

import com.example.demo.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private AccountService accountService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cau hinh AuthenticationManager su dung AccountService
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig)
            throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // Cau hinh HttpSecurity
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // Chi ADMIN moi co the tao, sua, xoa san pham
                .requestMatchers("/products/create", "/products/edit/**", "/products/delete/**")
                    .hasRole("ADMIN")
                // Ca ADMIN va USER deu xem duoc danh sach san pham
                .requestMatchers("/products/**").hasAnyRole("ADMIN", "USER")
                // Gio hang va dat hang cho tat ca user da dang nhap
                .requestMatchers("/cart/**", "/order/**").hasAnyRole("ADMIN", "USER")
                // Static resources khong can xac thuc
                .requestMatchers("/images/**", "/css/**", "/js/**").permitAll()
                // Tat ca cac request khac can dang nhap
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .defaultSuccessUrl("/products", true)
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
            );

        return http.build();
    }
}
