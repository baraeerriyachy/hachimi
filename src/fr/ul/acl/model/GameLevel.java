package fr.ul.acl.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public final class GameLevel {

    private static final List<GameLevel> LEVELS = new ArrayList<>();
    public static int LatestDifficulty;
    private static final Properties progress = new Properties();
    private static final String SAVE_FILE = "save/progress.properties";

    private static final Path WORLD_PATH =
        Path.of("src/fr/ul/acl/resource/HachimiMap/world");

    public static String[] DIFFICULTIES = {"island", "cave", "dungeon"};
    
    static {
        try {
            for (int difficulty = 0; difficulty < DIFFICULTIES.length; difficulty++) {
                Path difficultyPath = WORLD_PATH.resolve(DIFFICULTIES[difficulty]);

                try (var files = Files.list(difficultyPath)) {
                    List<Path> maps = files
                            .filter(path -> path.toString().endsWith(".tmx"))
                            .sorted()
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

            loadProgress();

            if (LEVELS.stream().noneMatch(level -> !level.locked))
                LEVELS.get(0).unlock();

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final String name;
    private final int difficulty;
    private final String mapFile;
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
        if (!locked)
            return;

        locked = false;
        LatestDifficulty = this.difficulty;

        progress.setProperty(mapFile + ".unlocked", "true");
        saveProgress();
    }
    

    public void setStars(int stars) {
        if (stars < 0 || stars > 3) {
            throw new IllegalArgumentException("Stars must be between 0 and 3.");
        }

        if (stars > this.stars) {
            this.stars = stars;
            progress.setProperty(mapFile + ".stars", String.valueOf(stars));
            saveProgress();
        }
    }

    public static void loadProgress() {
        File file = new File(SAVE_FILE);

        if (!file.exists()) {
            System.out.println("No save file found. Starting a new game.");
        }

        try (FileInputStream input = new FileInputStream(file)) {
            progress.load(input);

            for (GameLevel level : LEVELS) {
                level.locked = !Boolean.parseBoolean(
                        progress.getProperty(level.mapFile + ".unlocked", "false"));

                level.stars = Integer.parseInt(
                        progress.getProperty(level.mapFile + ".stars", "0"));

                if (!level.locked)
                    LatestDifficulty = level.difficulty;
            }

        } catch (IOException | NumberFormatException e) {
            System.err.println("Unable to load progress: " + e.getMessage());
        }
    }


    public static void saveProgress() {
        File file = new File(SAVE_FILE);
        file.getParentFile().mkdirs();

        try (FileOutputStream output = new FileOutputStream(file)) {
            progress.store(output, "Hachimi Progress");
        } catch (IOException e) {
            System.err.println("Unable to save progress: " + e.getMessage());
        }
    }

}
