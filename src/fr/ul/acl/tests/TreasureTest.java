
package fr.ul.acl.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import fr.ul.acl.model.*;
import fr.ul.acl.utility.MapReader;
import fr.ul.acl.view.VisualEffect;

/**
 * Sprint 3 / Sprint 4 :
 * Tests unitaires et d'integration des tresors.
 * Adaptation au nouveau format TMX.
 */
class TreasureTest {

    private final TestMapSupport maps = new TestMapSupport();

    @AfterEach
    void clean() throws IOException {
        maps.clean();
    }

    // ========================================
    // TEST 1 : CREATION D'UN TRESOR
    // ========================================

    @Test
    void coffreExisteSansCollecteInitiale() {

        Plateau p = new Plateau(3, 3);

        Trigger t = new Trigger(
            VisualEffect.getTexture("tresor")
        );

        p.addTreasure(
            1, 1,
            Block.trigger(t)
        );

        assertEquals(1, p.getNombreTotalTresors());
        assertEquals(0, p.getTresorsCollectes());
        assertSame(t, p.getBlockTrigger(1, 1));
    }

    // ========================================
    // TEST 2 : COLLECTE D'UN TRESOR
    // ========================================

    @Test
    void collecterUnTresorAugmenteLeCompteur() {

        Plateau p = new Plateau(3, 3);

        Trigger t = new Trigger(
            VisualEffect.getTexture("tresor")
        );

        p.addTreasure(
            1, 1,
            Block.trigger(t)
        );

        t.setActived();

        assertEquals(1, p.getTresorsCollectes());
    }

    // ========================================
    // TEST 3 : CHARGEMENT D'UN TRESOR TMX
    // ========================================

    @Test
    void lecteurChargeLesTresorsSurUneCarte()
            throws Exception {

        String xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <map version="1.10"
                 tiledversion="1.12.2"
                 orientation="orthogonal"
                 renderorder="right-down"
                 width="3"
                 height="2"
                 tilewidth="30"
                 tileheight="30"
                 infinite="0">

                <tileset firstgid="1"
                         source="../../tsx/grass.tsx"/>

                <tileset firstgid="528"
                         source="../../tsx/animate.tsx"/>

                <tileset firstgid="538"
                         source="../../tsx/entity.tsx"/>

                <layer id="1"
                       name="Ground"
                       width="3"
                       height="2">
                    <data encoding="csv">
                        37,37,37,
                        37,37,37
                    </data>
                </layer>

                <layer id="2"
                       name="Animate"
                       width="3"
                       height="2">
                    <data encoding="csv">
                        0,0,533,
                        0,537,0
                    </data>
                </layer>

                <layer id="3"
                       name="Entity"
                       width="3"
                       height="2">
                    <data encoding="csv">
                        538,0,0,
                        0,0,0
                    </data>
                </layer>

            </map>
            """;

        // Creation du fichier TMX temporaire
        String file = maps.createTmx("island", xml);

        // Chargement du nouveau format
        MapReader reader = new MapReader(file);

        Plateau plateau = reader.getPlateau();

        // Verification de la position du heros
        assertEquals(
            new Point(0, 0),
            reader.getDepart()
        );

        // Verification de la presence du tresor
        assertEquals(
            Block.Type.TRIGGER,
            plateau.getBlockType(2, 0)
        );

        // Verification du compteur total
        assertEquals(
            1,
            plateau.getNombreTotalTresors()
        );

        // Aucun tresor collecte initialement
        assertEquals(
            0,
            plateau.getTresorsCollectes()
        );
    }
}
