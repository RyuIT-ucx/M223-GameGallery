package ch.wiss.gamesbackend;

import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import ch.wiss.gamesbackend.repository.GameRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
public class GameGalleryApiTest {

    private static final String PASSWORD = "Passwort123";

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final List<String> createdUsernames = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        for (String username : createdUsernames) {
            appUserRepository.findByUsername(username).ifPresent(user -> {
                gameRepository.deleteAll(gameRepository.findByOwner(user));
                appUserRepository.delete(user);
            });
        }
    }

    @Test
    void f1CreateGameWithoutLoginReturns401() {
        assertThat(mvc.post().uri("/api/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 5, "Top!", null)))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void f2CreateOwnGameWithReviewReturns201() throws Exception {
        String token = login(createUser(Role.USER));

        assertThat(mvc.post().uri("/api/games")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 5, "Top!", null)))
                .hasStatus(HttpStatus.CREATED);

        MvcTestResult games = mvc.get().uri("/api/games").header("Authorization", bearer(token)).exchange();
        assertThat(this.<Integer>read(games, "$.length()")).isEqualTo(1);
        assertThat(this.<String>read(games, "$[0].title")).isEqualTo("Celeste");
        assertThat(this.<Integer>read(games, "$[0].reviews[0].rating")).isEqualTo(5);
    }

    @Test
    void f3InvalidReviewSavesNothing() throws Exception {
        String token = login(createUser(Role.USER));

        assertThat(mvc.post().uri("/api/games")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 9, "Top!", null)))
                .hasStatus(HttpStatus.BAD_REQUEST);

        assertThat(mvc.post().uri("/api/games")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 5, "x".repeat(300), null)))
                .hasStatus(HttpStatus.BAD_REQUEST);

        MvcTestResult games = mvc.get().uri("/api/games").header("Authorization", bearer(token)).exchange();
        assertThat(this.<Integer>read(games, "$.length()")).isEqualTo(0);
    }

    @Test
    void f4UserSeesOnlyOwnGames() throws Exception {
        String annaToken = login(createUser(Role.USER));
        String benToken = login(createUser(Role.USER));

        createGame(annaToken, "Anna Spiel");
        createGame(benToken, "Ben Spiel");

        MvcTestResult games = mvc.get().uri("/api/games").header("Authorization", bearer(annaToken)).exchange();
        assertThat(this.<Integer>read(games, "$.length()")).isEqualTo(1);
        assertThat(this.<String>read(games, "$[0].title")).isEqualTo("Anna Spiel");
    }

    @Test
    void f5EditingForeignGameReturns404() throws Exception {
        String annaToken = login(createUser(Role.USER));
        String benToken = login(createUser(Role.USER));

        MvcTestResult created = createGame(annaToken, "Anna Spiel");
        long gameId = readLong(created, "$.id");
        long version = readLong(created, "$.version");

        assertThat(mvc.put().uri("/api/games/" + gameId)
                .header("Authorization", bearer(benToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Gehackt", 1, "", version)))
                .hasStatus(HttpStatus.NOT_FOUND);

        assertThat(mvc.get().uri("/api/games/" + gameId).header("Authorization", bearer(annaToken)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.title")
                .isEqualTo("Anna Spiel");
    }

    @Test
    void f6SecondWindowWithOldVersionReturns409() throws Exception {
        String token = login(createUser(Role.USER));

        MvcTestResult created = createGame(token, "Celeste");
        long gameId = readLong(created, "$.id");
        long version = readLong(created, "$.version");

        assertThat(mvc.put().uri("/api/games/" + gameId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 4, "Fenster 1", version)))
                .hasStatusOk();

        assertThat(mvc.put().uri("/api/games/" + gameId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Celeste", 2, "Fenster 2", version)))
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void f7UserCannotOpenUserManagement() throws Exception {
        String token = login(createUser(Role.USER));

        assertThat(mvc.get().uri("/api/admin/users").header("Authorization", bearer(token)))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void f8AdminManagesUsersAndTheirGames() throws Exception {
        String adminToken = login(createUser(Role.ADMIN));
        String username = newUsername();
        createdUsernames.add(username);

        MvcTestResult createdUser = mvc.post().uri("/api/admin/users")
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(userCreateJson(username, "USER"))
                .exchange();
        assertThat(createdUser).hasStatus(HttpStatus.CREATED);
        long userId = readLong(createdUser, "$.id");
        long userVersion = readLong(createdUser, "$.version");

        MvcTestResult users = mvc.get().uri("/api/admin/users").header("Authorization", bearer(adminToken)).exchange();
        assertThat(this.<List<String>>read(users, "$[*].username")).contains(username);

        assertThat(mvc.put().uri("/api/admin/users/" + userId)
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(userUpdateJson(username, "ADMIN", userVersion)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.role")
                .isEqualTo("ADMIN");

        MvcTestResult createdGame = mvc.post().uri("/api/admin/users/" + userId + "/games")
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Tetris", 5, "", null))
                .exchange();
        assertThat(createdGame).hasStatus(HttpStatus.CREATED);
        long gameId = readLong(createdGame, "$.id");
        long gameVersion = readLong(createdGame, "$.version");

        MvcTestResult games = mvc.get().uri("/api/admin/users/" + userId + "/games")
                .header("Authorization", bearer(adminToken))
                .exchange();
        assertThat(this.<String>read(games, "$[0].title")).isEqualTo("Tetris");

        assertThat(mvc.put().uri("/api/admin/users/" + userId + "/games/" + gameId)
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson("Tetris 99", 4, "", gameVersion)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.title")
                .isEqualTo("Tetris 99");

        assertThat(mvc.delete().uri("/api/admin/users/" + userId + "/games/" + gameId)
                .header("Authorization", bearer(adminToken)))
                .hasStatus(HttpStatus.NO_CONTENT);

        assertThat(mvc.delete().uri("/api/admin/users/" + userId)
                .header("Authorization", bearer(adminToken)))
                .hasStatus(HttpStatus.NO_CONTENT);

        assertThat(mvc.get().uri("/api/admin/users/" + userId)
                .header("Authorization", bearer(adminToken)))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void f9TwoAdminsEditSameUserSecondGets409() throws Exception {
        String firstAdminToken = login(createUser(Role.ADMIN));
        String secondAdminToken = login(createUser(Role.ADMIN));
        String username = createUser(Role.USER);
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();

        assertThat(mvc.put().uri("/api/admin/users/" + user.getId())
                .header("Authorization", bearer(firstAdminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(userUpdateJson(username, "ADMIN", user.getVersion())))
                .hasStatusOk();

        assertThat(mvc.put().uri("/api/admin/users/" + user.getId())
                .header("Authorization", bearer(secondAdminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(userUpdateJson(username, "USER", user.getVersion())))
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void n1PasswordIsStoredAsBcryptHash() {
        String username = newUsername();
        createdUsernames.add(username);

        assertThat(mvc.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "%s"}
                        """.formatted(username, PASSWORD)))
                .hasStatus(HttpStatus.CREATED);

        String hash = appUserRepository.findByUsername(username).orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo(PASSWORD);
        assertThat(hash).startsWith("$2");
        assertThat(passwordEncoder.matches(PASSWORD, hash)).isTrue();
    }

    private String createUser(Role role) {
        String username = newUsername();
        createdUsernames.add(username);
        appUserRepository.save(new AppUser(username, passwordEncoder.encode(PASSWORD), role));
        return username;
    }

    private String newUsername() {
        return "test" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String login(String username) throws Exception {
        MvcTestResult result = mvc.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "%s"}
                        """.formatted(username, PASSWORD))
                .exchange();
        assertThat(result).hasStatusOk();
        return read(result, "$.token");
    }

    private MvcTestResult createGame(String token, String title) {
        MvcTestResult result = mvc.post().uri("/api/games")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson(title, 5, "", null))
                .exchange();
        assertThat(result).hasStatus(HttpStatus.CREATED);
        return result;
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String gameJson(String title, int rating, String comment, Long version) {
        return """
                {
                  "title": "%s",
                  "genre": "Adventure",
                  "platform": "PC",
                  "imageUrl": "",
                  "reviews": [{"reviewerName": "Tester", "rating": %d, "comment": "%s"}],
                  "version": %s
                }
                """.formatted(title, rating, comment, version);
    }

    private String userCreateJson(String username, String role) {
        return """
                {"username": "%s", "password": "%s", "role": "%s"}
                """.formatted(username, PASSWORD, role);
    }

    private String userUpdateJson(String username, String role, Long version) {
        return """
                {"username": "%s", "role": "%s", "version": %d}
                """.formatted(username, role, version);
    }

    private <T> T read(MvcTestResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }

    private long readLong(MvcTestResult result, String path) throws Exception {
        Number number = read(result, path);
        return number.longValue();
    }
}
