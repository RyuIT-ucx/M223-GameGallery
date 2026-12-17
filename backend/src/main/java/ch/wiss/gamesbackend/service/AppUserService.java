package ch.wiss.gamesbackend.service;

import ch.wiss.gamesbackend.dto.AppUserDTO;
import ch.wiss.gamesbackend.dto.RegisterRequest;
import ch.wiss.gamesbackend.exception.UsernameTakenException;
import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUserDTO register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);

        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        String hash = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(username, hash, Role.USER);
        AppUser saved = appUserRepository.save(user);

        return new AppUserDTO(saved.getId(), saved.getUsername(), saved.getRole().name());
    }
}
