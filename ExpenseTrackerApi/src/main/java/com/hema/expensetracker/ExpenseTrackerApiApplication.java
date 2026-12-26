package com.hema.expensetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Starting point of the app.
// The exclude stops Spring from making its own default user and password: we use our own JWT login.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ExpenseTrackerApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerApiApplication.class, args);
    }
}
