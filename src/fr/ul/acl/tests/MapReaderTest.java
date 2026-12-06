package fr.ul.acl.tests;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import fr.ul.acl.model.Block;
import fr.ul.acl.model.Plateau;
import fr.ul.acl.utility.MapReader;

/** Lecture des fichiers de carte selon le format actuel: HR, EX, WL, __. */
class MapReaderTest {
    private final TestMapSupport maps = new TestMapSupport();

    @AfterEach void clean() throws IOException { maps.clean(); }



   
    @Test
void lectureDUneCarteReelle() throws Exception {

    MapReader reader = new MapReader("island/level1");

    Plateau plateau = reader.getPlateau();
    Point depart = reader.getDepart();

    // Right : le fichier TMX est correctement charge
    assertNotNull(plateau);
    assertNotNull(depart);

    // Boundary : dimensions valides
    assertTrue(plateau.getLargeur() > 0);
    assertTrue(plateau.getHauteur() > 0);

    // La position de depart appartient au plateau
    assertTrue(
        plateau.isInsideMap(
            new fr.ul.acl.model.Position(depart.x, depart.y)
        ),
        "La position de depart doit appartenir a la carte"
    );
}

  @Test
void formatCarteSimpleEtCoordonnees() throws Exception {

    String[][] reference = {
        {"HR", "__", "WL"},
        {"__", "EX", "__"}
    };

    String fichier = creerCarteTmx(reference);

    MapReader reader = new MapReader(fichier);
    Plateau plateau = reader.getPlateau();

    assertEquals(3, plateau.getLargeur());
    assertEquals(2, plateau.getHauteur());

    assertEquals(new Point(0, 0), reader.getDepart());

    assertEquals(Block.Type.EMPTY, plateau.getBlockType(1, 0));
    assertEquals(Block.Type.WALL, plateau.getBlockType(2, 0));
    assertEquals(Block.Type.EXIT, plateau.getBlockType(1, 1));
}

   @Test
void donneesDuPlateauNonTransposees() throws Exception {

    String[][] reference = {
        {"__", "__", "WL"},
        {"HR", "EX", "__"}
    };

    String fichier = creerCarteTmx(reference);

    MapReader reader = new MapReader(fichier);
    Plateau plateau = reader.getPlateau();

    assertEquals(3, plateau.getLargeur());
    assertEquals(2, plateau.getHauteur());

    assertEquals(new Point(0, 1), reader.getDepart());

    assertEquals(
        Block.Type.WALL,
        plateau.getBlockType(2, 0)
    );

    assertEquals(
        Block.Type.EMPTY,
        plateau.getBlockType(0, 0)
    );

    assertEquals(
        Block.Type.EXIT,
        plateau.getBlockType(1, 1)
    );
}

   @Test
void lignesVidesDansLeCsvTmxSontIgnorees() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10"
             tiledversion="1.12.2"
             orientation="orthogonal"
             width="2"
             height="2"
             tilewidth="30"
             tileheight="30"
             infinite="0">

            <tileset firstgid="1"
                     source="../../tsx/grass.tsx"/>

            <tileset firstgid="538"
                     source="../../tsx/entity.tsx"/>

            <layer name="Ground" width="2" height="2">
                <data encoding="csv">

                    37, 37,

                    37, 37

                </data>
            </layer>

            <layer name="Entity" width="2" height="2">
                <data encoding="csv">

                    538, 0,

                    0, 0

                </data>
            </layer>

        </map>
        """;

    String fichier = maps.createTmx("island", xml);

    MapReader reader = new MapReader(fichier);
    Plateau plateau = reader.getPlateau();

    assertEquals(2, plateau.getLargeur());
    assertEquals(2, plateau.getHauteur());
    assertEquals(new Point(0, 0), reader.getDepart());
}

   @Test
void fichierInexistantDeclencheIOException() {

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader("island/carte_introuvable_acl")
    );

    assertTrue(
        exception.getMessage().contains("Carte introuvable")
    );
}

  
@Test
void carteVideDeclencheIOException() throws Exception {

    String fichier = maps.createTmx("island", "");

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertTrue(
        exception.getMessage().contains("Erreur de lecture XML")
    );
}


@Test
void dimensionsInvalidesTmxSontRefusees() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10"
             orientation="orthogonal"
             width="0"
             height="2"
             tilewidth="30"
             tileheight="30">
        </map>
        """;

    String fichier = maps.createTmx("island", xml);

    assertThrows(
        IllegalArgumentException.class,
        () -> new MapReader(fichier)
    );
}


@Test
void xmlMalFormeEstRefuse() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map width="2" height="2">
            <layer>
        </map>
        """;

    String fichier = maps.createTmx("island", xml);

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertTrue(
        exception.getMessage().contains("Erreur de lecture XML")
    );
}


@Test
void declarationDoctypeEstRefusee() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <!DOCTYPE map [
            <!ELEMENT map ANY>
        ]>
        <map width="2" height="2"/>
        """;

    String fichier = maps.createTmx("island", xml);

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertTrue(
        exception.getMessage().contains("Erreur de lecture XML")
    );
}


  @Test
void plusieursDepartsSontRefuses() throws Exception {

    String[][] reference = {
        {"HR", "HR"},
        {"__", "EX"}
    };

    String fichier = creerCarteTmx(reference);

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertTrue(
        exception.getMessage().contains("Plusieurs positions"),
        "Le lecteur doit refuser plusieurs positions de depart"
    );
}

   @Test
void departManquantEstRefuse() throws Exception {

    String[][] reference = {
        {"__", "__"},
        {"__", "EX"}
    };

    String fichier = creerCarteTmx(reference);

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertTrue(
        exception.getMessage().contains("Position de"),
        "Le lecteur doit signaler l'absence de position de depart"
    );
}
    
@Test
void identifiantRequisPourLevier() throws Exception {

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10"
             tiledversion="1.12.2"
             orientation="orthogonal"
             width="2"
             height="2"
             tilewidth="30"
             tileheight="30"
             infinite="0">

            <tileset firstgid="1"
                     source="../../tsx/grass.tsx"/>

            <tileset firstgid="538"
                     source="../../tsx/entity.tsx"/>

            <layer name="Ground" width="2" height="2">
                <data encoding="csv">
                    37,37,
                    37,37
                </data>
            </layer>

            <layer name="Entity" width="2" height="2">
                <data encoding="csv">
                    538,0,
                    0,0
                </data>
            </layer>

            <objectgroup name="Animate_id">
                <object id="1"
                        name=""
                        type="lever"
                        x="30"
                        y="0"/>
            </objectgroup>

        </map>
        """;

    String fichier = maps.createTmx("island", xml);

    IOException exception = assertThrows(
        IOException.class,
        () -> new MapReader(fichier)
    );

    assertEquals(
        "Identifiant manquant !",
        exception.getMessage()
    );
}



@Test
void rightChargementDesCartesTmxExistantes() throws Exception {

    String[] cartes = {
        "island/level1",
        "island/level2",
        "island/level3",
        "dungeon/level2",
        "dungeon/level3"
    };

    for (String fichier : cartes) {

        MapReader reader = new MapReader(fichier);
        Plateau plateau = reader.getPlateau();

        assertNotNull(plateau,
                "Plateau absent : " + fichier);

        assertNotNull(reader.getDepart(),
                "Depart absent : " + fichier);

        assertTrue(plateau.getLargeur() > 0,
                "Largeur invalide : " + fichier);

        assertTrue(plateau.getHauteur() > 0,
                "Hauteur invalide : " + fichier);
    }
}


@Test
void boundaryDepartAuCoinInferieurDroit() throws Exception {

    String[][] reference = {
        {"__", "__", "EX"},
        {"__", "WL", "HR"}
    };

    String fichier = creerCarteTmx(reference);

    MapReader reader = new MapReader(fichier);
    Plateau plateau = reader.getPlateau();

    assertEquals(3, plateau.getLargeur());
    assertEquals(2, plateau.getHauteur());

    assertEquals(
        new Point(2, 1),
        reader.getDepart()
    );

    assertEquals(
        Block.Type.EXIT,
        plateau.getBlockType(2, 0)
    );

    assertEquals(
        Block.Type.WALL,
        plateau.getBlockType(1, 1)
    );
}


@Test
void crosscheckPlateauAvecCarteDeReference() throws Exception {

    String[][] reference = {
        {"HR", "__", "WL", "__"},
        {"__", "EX", "__", "WL"},
        {"WL", "__", "__", "__"}
    };

    String fichier = creerCarteTmx(reference);

    MapReader reader = new MapReader(fichier);
    Plateau plateau = reader.getPlateau();

    assertEquals(reference[0].length, plateau.getLargeur());
    assertEquals(reference.length, plateau.getHauteur());

    assertEquals(new Point(0, 0), reader.getDepart());

    for (int y = 0; y < reference.length; y++) {
        for (int x = 0; x < reference[y].length; x++) {

            String symbole = reference[y][x];

            if ("HR".equals(symbole)) {
                assertEquals(
                    new Point(x, y),
                    reader.getDepart()
                );
            }

            Block.Type attendu = switch (symbole) {
                case "WL" -> Block.Type.WALL;
                case "EX" -> Block.Type.EXIT;
                case "HR", "__" -> Block.Type.EMPTY;
                default -> throw new AssertionError(
                    "Symbole inattendu : " + symbole
                );
            };

            assertEquals(
                attendu,
                plateau.getBlockType(x, y),
                "Erreur a la position (" + x + ", " + y + ")"
            );
        }
    }
}

private String creerCarteTmx(String[][] reference) throws Exception {

    int hauteur = reference.length;
    int largeur = reference[0].length;

    java.util.StringJoiner ground =
        new java.util.StringJoiner(",");

    java.util.StringJoiner obstacle =
        new java.util.StringJoiner(",");

    java.util.StringJoiner animate =
        new java.util.StringJoiner(",");

    java.util.StringJoiner entity =
        new java.util.StringJoiner(",");

    for (int y = 0; y < hauteur; y++) {

        if (reference[y].length != largeur) {
            throw new IllegalArgumentException(
                "Matrice de reference non rectangulaire"
            );
        }

        for (int x = 0; x < largeur; x++) { 

            String symbole = reference[y][x];

            // Sol franchissable
            ground.add("37");

            switch (symbole) {

                case "HR" -> {
                    obstacle.add("0");
                    animate.add("0");
                    entity.add("538");
                }

                case "WL" -> {
                    obstacle.add("1");
                    animate.add("0");
                    entity.add("0");
                }

                case "EX" -> {
                    obstacle.add("0");
                    animate.add("537");
                    entity.add("0");
                }

                case "__" -> {
                    obstacle.add("0");
                    animate.add("0");
                    entity.add("0");
                }

                default -> throw new IllegalArgumentException(
                    "Symbole inconnu dans la reference : " + symbole
                );
            }
        }
    }

    String xml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10"
             tiledversion="1.12.2"
             orientation="orthogonal"
             renderorder="right-down"
             width="%d"
             height="%d"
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
                   width="%d" height="%d">
                <data encoding="csv">%s</data>
            </layer>

            <layer id="2" name="Obstacle"
                   width="%d" height="%d">
                <data encoding="csv">%s</data>
            </layer>

            <layer id="3" name="Animate"
                   width="%d" height="%d">
                <data encoding="csv">%s</data>
            </layer>

            <layer id="4" name="Entity"
                   width="%d" height="%d">
                <data encoding="csv">%s</data>
            </layer>

        </map>
        """.formatted(
    largeur, hauteur,
    largeur, hauteur, ground,
    largeur, hauteur, obstacle,
    largeur, hauteur, animate,
    largeur, hauteur, entity
);

    return maps.createTmx("island", xml);
}


}
