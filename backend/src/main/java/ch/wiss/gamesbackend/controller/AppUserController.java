package ch.wiss.gamesbackend.controller;

import ch.wiss.gamesbackend.dto.AdminUserCreateDTO;
import ch.wiss.gamesbackend.dto.AdminUserUpdateDTO;
import ch.wiss.gamesbackend.dto.AppUserDTO;
import ch.wiss.gamesbackend.dto.GameDTO;
import ch.wiss.gamesbackend.dto.GameFormDTO;
import ch.wiss.gamesbackend.service.AppUserService;
import ch.wiss.gamesbackend.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AppUserController {

    private final AppUserService appUserService;
    private final GameService gameService;

    public AppUserController(AppUserService appUserService, GameService gameService) {
        this.appUserService = appUserService;
        this.gameService = gameService;
    }

    @GetMapping
    public List<AppUserDTO> getAllUsers() {
        return appUserService.getAllUsers();
    }

    @GetMapping("/{userId}")
    public AppUserDTO getUser(@PathVariable Long userId) {
        return appUserService.getUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppUserDTO createUser(@Valid @RequestBody AdminUserCreateDTO form) {
        return appUserService.createUser(form);
    }

    @PutMapping("/{userId}")
    public AppUserDTO updateUser(@PathVariable Long userId, @Valid @RequestBody AdminUserUpdateDTO form) {
        return appUserService.updateUser(userId, form);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId) {
        appUserService.deleteUser(userId);
    }

    @GetMapping("/{userId}/games")
    public List<GameDTO> getGamesOfUser(@PathVariable Long userId) {
        return gameService.getGamesOfUser(userId);
    }

    @GetMapping("/{userId}/games/{gameId}")
    public GameDTO getGameOfUser(@PathVariable Long userId, @PathVariable Long gameId) {
        return gameService.getGameOfUser(userId, gameId);
    }

    @PostMapping("/{userId}/games")
    @ResponseStatus(HttpStatus.CREATED)
    public GameDTO createGameForUser(@PathVariable Long userId, @Valid @RequestBody GameFormDTO form) {
        return gameService.createGameForUser(userId, form);
    }

    @PutMapping("/{userId}/games/{gameId}")
    public GameDTO updateGameOfUser(@PathVariable Long userId,
                                    @PathVariable Long gameId,
                                    @Valid @RequestBody GameFormDTO form) {
        return gameService.updateGameOfUser(userId, gameId, form);
    }

    @DeleteMapping("/{userId}/games/{gameId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGameOfUser(@PathVariable Long userId, @PathVariable Long gameId) {
        gameService.deleteGameOfUser(userId, gameId);
    }
}
