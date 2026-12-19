package ch.wiss.gamesbackend.service;

import ch.wiss.gamesbackend.dto.AdminUserCreateDTO;
import ch.wiss.gamesbackend.dto.AdminUserUpdateDTO;
import ch.wiss.gamesbackend.dto.AppUserDTO;
import ch.wiss.gamesbackend.dto.LoginRequest;
import ch.wiss.gamesbackend.dto.LoginResponse;
import ch.wiss.gamesbackend.dto.RegisterRequest;
import ch.wiss.gamesbackend.exception.UserNotFoundException;
import ch.wiss.gamesbackend.exception.UsernameTakenException;
import ch.wiss.gamesbackend.exception.VersionConflictException;
import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import ch.wiss.gamesbackend.repository.GameRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.List;


@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final GameRepository gameRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AppUserService(AppUserRepository appUserRepository,
                          GameRepository gameRepository,
                          PasswordEncoder passwordEncoder,
                          TokenService tokenService) {
        this.appUserRepository = appUserRepository;
        this.gameRepository = gameRepository;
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

        return toDTO(saved);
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

    @Transactional(readOnly = true)
    public List<AppUserDTO> getAllUsers() {
        return appUserRepository.findAll().stream()
                .map(AppUserService::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppUserDTO getUser(Long id) {
        return toDTO(findUser(id));
    }

    @Transactional
    public AppUserDTO createUser(AdminUserCreateDTO form) {
        String username = normalize(form.username());

        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        String hash = passwordEncoder.encode(form.password());
        AppUser saved = appUserRepository.save(new AppUser(username, hash, form.role()));
        return toDTO(saved);
    }

    @Transactional
    public AppUserDTO updateUser(Long id, AdminUserUpdateDTO form) {
        AppUser user = findUser(id);

        if (!form.version().equals(user.getVersion())) {
            throw new VersionConflictException();
        }

        String username = normalize(form.username());
        if (!username.equals(user.getUsername()) && appUserRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        user.setUsername(username);
        user.setRole(form.role());

        if (form.password() != null) {
            user.setPasswordHash(passwordEncoder.encode(form.password()));
        }

        AppUser saved = appUserRepository.saveAndFlush(user);
        return toDTO(saved);
    }

    @Transactional
    public void deleteUser(Long id) {
        AppUser user = findUser(id);
        gameRepository.deleteAll(gameRepository.findByOwner(user));
        appUserRepository.delete(user);
    }

    private AppUser findUser(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private static AppUserDTO toDTO(AppUser user) {
        return new AppUserDTO(user.getId(), user.getUsername(), user.getRole().name(), user.getVersion());
    }

    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
