package com.example.demo.config;

import com.example.demo.model.Account;
import com.example.demo.model.Role;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initData() {
        return args -> {
            // Tao role neu chua co
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName("ROLE_ADMIN");
                        return roleRepository.save(r);
                    });

            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName("ROLE_USER");
                        return roleRepository.save(r);
                    });

            // Tao account admin neu chua co
            if (accountRepository.findByLoginName("admin").isEmpty()) {
                Account admin = new Account();
                admin.setLoginName("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setRoles(Set.of(adminRole));
                accountRepository.save(admin);
                System.out.println("✅ Tạo tài khoản admin/123456 thành công!");
            }

            // Tao account user1 neu chua co
            if (accountRepository.findByLoginName("user1").isEmpty()) {
                Account user1 = new Account();
                user1.setLoginName("user1");
                user1.setPassword(passwordEncoder.encode("123456"));
                user1.setRoles(Set.of(userRole));
                accountRepository.save(user1);
                System.out.println("✅ Tạo tài khoản user1/123456 thành công!");
            }
        };
    }
}
