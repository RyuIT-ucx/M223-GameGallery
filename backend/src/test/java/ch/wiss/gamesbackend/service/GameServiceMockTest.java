package ch.wiss.gamesbackend.service;

import ch.wiss.gamesbackend.dto.GameFormDTO;
import ch.wiss.gamesbackend.dto.ReviewFormDTO;
import ch.wiss.gamesbackend.exception.GameNotFoundException;
import ch.wiss.gamesbackend.exception.VersionConflictException;
import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Game;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import ch.wiss.gamesbackend.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class GameServiceMockTest {

    @Mock
    private GameRepository repository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private GameService service;

    private final AppUser anna = new AppUser("anna", "hash", Role.USER);

    @BeforeEach
    void setUp() {
        given(appUserRepository.findByUsername("anna")).willReturn(Optional.of(anna));
    }

    @Test
    void getGameByIdThrowsWhenNotFound() {

        given(repository.findByIdAndOwner(999L, anna)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.getGameById(999L, "anna"))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void createGameSavesEntityWithReviews() {

        GameFormDTO form = new GameFormDTO(
                "Stardew Valley",
                "Simulation",
                "PC",
                "",
                List.of(new ReviewFormDTO("Anna", 5, "Sehr entspannend.")),
                null
        );
        given(repository.save(any(Game.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        service.createGame(form, "anna");

        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Stardew Valley");
        assertThat(captor.getValue().getReviews()).hasSize(1);
        assertThat(captor.getValue().getOwner()).isEqualTo(anna);
    }

    @Test
    void updateGameOfOtherUserThrowsNotFound() {

        GameFormDTO form = new GameFormDTO("Doom", "Shooter", "PC", "", List.of(), 0L);
        given(repository.findByIdAndOwner(5L, anna)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateGame(5L, form, "anna"))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void updateGameWithOldVersionThrowsConflict() {

        Game game = new Game("Doom", "Shooter", "PC", "");
        GameFormDTO form = new GameFormDTO("Doom Eternal", "Shooter", "PC", "", List.of(), 3L);
        given(repository.findByIdAndOwner(5L, anna)).willReturn(Optional.of(game));

        assertThatThrownBy(() -> service.updateGame(5L, form, "anna"))
                .isInstanceOf(VersionConflictException.class);
    }
}

// Dieser Test wurde mit hilfe von Claude erstellt. Er testet den GameService und seine Methoden getGameById() und createGame().//