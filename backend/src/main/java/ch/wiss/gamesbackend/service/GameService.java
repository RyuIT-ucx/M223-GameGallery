package ch.wiss.gamesbackend.service;

import ch.wiss.gamesbackend.dto.GameDTO;
import ch.wiss.gamesbackend.dto.GameFormDTO;
import ch.wiss.gamesbackend.exception.GameNotFoundException;
import ch.wiss.gamesbackend.exception.UserNotFoundException;
import ch.wiss.gamesbackend.exception.VersionConflictException;
import ch.wiss.gamesbackend.mapper.GameMapper;
import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Game;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import ch.wiss.gamesbackend.repository.GameRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final AppUserRepository appUserRepository;

    public GameService(GameRepository gameRepository, AppUserRepository appUserRepository) {
        this.gameRepository = gameRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional(readOnly = true)
    public List<GameDTO> getGamesOf(String username) {
        return gamesOf(findOwner(username));
    }

    @Transactional(readOnly = true)
    public GameDTO getGameById(Long id, String username) {
        return GameMapper.toDTO(findGame(id, findOwner(username)));
    }

    @Transactional
    public GameDTO createGame(GameFormDTO form, String username) {
        return create(form, findOwner(username));
    }

    @Transactional
    public GameDTO updateGame(Long id, GameFormDTO form, String username) {
        return update(findGame(id, findOwner(username)), form);
    }

    @Transactional
    public void deleteGame(Long id, String username) {
        gameRepository.delete(findGame(id, findOwner(username)));
    }

    @Transactional(readOnly = true)
    public List<GameDTO> getGamesOfUser(Long userId) {
        return gamesOf(findUser(userId));
    }

    @Transactional(readOnly = true)
    public GameDTO getGameOfUser(Long userId, Long gameId) {
        return GameMapper.toDTO(findGame(gameId, findUser(userId)));
    }

    @Transactional
    public GameDTO createGameForUser(Long userId, GameFormDTO form) {
        return create(form, findUser(userId));
    }

    @Transactional
    public GameDTO updateGameOfUser(Long userId, Long gameId, GameFormDTO form) {
        return update(findGame(gameId, findUser(userId)), form);
    }

    @Transactional
    public void deleteGameOfUser(Long userId, Long gameId) {
        gameRepository.delete(findGame(gameId, findUser(userId)));
    }

    private List<GameDTO> gamesOf(AppUser owner) {
        return gameRepository.findAllWithReviewsByOwner(owner).stream()
                .map(GameMapper::toDTO)
                .toList();
    }

    private GameDTO create(GameFormDTO form, AppUser owner) {
        Game game = GameMapper.toEntity(form);
        game.setOwner(owner);
        Game saved = gameRepository.save(game);
        return GameMapper.toDTO(saved);
    }

    private GameDTO update(Game existing, GameFormDTO form) {
        if (form.version() == null || !form.version().equals(existing.getVersion())) {
            throw new VersionConflictException();
        }

        existing.setTitle(form.title());
        existing.setGenre(form.genre());
        existing.setPlatform(form.platform());
        existing.setImageUrl(form.imageUrl());
        existing.setUpdatedAt(LocalDateTime.now());

        existing.getReviews().clear();
        GameMapper.addReviewsFromForm(existing, form);

        Game saved = gameRepository.saveAndFlush(existing);
        return GameMapper.toDTO(saved);
    }

    private AppUser findOwner(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Dein Benutzer existiert nicht mehr."));
    }

    private AppUser findUser(Long userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private Game findGame(Long id, AppUser owner) {
        return gameRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new GameNotFoundException(id));
    }
}
