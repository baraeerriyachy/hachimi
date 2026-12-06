
package fr.ul.acl.tests;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Gestion des cartes temporaires utilisees par les tests.
 * Les cartes originales du jeu ne sont pas modifiees.
 */
final class TestMapSupport {

    private final List<Path> created = new ArrayList<>();

    private Path testClasspath() throws URISyntaxException {
        return Paths.get(
            TestMapSupport.class
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI()
        );
    }

    private String nouveauNom() {
        return "acl_test_" +
            UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Ancien format TXT.
     * Conserve temporairement pour migrer les anciens tests.
     */
    String create(String difficulty, String content)
            throws IOException, URISyntaxException {

        Path folder = testClasspath()
            .resolve("map")
            .resolve(difficulty);

        Files.createDirectories(folder);

        String name = nouveauNom() + ".txt";
        Path file = folder.resolve(name);

        Files.writeString(
            file,
            content,
            StandardCharsets.UTF_8
        );

        created.add(file);

        return difficulty + "/" + name;
    }

    /**
     * Nouveau format TMX.
     * Le contenu doit etre un document TMX valide.
     *
     * Exemple de resultat : island/acl_test_xxxxx
     */
    String createTmx(String world, String xml)
            throws IOException, URISyntaxException {

        Path folder = testClasspath()
            .resolve("HachimiMap")
            .resolve("world")
            .resolve(world);

        Files.createDirectories(folder);

        String name = nouveauNom();
        Path file = folder.resolve(name + ".tmx");

        Files.writeString(
            file,
            xml,
            StandardCharsets.UTF_8
        );

        created.add(file);

        // MapReader ajoute lui-meme l'extension .tmx
        return world + "/" + name;
    }

    /**
     * Supprime uniquement les cartes temporaires
     * creees par cette instance.
     */
    void clean() throws IOException {

        for (Path file : created) {
            Files.deleteIfExists(file);
        }

        created.clear();
    }
}
