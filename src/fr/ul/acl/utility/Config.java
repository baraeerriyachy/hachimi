package fr.ul.acl.utility;
import java.util.Map;

public final class Config {
    private Config() {}

    public static final Map<String, Map<String, Integer>> DAMAGE = Map.of(
        "ghost", Map.of(
            "island", 5,
            "cave", 10,
            "dungeon", 15
        ),
        "zombie", Map.of(
            "island", 10,
            "cave", 20,
            "dungeon", 30
        ),
        "trap", Map.of(
            "island", 10,
            "cave", 15,
            "dungeon", 20
        )
    );

    public static final Map<String, Map<String, Float>> SPEED = Map.of(
        "ghost", Map.of(
            "island", 0.15f,
            "cave", 0.2f,
            "dungeon", 0.3f
        ),
        "zombie", Map.of(
            "island", 0.02f,
            "cave", 0.03f,
            "dungeon", 0.05f
        )
    );
}