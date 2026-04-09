package TwentyFortyEight;

import processing.core.PConstants;

import java.util.HashMap;
import java.util.Map;

public class Cell {

    private int x;
    private int y;
    private int value;
    private float animX, animY; // Current animated pixel position
    private float targetX, targetY; // Target pixel position
    private static final float SPEED = 4.0f;// Speed of animation
    private boolean isMerging = false;
    private float mergeScale = 1.0f;

    public void triggerMergeAnimation() {
        isMerging = true;
        mergeScale = 1.3f; // Start scaled up
    }

    public void setGridPosition(int gridX, int gridY) {
        this.x = gridX;
        this.y = gridY;
        this.animX = gridX * App.CELLSIZE;
        this.animY = gridY * App.CELLSIZE;
        this.targetX = animX;
        this.targetY = animY;
    }

    public void moveTo(int newX, int newY) {
        this.targetX = newX * App.CELLSIZE;
        this.targetY = newY * App.CELLSIZE;
        this.x = newX;
        this.y = newY;
    }

    public void update() {
        animX += (targetX - animX) / SPEED;
        animY += (targetY - animY) / SPEED;

        if (Math.abs(animX - targetX) < 0.5f) animX = targetX;
        if (Math.abs(animY - targetY) < 0.5f) animY = targetY;

        if (isMerging) {
            mergeScale -= 0.05f;
            if (mergeScale <= 1.0f) {
                mergeScale = 1.0f;
                isMerging = false;
            }
        }
    }


    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void place() {
        if (this.value == 0) {
            this.value = (App.random.nextInt(2)+1)*2;
        }
    }

    public boolean isEmpty() { 
        return value == 0; 
    }

    public int getValue() { 
        return value; 
    }
    
    public void setValue(int v) { 
        value = v; 
    }

    private static final Map<Integer, Integer[]> COLORS = new HashMap<>();
    static {
        COLORS.put(2,    new Integer[]{238,228,218});
        COLORS.put(4,    new Integer[]{235,216,182});
        COLORS.put(8,    new Integer[]{242,177,121});
        COLORS.put(16,   new Integer[]{246,149, 99});
        COLORS.put(32,   new Integer[]{246,124, 96});
        COLORS.put(64,   new Integer[]{246, 94, 59});
        COLORS.put(128,  new Integer[]{237,207,115});
        COLORS.put(256,  new Integer[]{237,204, 98});
        COLORS.put(512,  new Integer[]{237,200, 80});
        COLORS.put(1024, new Integer[]{237,197, 63});
        COLORS.put(2048, new Integer[]{237,194, 45});

    }
    /**
     * This draws the cell
     */
    public void draw(App app) {
        app.stroke(156, 139, 124);
        update();
    
        // Determine fill color
        if (app.isMouseInside() && app.mouseX > animX && app.mouseX < animX + App.CELLSIZE
                && app.mouseY > animY && app.mouseY < animY + App.CELLSIZE) {
            app.fill(232, 207, 184);
        } else {
            Integer[] col = COLORS.get(value);
            if (col != null) {
                app.fill(col[0], col[1], col[2]);
            } else {
                app.fill(189, 172, 151);
            }
        }
    
        // Apply merge scale with centered origin
        app.pushMatrix();
        app.translate(animX + App.CELLSIZE / 2, animY + App.CELLSIZE / 2); // move origin to center
        app.scale(mergeScale); // apply scaling
        app.translate(-App.CELLSIZE / 2, -App.CELLSIZE / 2); // move origin back
    
        // Draw the scaled cell
        app.rect(0, 0, App.CELLSIZE, App.CELLSIZE);
    
        // Draw the value if not zero
        if (value > 0) {
            if (value < 8) {
                app.fill(117, 100, 82);
            } else {
                app.fill(255, 255, 255);
            }
            app.textAlign(PConstants.CENTER, PConstants.CENTER);
            app.text(String.valueOf(this.value), App.CELLSIZE / 2, App.CELLSIZE / 2 - 5);
        }
    
        app.popMatrix(); // restore coordinate system
    }
    

}