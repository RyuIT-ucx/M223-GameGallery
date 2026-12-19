package ch.wiss.gamesbackend;

import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Game;
import ch.wiss.gamesbackend.model.Review;
import ch.wiss.gamesbackend.model.Role;
import ch.wiss.gamesbackend.repository.AppUserRepository;
import ch.wiss.gamesbackend.repository.GameRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Component
public class GameDataSeeder implements CommandLineRunner {

    private final GameRepository gameRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public GameDataSeeder(GameRepository gameRepository,
                          AppUserRepository appUserRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.admin.username}") String adminUsername,
                          @Value("${app.admin.password}") String adminPassword) {
        this.gameRepository = gameRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername.trim().toLowerCase(Locale.ROOT);
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        AppUser admin = findOrCreateAdmin();

        List<Game> gamesWithoutOwner = gameRepository.findByOwnerIsNull();
        for (Game game : gamesWithoutOwner) {
            game.setOwner(admin);
        }
        if (!gamesWithoutOwner.isEmpty()) {
            System.out.println("GameDataSeeder: " + gamesWithoutOwner.size() + " Spiele ohne Besitzer dem Admin zugeteilt.");
        }

        if (gameRepository.count() > 0) {
            System.out.println("GameDataSeeder: DB enthaelt bereits Daten, kein Seeding noetig.");
            return;
        }

        Game zelda = new Game("The Legend of Zelda: Breath of the Wild", "Adventure", "Switch", "");
        zelda.addReview(new Review("Anna", 5, "Riesige offene Welt zum Erkunden."));
        zelda.addReview(new Review("Ben", 4, "Toll, aber die Waffen gehen schnell kaputt."));

        Game hollowKnight = new Game("Hollow Knight", "Metroidvania", "PC", "");
        hollowKnight.addReview(new Review("Anna", 4, "Wunderschoen, aber knackig schwer."));

        Game minecraft = new Game(
                "Minecraft",
                "Sandbox",
                "PC",
                "https://graphicsprings.com/wp-content/uploads/2023/07/image-62-1024x576.png.webp"
        );
        minecraft.addReview(new Review("Ben", 5, "sehr cool, laessig ahahahaha"));
        minecraft.addReview(new Review("Chris", 5, "Baue seit Jahren immer noch weiter."));

        zelda.setOwner(admin);
        hollowKnight.setOwner(admin);
        minecraft.setOwner(admin);

        gameRepository.save(zelda);
        gameRepository.save(hollowKnight);
        gameRepository.save(minecraft);

        System.out.println("GameDataSeeder: " + gameRepository.count() + " Spiele in die DB geschrieben.");
    }

    private AppUser findOrCreateAdmin() {
        return appUserRepository.findByUsername(adminUsername)
                .orElseGet(() -> {
                    String hash = passwordEncoder.encode(adminPassword);
                    System.out.println("GameDataSeeder: Admin '" + adminUsername + "' erstellt.");
                    return appUserRepository.save(new AppUser(adminUsername, hash, Role.ADMIN));
                });
    }
}
