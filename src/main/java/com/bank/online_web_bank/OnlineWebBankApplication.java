package com.bank.online_web_bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.bank.online_web_bank.repository")
public class OnlineWebBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineWebBankApplication.class, args);
    }
}