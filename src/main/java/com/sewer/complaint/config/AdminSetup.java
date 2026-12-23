package com.sewer.complaint.config;

import com.sewer.complaint.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Creates the first admin at startup from ADMIN_EMAIL and ADMIN_PASSWORD. */
@Component
public class AdminSetup implements ApplicationRunner {

    private final UserService userService;
    private final String email;
    private final String password;

    public AdminSetup(UserService userService,
                      @Value("${app.admin.email}") String email,
                      @Value("${app.admin.password}") String password) {
        this.userService = userService;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!email.isBlank() && !password.isBlank()) {
            userService.createAdminIfMissing(email, password);
        }
    }
}
