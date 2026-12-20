package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.services.AuthService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final AdminRepository admins;
    private final AuthService auth;

    public AdminController(AdminRepository admins, AuthService auth) {
        this.admins = admins;
        this.auth = auth;
    }

    @PostMapping({"", "/login"})
    public Map<String, String> login(@RequestBody Login login) {
        Admin admin = admins.findByUsername(login.getIdentifier());
        return auth.login(login, "admin", admin == null ? null : admin.getPassword());
    }
}
