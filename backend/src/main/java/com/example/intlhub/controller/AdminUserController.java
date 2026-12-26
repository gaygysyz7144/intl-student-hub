package com.example.intlhub.controller;

import com.example.intlhub.dto.SeniorRequest;
import com.example.intlhub.dto.UserResponse;
import com.example.intlhub.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// AI-assisted: needs a valid token; the service checks the ADMIN role
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserAdminService userAdminService;

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @PutMapping("/{id}/senior")
    public UserResponse setSenior(@PathVariable Long id,
                                  @Valid @RequestBody SeniorRequest request,
                                  @RequestAttribute("role") String role) {
        return userAdminService.setSenior(id, request.isSenior(), role);
    }
}
