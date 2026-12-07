package fr.ul.acl.model;

import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class Block {

    public enum Type {
        WALL, TRAP, PORTAL, EMPTY, EXIT, TRIGGER
    }

    private final Type type;
    private final BlockEffects effect;
    public String name;
    private List<Rectangle2D.Double> collisionShape;

    private Block(Type type, Point destination, int damage, Trigger trigger) {
        this.type = type;
        this.effect = new BlockEffects(damage, destination, false, trigger);
    }

    public static final Block EMPTY =
        new Block(Type.EMPTY, null, 0, null);

    public static final Block GROUND =
        new Block(Type.EMPTY, null, 0, null);

    public static Block wall(Trigger t) {
        return new Block(Type.WALL, null, 0, t);
    }

    public static Block exit() {
        return new Block(Type.EXIT, null, 0, null);
    }

    public static Block trap(int damage, Trigger t) {
        return new Block(Type.TRAP, null, damage, t);
    }

    public static Block portal(Point destination) {
        return new Block(Type.PORTAL, destination, 0, null);
    }

    public static Block trigger(Trigger trigger) {
        return new Block(Type.TRIGGER, null, 0, trigger);
    }

    public static Block wallSpec(List<Rectangle2D.Double> collisionShape) {
        Block block = new Block(Type.WALL, null, 0, null);
        block.collisionShape = collisionShape;
        return block;
    }

    public static Block explosive(int damage, String name, Trigger t) {
        Block block = new Block(Type.TRAP, null, damage, t);
        block.name = name;
        block.collisionShape = List.of(
            new Rectangle2D.Double(-1, -1, 3, 3)
        );
        return block;
    }

    public Type getType() {
        return type;
    }

    public Point getDestination() {
        return effect.destination();
    }

    public int getDamage() {
        return effect.damage();
    }

    public Trigger getTrigger(){
        return effect.trigger();
    }

    public List<Rectangle2D.Double> getCollisionShape() {
        return collisionShape;
    }

    public String getName(){
        return switch (name) {
            case "landmine" -> "1";
            case "bomb" -> "2";
            default -> "";
        };
    }
}