package fr.ul.acl.model;

import java.util.*;
import java.awt.Point;
import java.awt.geom.Rectangle2D;

public class Plateau {
    private final int largeur;
    private final int hauteur;
    private final Block[][] grid;
    private boolean interacable;
    private List<Trigger> tresors = new ArrayList<> ();
    private final List<Point> lightSources = new ArrayList<>();
    private Point boom;

    public Plateau(int largeur, int hauteur) {
        if (largeur <= 0 || hauteur <= 0) {
            throw new IllegalArgumentException(
                "Les dimensions doivent être positives."
            );
        }

        this.largeur = largeur;
        this.hauteur = hauteur;
        this.grid = new Block[largeur][hauteur];

        // Initialise every cell as EMPTY
        for (int x = 0; x < largeur; x++) {
            for (int y = 0; y < hauteur; y++) {
                grid[x][y] = Block.EMPTY;
            }
        }
        
    } 

    public void addLightSource(int x, int y) {
        lightSources.add(new Point(x, y));
    }

    public List<Point> getLightSources() {
        return lightSources;
    }

    public boolean isInsideMap(Position p) {
        return p.x >= 0 && p.x + 1 <= largeur
        && p.y >= 0 && p.y + 1 <= hauteur;
    }

    public Block.Type getBlockType(int x, int y){
        return grid[x][y].getType();
    }

    public Trigger getBlockTrigger(int x, int y){
        return grid[x][y].getTrigger();
    }

    public int isFree(Position p) {
    boolean empty = false;

    for (int x = p.xPrev(); x <= p.xNext(); x++) {
        for (int y = p.yPrev(); y <= p.yNext(); y++) {

            Block block = grid[x][y];

            if (block == Block.EMPTY) {
                empty = true;
                continue;
            }

            if (block.getType() != Block.Type.WALL) {
                continue;
            }

            Trigger t = block.getTrigger();

            // Trigger-controlled wall (door)
            if (t != null) {
                if (!t.isActivated()) {
                    return 1;
                }
                continue;
            }

            List<Rectangle2D.Double> shapes = block.getCollisionShape();

            // Regular wall without a custom collision shape
            if (shapes == null || shapes.isEmpty()) {
                return 1;
            }

            for (Rectangle2D.Double shape : shapes) {

                double left = x + shape.x;
                double right = left + shape.width;
                double top = y + shape.y;
                double bottom = top + shape.height;
                

                if (p.x < right &&
                    p.x + 1 > left &&
                    p.y < bottom &&
                    p.y + 1 > top) {
                    return 1;
                }
            }
        }
    }

    return empty ? 2 : 0;
}

    public BlockEffects interact(Position p) {
        int damage = 0;
        Point destination = null;
        boolean exit = false;
        Trigger trigger = null;
        interacable = true;

        for (int x = p.xPrev(); x <= p.xNext(); x++) {
            for (int y = p.yPrev(); y <= p.yNext(); y++) {

                Block block = grid[x][y];

                switch (block.getType()) {

                    case TRAP:
                        Trigger t = block.getTrigger();
                        
                        if(t != null){
                            if(!t.isActivated()){
                                if(block.getCollisionShape() == null)
                                    damage += block.getDamage();
                                else
                                    boom = new Point(x,y);
                                    
                                t.activate();
                            }
                        }
                        else
                            damage += block.getDamage();
                            
                        interacable = false;
                        break;

                    case PORTAL:
                        if (block.getDestination() != null) {
                            destination = block.getDestination();
                        }
                        break;

                    case TRIGGER:
                        trigger = block.getTrigger();
                        interacable = !trigger.isActivated();
                        break;

                    case EXIT:
                        exit = true;
                        break;

                    default:
                        interacable = false;
                        break;
                }
            }
        }

        return new BlockEffects(damage, destination, exit, trigger);
    }

    public void setBlock(int x, int y, Block block) {
        grid[x][y] = block;
    }

    public void addTreasure(int x, int y, Block block) {
        grid[x][y] = block;
        tresors.add(block.getTrigger());
    }

    public int getLargeur() {
        return largeur;
    }

    public int getHauteur() {
        return hauteur;
    }

    public boolean isInteracable(){
        return interacable;
    }
    
    public int getNombreTotalTresors() {
        return tresors.size();
    }

    public int getTresorsCollectes() {
        return (int) tresors.stream()
            .filter(Trigger::isActivated)
            .count();
	}

    public Point getBoom(){
        return boom != null && getBlockTrigger(boom.x, boom.y).isPlayingFinished() ? boom : null;
    }

    public String getBoomName(){
        return boom != null ? grid[boom.x][boom.y].getName() : "";
    }

    public void resetBoom(){
        boom = null;
    }

    public int checkExplosionDamage(Position p){
        Block b = grid[boom.x][boom.y];

        Rectangle2D.Double shape = b.getCollisionShape().get(0);

        double left = boom.x + shape.x;
        double right = left + shape.width;
        double top = boom.y + shape.y;
        double bottom = top + shape.height;
        

        if (p.x < right &&
            p.x + 1 > left &&
            p.y < bottom &&
            p.y + 1 > top)
            return b.getDamage();
        else
            return 0;
    }
}
