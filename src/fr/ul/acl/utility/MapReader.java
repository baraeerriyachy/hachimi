package fr.ul.acl.utility;

import fr.ul.acl.model.*;
import fr.ul.acl.view.VisualEffect;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.awt.Point;
import java.awt.geom.Rectangle2D;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class MapReader {
    private static final String MAP_PATH = "/HachimiMap/world/";
    private record TileInfo(String model, String tileClass, List<Rectangle2D.Double> collisionShape) {}

    private final List<Monstre> monstres = new ArrayList<>();
    private List<TimedGroup> timedGroups = new ArrayList<>();

    private final Properties symbols = new Properties();
    private record IdentifiedElement(String model, Point position) {}

    private final Map<String, List<IdentifiedElement>> elementsById =
        new HashMap<>();

    private Plateau plateau;
    private Point depart;
    private String difficulte;
    private boolean darkness;

    public MapReader(String nomFichier) throws IOException {

        try (InputStream in = getClass().getResourceAsStream(
                MAP_PATH + nomFichier + ".tmx")) {

            if (in == null) {
                throw new IOException("Carte introuvable : " + nomFichier);
            }

            difficulte = nomFichier.split("/")[0];

            Document document = parseXml(in);
            Element root = document.getDocumentElement();

            int largeur = Integer.parseInt(root.getAttribute("width"));
            int hauteur = Integer.parseInt(root.getAttribute("height"));
            darkness = "darkness".equals(root.getAttribute("class"));

            plateau = new Plateau(largeur, hauteur);

            Map<Integer, TileInfo> tiles = readTilesets(root, nomFichier);
    
            NodeList children = root.getChildNodes();

            for (int i = 0; i < children.getLength(); i++) {

                if (!(children.item(i) instanceof Element layer)) {
                    continue;
                }

                String name = layer.getAttribute("name");

                switch (layer.getTagName()) {

                    case "layer" -> {
                        Element data = (Element) layer
                            .getElementsByTagName("data")
                            .item(0);
                        
                        List<Integer> gids = readGids(data);

                        switch (name) {
                            case "Obstacle" ->
                                readObstacleLayer(gids, largeur, tiles);
                            
                            case "Ground" ->
                                readGroundLayer(gids, largeur, tiles);

                            case "Animate","Entity" ->
                                readAnimateLayer(gids, largeur, tiles);
                        }
                    }

                    case "objectgroup" -> {
                        readAnimateIdLayer(layer);
                    }
                }
            }

            if (depart == null) {
                throw new IOException("Position de départ introuvable.");
            }

            resolveIdentifiedElements();

            for (Monstre m : monstres) {
                MonsterInitialiser.initialize(m, plateau);
            }
        }
    }

    private void readGroundLayer(List<Integer> gids, int largeur,
        Map<Integer, TileInfo> tiles) throws IOException {
        for (int i = 0; i < gids.size(); i++) {

            int gid = resolveGid(gids.get(i));
            if (gid == -1) continue;

            int x = i % largeur;
            int y = i / largeur;

            TileInfo info = tiles.get(gid);

            if (info != null && "edge".equals(info.tileClass())) {
                continue;
            }

            processModele("ground", "", x, y);
        }
    }

    private void readObstacleLayer(
    List<Integer> gids,
    int largeur,
    Map<Integer, TileInfo> tiles
    ) throws IOException {

        for (int i = 0; i < gids.size(); i++) {

            int gid = resolveGid(gids.get(i));
            if (gid == -1) continue;

            int x = i % largeur;
            int y = i / largeur;

            TileInfo info = tiles.get(gid);

            List<Rectangle2D.Double> collisionShape =
                info != null ? info.collisionShape() : null;

            plateau.setBlock(x, y, Block.wallSpec(collisionShape));
        }
    }

    private void readAnimateIdLayer(Element objectGroup)
        throws IOException {

        NodeList objects = objectGroup.getElementsByTagName("object");

        for (int i = 0; i < objects.getLength(); i++) {

            Element object = (Element) objects.item(i);

            String id = object.getAttribute("name");
            String model = object.getAttribute("type").toLowerCase();

            int x = (int) (Double.parseDouble(object.getAttribute("x")) / 30);
            int y = (int) (Double.parseDouble(object.getAttribute("y")) / 30);

            registerElement(model, id, x, y);
        }
    }

    private void readAnimateLayer(List<Integer> gids, int largeur,
                           Map<Integer, TileInfo> tiles)
        throws IOException {
        for (int i = 0; i < gids.size(); i++) {
            int gid = resolveGid(gids.get(i));
            if (gid == -1) continue;

            int x = i % largeur;
            int y = i / largeur;

            TileInfo info = tiles.get(gid);
            if (info != null) {
                processModele(info.model(), "", x, y);
            }
        }
    }

    private Map<Integer, TileInfo> readTilesets(Element mapRoot, String nomFichier)
            throws IOException {

        Map<Integer, TileInfo> tiles = new HashMap<>();

        NodeList tilesetNodes = mapRoot.getElementsByTagName("tileset");

        for (int i = 0; i < tilesetNodes.getLength(); i++) {
            Element tilesetRef = (Element) tilesetNodes.item(i);

            int firstGid = Integer.parseInt(tilesetRef.getAttribute("firstgid"));

            Element tileset;

            if (tilesetRef.hasAttribute("source")) {
                String source = tilesetRef.getAttribute("source");

                String path = Path.of(MAP_PATH, nomFichier)
                        .getParent()
                        .resolve(source)
                        .normalize()
                        .toString()
                        .replace("\\", "/");

                try (InputStream in = getClass().getResourceAsStream(path)) {
                    if (in == null) {
                        throw new IOException("Tileset introuvable : " + path);
                    }

                    Document doc = parseXml(in);
                    tileset = doc.getDocumentElement();
                }
            } else {
                tileset = tilesetRef;
            }

            NodeList tileNodes = tileset.getElementsByTagName("tile");

            for (int j = 0; j < tileNodes.getLength(); j++) {
                Element tile = (Element) tileNodes.item(j);

                int localId = Integer.parseInt(tile.getAttribute("id"));
                String model = getTileModel(tile);
                String tileClass = tile.getAttribute("type");

                
                List<Rectangle2D.Double> collisionShape = new ArrayList<>();

                NodeList properties = tile.getElementsByTagName("property");

                for (int k = 0; k < properties.getLength(); k++) {
                    Element property = (Element) properties.item(k);

                    if ("collisionShape".equals(property.getAttribute("name"))) {
                        NodeList items = property.getElementsByTagName("item");

                        if (items.getLength() % 4 != 0) {
                            throw new IOException("CollisionShape invalide pour le tile " + localId);
                        }

                        for (int l = 0; l < items.getLength(); l += 4) {
                            double x = Double.parseDouble(
                                ((Element) items.item(l)).getAttribute("value"));
                            double y = Double.parseDouble(
                                ((Element) items.item(l + 1)).getAttribute("value"));
                            double width = Double.parseDouble(
                                ((Element) items.item(l + 2)).getAttribute("value"));
                            double height = Double.parseDouble(
                                ((Element) items.item(l + 3)).getAttribute("value"));

                            collisionShape.add(
                                new Rectangle2D.Double(x, y, width, height)
                            );
                        }

                        break;
                    }
                }

                tiles.put(firstGid + localId,
                    new TileInfo(
                        model,
                        tileClass,
                        collisionShape.isEmpty() ? null : collisionShape
                    )
                );
                
            }
        }

        return tiles;
    }

    private String getTileModel(Element tile) {

        NodeList images = tile.getElementsByTagName("image");

        if (images.getLength() == 0) {
            return null;
        }

        Element image = (Element) images.item(0);

        String source = image.getAttribute("source");

        String filename = Path.of(source).getFileName().toString();

        int extension = filename.lastIndexOf('.');

        return extension >= 0
                ? filename.substring(0, extension)
                : filename;
    }

    private Document parseXml(InputStream in) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl", true);

            return factory.newDocumentBuilder().parse(in);

        } catch (Exception e) {
            throw new IOException("Erreur de lecture XML.", e);
        }
    }

    private List<Integer> readGids(Element data) throws IOException {

        List<Integer> gids = new ArrayList<>();

        if ("csv".equals(data.getAttribute("encoding"))) {

            String[] values = data.getTextContent().trim().split(",");

            for (String value : values) {
                gids.add((int) Long.parseLong(value.trim()));
            }

        } else {

            NodeList tileNodes = data.getElementsByTagName("tile");

            for (int i = 0; i < tileNodes.getLength(); i++) {

                Element tile = (Element) tileNodes.item(i);

                gids.add((int) Long.parseLong(tile.getAttribute("gid")));
            }
        }

        return gids;
    }

    private int resolveGid(int gid) {

        // Remove Tiled flip flags
        gid &= 0x1FFFFFFF;

        return gid == 0 ? -1 : gid;
    }

    private void resolveIdentifiedElements() throws IOException {
        int index = 1;
        
        for (List<IdentifiedElement> group : elementsById.values()) {
            List<Trigger> triggers = new ArrayList<>();
            List<Mechanism> mechanisms = new ArrayList<>();
            List<Trigger> timedTriggers = new ArrayList<>();

            Point entrance = null;
            Point destination = null;

            for (IdentifiedElement element : group) {
                Point position = element.position();
                int x = position.x;
                int y = position.y;

                String model = element.model();

                switch (model) {

                    case "portal" ->
                        entrance = position;

                    case "destination" ->
                        destination = position;

                    case "lever" -> {
                        Trigger lever = new Trigger(VisualEffect.getTexture(model));
                        triggers.add(lever);
                        plateau.setBlock(x, y, Block.trigger(lever));
                    }

                    case "door" -> {
                        Mechanism mechanism = new Mechanism(mechanisms.isEmpty() ? VisualEffect.getTexture(model) : null);
                        mechanisms.add(mechanism);
                        plateau.setBlock(x, y, Block.wall(mechanism));
                    }

                    case "timed_trap"-> {
                        Trigger t = new Trigger(VisualEffect.getTexture(model));
                        timedTriggers.add(t);
                        plateau.setBlock(x, y, Block.trap(
                            Config.DAMAGE.get("trap").get(difficulte),
                            t));
                    }
                }
            }

            // Establish mechanism requirements
            for (Mechanism mechanism : mechanisms) {
                mechanism.setRequirements(triggers);
            }

            // Connect portal to destination
            if (entrance != null && destination != null) {
                plateau.setBlock(
                    entrance.x,
                    entrance.y,
                    Block.portal(destination)
                );
            }

            // Create timed group
            if (!timedTriggers.isEmpty()) {
                timedGroups.add(new TimedGroup(
                    timedTriggers,
                    index % 2 == 0, 
                    2_000_000_000L,
                    (index-1) / 2 * 500_000_000L 
                ));
                
                index ++;
            }
        }
    }

    private void processModele(
        String model,
        String identifiant,
        int x,
        int y
    ) throws IOException {

        switch (model) {

            case "wall":
                plateau.setBlock(x, y, Block.wall(null));
                break;
            
            case "ground":
                plateau.setBlock(x, y, Block.GROUND);
                break;
            
            case "torch":
                plateau.addLightSource(x, y);
                break;

            case "zombie":
                monstres.add(Monstre.zombie(
                    x, y, 
                    Config.DAMAGE.get("zombie").get(difficulte), 
                    Config.SPEED.get("zombie").get(difficulte)
                    ));
                break;

            case "ghost":
                monstres.add(Monstre.ghost(
                    x, y, 
                    Config.DAMAGE.get("ghost").get(difficulte), 
                    Config.SPEED.get("ghost").get(difficulte)
                    ));
                break;

            case "trap":
                plateau.setBlock(x, y, Block.trap(
                    Config.DAMAGE.get("trap").get(difficulte),
                    null
                ));
                break;
            case "bear_trap":
                plateau.setBlock(x, y, Block.trap(
                    Config.DAMAGE.get("trap").get(difficulte),
                    new Trigger(VisualEffect.getTexture(model))
                ));
                break;

            case "tresor":
                plateau.addTreasure(x, y, Block.trigger(new Trigger(VisualEffect.getTexture("tresor"))));
                break;

            case "landmine", "bomb":
                plateau.setBlock(x, y, Block.explosive(50, model, new Trigger(VisualEffect.getTexture(model))));
                break;
            
            case "exit":
                plateau.setBlock(x, y, Block.exit());
                break;

            case "hero":
                if (depart != null) {
                    throw new IOException(
                        "Plusieurs positions de départ trouvées."
                    );
                }
                depart = new Point(x, y);
                break;

            case "lever":
            case "portal": 
            case "destination":
            case "door":
            case "timed_trap":
                registerElement(model, identifiant, x, y);
                break;

            default:
                throw new IOException(
                    "Modèle inconnu pour : " + model
                );
        }
    }

    private void registerElement(String model, String id, int x, int y) throws IOException {
        if (id.isEmpty()) {
            throw new IOException(
                "Identifiant manquant !"
            );
        }

        elementsById.computeIfAbsent(id, k -> new ArrayList<>())
            .add(new IdentifiedElement(model, new Point(x, y)));
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public Point getDepart() {
        return depart;
    }

    public List<Monstre> getMonstres() {
        return monstres;
    }

    public List<TimedGroup> gettimedGroups(){
        return timedGroups;
    }

    public boolean getDarkness() {
        return darkness;
    }
}