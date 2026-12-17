package ch.wiss.gamesbackend.controller;

import ch.wiss.gamesbackend.dto.AppUserDTO;
import ch.wiss.gamesbackend.dto.LoginRequest;
import ch.wiss.gamesbackend.dto.LoginResponse;
import ch.wiss.gamesbackend.dto.RegisterRequest;
import ch.wiss.gamesbackend.service.AppUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AppUserDTO register(@Valid @RequestBody RegisterRequest request) {
        return appUserService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return appUserService.login(request);
    }
}
