package com.example.demo;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("admin/123456 -> " + encoder.encode("123456"));
        System.out.println("user1/123456 -> " + encoder.encode("123456"));
    }
}
