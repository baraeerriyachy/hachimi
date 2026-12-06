
package fr.ul.acl.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import fr.ul.acl.model.GameLevel;

class GameLevelTest {

    @Test
    void constructeurInitialiseCorrectementLeNiveau() {
        GameLevel level = new GameLevel(
                "Test Level", 2, "moderate/level1.txt");

        assertEquals("Test Level", level.getName());
        assertEquals(2, level.getDifficulty());
        assertEquals("moderate/level1.txt", level.getMapFile());

        assertTrue(level.isLocked());
        assertFalse(level.isDark());
        assertEquals(0, level.getStars());
    }

    @Test
    void constructeurRefuseLesInformationsInvalides() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel(null, 1, "map.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel("", 1, "map.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel("Test", -1, "map.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel("Test", 4, "map.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel("Test", 1, null));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel("Test", 1, ""));
    }

    @Test
    void debloquerUnNiveauLeRendAccessible() {
        GameLevel level = new GameLevel(
                "Test", 2, "moderate/level1.txt");

        assertTrue(level.isLocked());

        level.unlock();

        assertFalse(level.isLocked());
    }

    @Test
    void debloquerUnNiveauMetAJourLaDerniereDifficulte() {
        GameLevel level = new GameLevel(
                "Test", 3, "difficult/level1.txt");

        level.unlock();

        assertEquals(3, GameLevel.LatestDifficulty);
    }

    @Test
    void lesEtoilesRepresententLeMeilleurScoreObtenu() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        level.setStars(2);
        assertEquals(2, level.getStars());

        level.setStars(1);
        assertEquals(2, level.getStars());

        level.setStars(3);
        assertEquals(3, level.getStars());

        level.setStars(0);
        assertEquals(3, level.getStars());
    }

    

    @Test
    void nombreDEtoilesDoitEtreEntreZeroEtTrois() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        assertThrows(IllegalArgumentException.class,
                () -> level.setStars(-1));

        assertThrows(IllegalArgumentException.class,
                () -> level.setStars(4));
    }

    @Test
    void activerObscuriteModifieSonEtat() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        assertFalse(level.isDark());

        level.setDark();

        assertTrue(level.isDark());
    }




    // ==================================================
    // BOUNDARY - Parametres contenant des espaces
    // ==================================================

    @Test
    void boundaryConstructeurRefuseChainesBlanches() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel(
                        "   ", 1, "easy/level1.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> new GameLevel(
                        "Test", 1, "   "));
    }

    // ==================================================
    // BOUNDARY - Bornes valides des etoiles
    // ==================================================

    @Test
    void boundaryEtoilesZeroEtTroisSontValides() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        assertDoesNotThrow(() -> level.setStars(0));
        assertEquals(0, level.getStars());

        assertDoesNotThrow(() -> level.setStars(3));
        assertEquals(3, level.getStars());
    }

    // ==================================================
    // BOUNDARY - Etat conserve apres une erreur
    // ==================================================

    @Test
    void boundaryValeurInvalideNeModifiePasLeScore() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        level.setStars(2);

        assertThrows(IllegalArgumentException.class,
                () -> level.setStars(-1));

        assertEquals(2, level.getStars());

        assertThrows(IllegalArgumentException.class,
                () -> level.setStars(4));

        assertEquals(2, level.getStars());
    }

    // ==================================================
    // CROSSCHECK - Comparaison avec Java
    // ==================================================

    @Test
    void crosscheckMeilleurScoreAvecReference() {
        GameLevel level = new GameLevel(
                "Test", 1, "easy/level1.txt");

        java.util.List<Integer> scores =
                java.util.List.of(1, 3, 0, 2);

        for (int score : scores) {
            level.setStars(score);
        }

        int resultatReference =
                java.util.Collections.max(scores);

        assertEquals(resultatReference, level.getStars());
    }

    // ==================================================
    // REGRESSION - Cartes disponibles dans le projet
    // ==================================================


@Test
void regressionToutesLesCartesAnnonceesExistent()
        throws java.io.IOException {

    java.util.List<GameLevel> niveaux =
            GameLevel.getAvailableLevels();

    assertFalse(
        niveaux.isEmpty(),
        "Aucun niveau disponible dans le projet"
    );

    for (GameLevel level : niveaux) {

        String chemin = "/HachimiMap/world/"
                + level.getMapFile()
                + ".tmx";

        try (java.io.InputStream fichier =
                GameLevelTest.class.getResourceAsStream(chemin)) {

            assertNotNull(
                fichier,
                "Carte introuvable : " + chemin
            );
        }
    }
}

}
