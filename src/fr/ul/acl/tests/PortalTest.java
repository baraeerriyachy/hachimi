package fr.ul.acl.tests;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import fr.ul.acl.engine.Cmd;
import fr.ul.acl.model.*;
import fr.ul.acl.utility.MapReader;

/** Sprint 3 : tests de la porte de teleportation. */
class PortalTest {
    private final TestMapSupport maps = new TestMapSupport();
    private static final float EPS = 0.0001f;

   
private String map() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10"
             tiledversion="1.12.2"
             orientation="orthogonal"
             renderorder="right-down"
             width="5"
             height="4"
             tilewidth="30"
             tileheight="30"
             infinite="0">

            <tileset firstgid="1"
                     source="../../tsx/grass.tsx"/>

            <tileset firstgid="528"
                     source="../../tsx/animate.tsx"/>

            <tileset firstgid="538"
                     source="../../tsx/entity.tsx"/>

            <layer id="1" name="Ground"
                   width="5" height="4">
                <data encoding="csv">
                    37,37,37,37,37,
                    37,37,37,37,37,
                    37,37,37,37,37,
                    37,37,37,37,37
                </data>
            </layer>

            <layer id="2" name="Animate"
                   width="5" height="4">
                <data encoding="csv">
                    0,0,0,0,0,
                    0,0,0,0,0,
                    0,0,0,0,0,
                    0,0,0,537,0
                </data>
            </layer>

            <layer id="3" name="Entity"
                   width="5" height="4">
                <data encoding="csv">
                    0,0,0,0,0,
                    0,538,0,0,0,
                    0,0,0,0,0,
                    0,0,0,0,0
                </data>
            </layer>

            <objectgroup id="4" name="Animate_id">

                <object id="1"
                        name="P1"
                        type="portal"
                        x="60"
                        y="30"/>

                <object id="2"
                        name="P1"
                        type="destination"
                        x="60"
                        y="90"/>

            </objectgroup>

        </map>
        """;

    return maps.createTmx("island", xml);
}


    @AfterEach void clean() throws IOException { maps.clean(); }

    @Test void lecteurAssociePortailADestination() throws Exception {
        MapReader reader = new MapReader(map());
        Plateau p = reader.getPlateau();
        assertEquals(Block.Type.PORTAL, p.getBlockType(2, 1));
        assertEquals(new Point(2, 3), p.interact(new Position(2, 1)).destination());
    }

    @Test void interactionAvecPortailDeclencheEffet() throws Exception {
        HachimiGame game = new HachimiGame(new GameLevel("Portail", 1, map()));
        game.evolve(Cmd.RIGHT);
        game.evolve(Cmd.RIGHT);
        game.evolve(Cmd.INTERACT);
        assertEquals("lightning", game.getVisualEffect());
        assertEquals(1.4f, game.getHero().getPos().x, EPS);
    }

    @Test void finAnimationTeleporteVersDestination() throws Exception {
        HachimiGame game = new HachimiGame(new GameLevel("Portail", 1, map()));
        game.evolve(Cmd.RIGHT);
        game.evolve(Cmd.RIGHT);
        game.evolve(Cmd.INTERACT);
        game.unsetVisual();
        assertEquals(2f, game.getHero().getPos().x, EPS);
        assertEquals(3f, game.getHero().getPos().y, EPS);
        assertEquals("", game.getVisualEffect());
    }
}
