
package fr.ul.acl.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public final class GameLevel {

    private static final List<GameLevel> LEVELS = new ArrayList<>();
    public static int LatestDifficulty;

    private static final Path WORLD_PATH =
        Path.of("src/fr/ul/acl/resource/HachimiMap/world");

    public static String[] DIFFICULTIES;
    
    static {
        try {
            List<String> difficulties;

            try (var folders = Files.list(WORLD_PATH)) {
                difficulties = folders
                        .filter(Files::isDirectory)
                        .map(path -> path.getFileName().toString())
                        .toList();
            }

            DIFFICULTIES = difficulties.toArray(new String[0]);

            for (int difficulty = 0; difficulty < DIFFICULTIES.length; difficulty++) {
                Path difficultyPath = WORLD_PATH.resolve(DIFFICULTIES[difficulty]);

                try (var files = Files.list(difficultyPath)) {
                    List<Path> maps = files
                            .filter(path -> path.toString().endsWith(".tmx"))
                            .sorted(Comparator.comparingInt(path -> {
                                String name = path.getFileName().toString()
                                        .replaceFirst("(?i)\\.tmx$", "");

                                return switch (name) {
                                    case "island" -> 1;
                                    case "dungeon" -> 2;
                                    default -> 3;
                                };
                            }))
                            .toList();

                    for (Path map : maps) {
                        String filename = map.getFileName().toString()
                                .replaceFirst("(?i)\\.tmx$", "");

                        String difficultyName = DIFFICULTIES[difficulty];
                        difficultyName = difficultyName.substring(0, 1).toUpperCase()
                                + difficultyName.substring(1);

                        String levelName = filename.substring(0, 1).toUpperCase()
                                + filename.substring(1);

                        LEVELS.add(new GameLevel(
                                levelName + " - " + difficultyName,
                                difficulty + 1,
                                DIFFICULTIES[difficulty] + "/" + filename
                        ));
                    }
                }
            }

            for (int i = 0; i < LEVELS.size(); i++) {
                LEVELS.get(i).unlock();
            }

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final String name;
    private final int difficulty;
    private final String mapFile;
    private boolean darkness;
    private boolean locked;
    private int stars;

    public GameLevel(String name, int difficulty, String mapFile) {
        if (name == null || name.isBlank()
                || difficulty < 0 || difficulty > 3
                || mapFile == null || mapFile.isBlank()) {
            throw new IllegalArgumentException("Informations du niveau invalides.");
        }

        this.name = name;
        this.difficulty = difficulty;
        this.mapFile = mapFile;
        this.locked = true;
        this.darkness = false;
        this.stars = 0;
    }

    // Queries
    public static List<GameLevel> getAvailableLevels() {
        return LEVELS;
    }


    // Getters
    public String getName() {
        return name;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public String getMapFile() {
        return mapFile;
    }

    public boolean isLocked() {
        return locked;
    }

    public int getStars() {
        return stars;
    }

    // Actions
    public void unlock() {
        locked = false;
        LatestDifficulty = this.difficulty;
    }
    

    public void setStars(int stars) {
        if (stars < 0 || stars > 3) {
            throw new IllegalArgumentException("Stars must be between 0 and 3.");
        }

        this.stars = Math.max(this.stars, stars);
    }

    // Actions
    public void setDark() {
        darkness = true;
    }

    // Actions
    public boolean isDark() {
        return darkness;
    }
}
