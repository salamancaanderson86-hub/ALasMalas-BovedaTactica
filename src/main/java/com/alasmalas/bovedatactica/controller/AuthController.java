package com.alasmalas.bovedatactica.controller;

import com.alasmalas.bovedatactica.dto.LoginRequestDTO;
import com.alasmalas.bovedatactica.dto.LoginResponseDTO;
import com.alasmalas.bovedatactica.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }
}
