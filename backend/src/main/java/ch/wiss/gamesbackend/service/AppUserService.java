package ch.wiss.gamesbackend.service;

import ch.wiss.gamesbackend.dto.AppUserDTO;
import ch.wiss.gamesbackend.dto.LoginRequest;
import ch.wiss.gamesbackend.dto.LoginResponse;
import ch.wiss.gamesbackend.dto.RegisterRequest;
import ch.wiss.gamesbackend.exception.UsernameTakenException;
import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.List;


@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AppUserService(AppUserRepository appUserRepository,
                          PasswordEncoder passwordEncoder,
                          TokenService tokenService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public AppUserDTO register(RegisterRequest request) {
        String username = normalize(request.username());

        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        String hash = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(username, hash, Role.USER);
        AppUser saved = appUserRepository.save(user);

        return new AppUserDTO(saved.getId(), saved.getUsername(), saved.getRole().name());
    }

    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(normalize(request.username()))
                .orElseThrow(() -> new BadCredentialsException("Name oder Passwort stimmt nicht."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Name oder Passwort stimmt nicht.");
        }

        String token = tokenService.createToken(user);
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }

    public List<AppUserDTO> getAllUsers() {
        return appUserRepository.findAll().stream()
            .map(user -> new AppUserDTO(
                    user.getId(),
                    user.getUsername(),
                    user.getRole().name()))
            .toList();
    }


    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
