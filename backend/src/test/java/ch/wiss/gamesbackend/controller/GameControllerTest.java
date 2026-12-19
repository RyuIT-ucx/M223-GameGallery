package ch.wiss.gamesbackend.controller;

import ch.wiss.gamesbackend.config.SecurityConfig;
import ch.wiss.gamesbackend.dto.GameDTO;
import ch.wiss.gamesbackend.exception.GameNotFoundException;
import ch.wiss.gamesbackend.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(GameController.class)
@Import(SecurityConfig.class)
public class GameControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private GameService service;

    private JwtRequestPostProcessor anna() {
        return jwt()
                .jwt(token -> token.subject("anna").claim("role", "USER"))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Test
    void getByIdReturns200WithBody() {

        GameDTO dto = new GameDTO(1L, "Hollow Knight", "Metroidvania", "PC", "", List.of(), 0L);
        given(service.getGameById(1L, "anna")).willReturn(dto);

        assertThat(mvc.get().uri("/api/games/1").with(anna()))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.title")
                .isEqualTo("Hollow Knight");
    }

    @Test
    void getByIdReturns404WhenServiceThrows() {

        given(service.getGameById(999L, "anna"))
                .willThrow(new GameNotFoundException(999L));

        assertThat(mvc.get().uri("/api/games/999").with(anna()))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void createWithInvalidBodyReturns400() {

        String invalidJson = """
            {
              "title": "",
              "genre": "Adventure",
              "platform": "PC",
              "imageUrl": "",
              "reviews": [{"reviewerName": "Anna", "rating": 5, "comment": "Top!"}]
            }
            """;

        assertThat(mvc.post().uri("/api/games")
                .with(anna())
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createWithoutLoginReturns401() {

        String json = """
            {
              "title": "Celeste",
              "reviews": [{"reviewerName": "Anna", "rating": 5, "comment": "Top!"}]
            }
            """;

        assertThat(mvc.post().uri("/api/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

// Dieser Test wurde mit hilfe von Claude erstellt. Er testet den GameController und seine Endpunkte, insbesondere die GET- und POST-Methoden.//