package ch.wiss.gamesbackend.controller;

import ch.wiss.gamesbackend.dto.GameDTO;
import ch.wiss.gamesbackend.dto.GameFormDTO;
import ch.wiss.gamesbackend.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<GameDTO> getGames(Authentication authentication) {
        return gameService.getGamesOf(authentication.getName());
    }

    @GetMapping("/{id}")
    public GameDTO getGameById(@PathVariable Long id, Authentication authentication) {
        return gameService.getGameById(id, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameDTO createGame(@Valid @RequestBody GameFormDTO form, Authentication authentication) {
        return gameService.createGame(form, authentication.getName());
    }

    @PutMapping("/{id}")
    public GameDTO updateGame(@PathVariable Long id,
                              @Valid @RequestBody GameFormDTO form,
                              Authentication authentication) {
        return gameService.updateGame(id, form, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGame(@PathVariable Long id, Authentication authentication) {
        gameService.deleteGame(id, authentication.getName());
    }
}
