package com.arkanoid3d;

import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;

/**
 * Represents a destructible brick in the Arkanoid 3D game.
 * Bricks can have multiple hit points and change appearance when damaged.
 */
public class Brick {
    private Box box;
    private int hitPoints;
    private int originalHitPoints;
    private Color originalColor;
    private PhongMaterial material;
    private boolean destroyed;

    public Brick(double x, double y, double z, double width, double height, double depth,
                 Color color, int hitPoints) {
        this.box = new Box(width, height, depth);
        this.box.setTranslateX(x);
        this.box.setTranslateY(y);
        this.box.setTranslateZ(z);

        this.hitPoints = hitPoints;
        this.originalHitPoints = hitPoints;
        this.originalColor = color;
        this.destroyed = false;

        // Create material with the specified color
        this.material = new PhongMaterial();
        updateMaterial();
        this.box.setMaterial(material);
    }

    /**
     * Called when the ball hits this brick.
     * Reduces hit points and updates appearance.
     */
    public void hit() {
        hitPoints--;
        if (hitPoints <= 0) {
            destroyed = true;
        } else {
            updateMaterial();
        }
    }

    /**
     * Updates the material appearance based on remaining hit points.
     * Bricks become more transparent and darker as they take damage.
     */
    private void updateMaterial() {
        double damageRatio = (double) hitPoints / originalHitPoints;

        // Darken the color based on damage
        Color damagedColor = originalColor.deriveColor(
            0, // hue shift
            1.0, // saturation
            0.5 + 0.5 * damageRatio, // brightness
            0.7 + 0.3 * damageRatio // opacity
        );

        material.setDiffuseColor(damagedColor);
        material.setSpecularColor(Color.WHITE.deriveColor(0, 1, damageRatio, 1));
        material.setSpecularPower(20 + 30 * damageRatio);
    }

    public Box getBox() {
        return box;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getOriginalHitPoints() {
        return originalHitPoints;
    }

    public double getX() {
        return box.getTranslateX();
    }

    public double getY() {
        return box.getTranslateY();
    }

    public double getZ() {
        return box.getTranslateZ();
    }
}
