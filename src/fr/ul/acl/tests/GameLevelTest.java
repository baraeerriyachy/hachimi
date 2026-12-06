
package fr.ul.acl.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import fr.ul.acl.model.Hero;

/**
 * Sprint 3 / Sprint 4 :
 * Tests unitaires et de regression du heros.
 *
 * Adaptation aux nouveaux points de vie :
 * MAX_HP = 1000.
 */
class HeroTest {

    // ========================================
    // TEST 1 : INITIALISATION
    // ========================================

    @Test
    void constructeurInitialiseCorrectementLeHero() {

        Hero hero = new Hero(2.0f, 3.0f);

        assertEquals(1000, hero.getMaxHp());

        assertEquals(
            hero.getMaxHp(),
            hero.getHealthPoints()
        );

        assertEquals(2.0f, hero.getPos().x);
        assertEquals(3.0f, hero.getPos().y);

        assertEquals("idle", hero.getAnimationState());
        assertEquals("front", hero.getAnimationDirection());

        assertFalse(hero.isDead());
    }

    // ========================================
    // TEST 2 : DIRECTION INITIALE
    // ========================================

    @Test
    void directionInitialeEstFront() {

        Hero hero = new Hero(1.0f, 1.0f);

        assertEquals(
            "front",
            hero.getAnimationDirection()
        );
    }

    // ========================================
    // TEST 3 : DIRECTIONS DE DEPLACEMENT
    // ========================================

    @Test
    void animationDirectionSuitLaDirectionDuDeplacement() {

        Hero hero = new Hero(1.0f, 1.0f);

        hero.setDirection(1, 0);
        assertEquals("right", hero.getAnimationDirection());

        hero.setDirection(-1, 0);
        assertEquals("left", hero.getAnimationDirection());

        hero.setDirection(0, 1);
        assertEquals("front", hero.getAnimationDirection());

        hero.setDirection(0, -1);
        assertEquals("back", hero.getAnimationDirection());
    }

    // ========================================
    // TEST 4 : CONSERVATION DE LA DIRECTION
    // ========================================

    @Test
    void animationDirectionConserveLaDerniereDirectionQuandHeroEstImmobile() {

        Hero hero = new Hero(1.0f, 1.0f);

        hero.setDirection(1, 0);

        assertEquals(
            "right",
            hero.getAnimationDirection()
        );

        hero.setDirection(0, 0);

        assertEquals(
            "right",
            hero.getAnimationDirection()
        );
    }

    // ========================================
    // TEST 5 : ETATS D'ANIMATION
    // ========================================

    @Test
    void animationStateChangeSelonLaDirection() {

        Hero hero = new Hero(1.0f, 1.0f);

        assertEquals("idle", hero.getAnimationState());

        hero.setDirection(1, 0);

        assertEquals("walk", hero.getAnimationState());

        hero.setDirection(0, 0);

        assertEquals("idle", hero.getAnimationState());
    }

    // ========================================
    // TEST 6 : TELEPORTATION
    // ========================================

    @Test
    void teleportDeplaceLeHero() {

        Hero hero = new Hero(1.0f, 2.0f);

        hero.teleport(5, 7);

        assertEquals(5.0f, hero.getPos().x);
        assertEquals(7.0f, hero.getPos().y);
    }

    // ========================================
    // TEST 7 : RECEPTION DES DEGATS
    // ========================================

    @Test
    void recevoirDesDegatsDiminueLesPointsDeVie() {

        Hero hero = new Hero(1.0f, 1.0f);

        int vieInitiale = hero.getHealthPoints();

        assertTrue(hero.takeDamage(30));

        assertEquals(
            vieInitiale - 30,
            hero.getHealthPoints()
        );

        assertEquals("hurt", hero.getAnimationState());

        assertFalse(hero.isDead());
    }

    // ========================================
    // TEST 8 : DEGATS SUPERIEURS A LA VIE
    // ========================================

    @Test
    void degatsNePeuventPasDepasserLesPointsDeVieRestants() {

        Hero hero = new Hero(1.0f, 1.0f);

        int degats = hero.getMaxHp() + 50;

        assertTrue(hero.takeDamage(degats));

        assertEquals(0, hero.getHealthPoints());

        assertTrue(hero.isDead());
    }

    // ========================================
    // TEST 9 : DEGATS INVALIDES
    // ========================================

    @Test
    void degatsInvalidesSontRefuses() {

        Hero hero = new Hero(1.0f, 1.0f);

        int vieInitiale = hero.getHealthPoints();

        assertFalse(hero.takeDamage(0));

        assertFalse(hero.takeDamage(-10));

        assertEquals(
            vieInitiale,
            hero.getHealthPoints()
        );

        assertFalse(hero.isDead());
    }

    // ========================================
    // TEST 10 : HEROS DEJA MORT
    // ========================================

    @Test
    void unHeroMortNePeutPlusRecevoirDeDegats()
            throws InterruptedException {

        Hero hero = new Hero(1.0f, 1.0f);

        // Infliger des degats mortels
        assertTrue(
            hero.takeDamage(hero.getMaxHp())
        );

        assertEquals(0, hero.getHealthPoints());
        assertTrue(hero.isDead());

        // Attendre la fin de l'invulnerabilite
        Thread.sleep(1100);

        // Un heros mort refuse les degats
        assertFalse(hero.takeDamage(10));

        assertEquals(0, hero.getHealthPoints());

        assertTrue(hero.isDead());
    }

    // ========================================
    // TEST 11 : INVULNERABILITE IMMEDIATE
    // ========================================

    @Test
    void heroEstInvulnerablePendantUneSecondeApresAvoirSubiDesDegats() {

        Hero hero = new Hero(1.0f, 1.0f);

        int vieInitiale = hero.getHealthPoints();

        assertTrue(hero.takeDamage(20));

        assertFalse(hero.takeDamage(20));

        assertEquals(
            vieInitiale - 20,
            hero.getHealthPoints()
        );
    }

    // ========================================
    // TEST 12 : FIN DE L'INVULNERABILITE
    // ========================================

    @Test
    void heroPeutRecevoirDesDegatsApresLaFinDeLInvulnerabilite()
            throws InterruptedException {

        Hero hero = new Hero(1.0f, 1.0f);

        int vieInitiale = hero.getHealthPoints();

        // Premier coup
        assertTrue(hero.takeDamage(20));

        assertEquals(
            vieInitiale - 20,
            hero.getHealthPoints()
        );

        // Attendre plus d'une seconde
        Thread.sleep(1100);

        // Deuxieme coup
        assertTrue(hero.takeDamage(20));

        assertEquals(
            vieInitiale - 40,
            hero.getHealthPoints()
        );
    }
}
