package com.findback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// The default generated user is switched off: accounts come from the users table.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class FindBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(FindBackApplication.class, args);
    }
}
