package TwentyFortyEight;

import org.checkerframework.checker.units.qual.A;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PFont;
import processing.core.PImage;
import processing.data.JSONArray;
import processing.data.JSONObject;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import java.io.*;
import java.util.*;
import java.util.List;

public class App extends PApplet {
    public static int GRID_SIZE = 4;
    public static final int CELLSIZE = 100; // Cell size in pixels
    public static final int CELL_BUFFER = 8; // Space between cells
    public static final int FPS = 120;
    private boolean mouseIn = true;

    private Cell[][] board;

    public static Random random = new Random();

    private boolean gameOver = false;
    private long startTime; // time when game starts
    private long finalTime; // time when game ends

    private PFont font;

    public App() {
        this.board = new Cell[GRID_SIZE][GRID_SIZE];
    }

    /**
     * Initialise the setting of the window size.
     */
    @Override
    public void settings() {
        size(GRID_SIZE * CELLSIZE, GRID_SIZE * CELLSIZE);
    }

    /**
     * Initialise map
     */
    @Override
    public void setup() {
        frameRate(FPS);
        mouseIn = true;
        // create instance of Cell when pointing to each grid
        for (int i = 0; i < board.length; i++) {
            for (int i2 = 0; i2 < board[i].length; i2++) {
                board[i][i2] = new Cell(i2, i);
                board[i][i2].setGridPosition(i2, i);
            }
        }
        resetGame();
    }

    @Override
    public void mouseEntered() {
        mouseIn = true;
    }

    @Override
    public void mouseExited() {
        mouseIn = false;
    }

    /*
     * Returns mouse location
     */
    public boolean isMouseInside() {
        return mouseIn;
    }
    /**
     * generate 2 random tiles
     * start time
     * set gameOver back to false
     */
    private void resetGame() {
        placeRandomTile();
        placeRandomTile();
        startTime = millis();
        gameOver = false;
    }

    /**
     * place random value(2|4) on empty tile
     */
    private void placeRandomTile() {
        List<Cell> emptyCells = new ArrayList<>();
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                if (board[x][y].isEmpty()) {
                    emptyCells.add(board[x][y]);
                }
            }
        }
        if (!emptyCells.isEmpty()) {
            emptyCells.get(random.nextInt(emptyCells.size())).place();
        }
    }

    /**
     * Receive key pressed signal from the keyboard.
     */
    @Override
    public void keyPressed(KeyEvent event) {
        if (gameOver && event.getKey() == 'r') {
            setup();
            return;
        }
        if (gameOver) return;

        if (key == CODED) { // Checks if the key is a special key like arrow keys
            if (keyCode == UP) {
                moveUp();
            } else if (keyCode == DOWN) {
                moveDown();
            } else if (keyCode == LEFT) {
                moveLeft();
            } else if (keyCode == RIGHT) {
                moveRight();
            }
            placeRandomTile();// add new tile after each move
            if (!movable()) { // check whether the new status movable
                gameOver = true;
                finalTime = millis();
            }
        }
    }

    /**
     * check each tile's neighbour whether same as itself to ensure that it is still movable
     */
    private boolean movable(){
        for(int x = 0; x < GRID_SIZE; x++){
            for(int y = 0; y < GRID_SIZE; y++){
                Cell cell = board[x][y];
                if (cell.isEmpty()) return true;
                int neighbor = cell.getValue();
                if (y + 1 < GRID_SIZE && neighbor == board[x][y + 1].getValue()){
                    return true;
                }
                if (x + 1 < GRID_SIZE && neighbor == board[x + 1][y].getValue()){
                    return true;
                }
            }
        }
        return false;
    }

    private void moveLeft() {
        for (int x = 0; x < GRID_SIZE; x++) {
            List<Cell> row = new ArrayList<>();
    
            for (int y = 0; y < GRID_SIZE; y++) {
                if (!board[x][y].isEmpty()) {
                    row.add(board[x][y]);
                }
            }
    
            List<Cell> mergedRow = new ArrayList<>();
            for (int i = 0; i < row.size(); i++) {
                Cell cell = row.get(i);
                if (i < row.size() - 1 && cell.getValue() == row.get(i + 1).getValue()) {
                    cell.setValue(cell.getValue() * 2);
                    row.get(i + 1).setValue(0);
                    i++; // Skip next
                    cell.triggerMergeAnimation();
                }
                mergedRow.add(cell);
            }
    
            while (mergedRow.size() < GRID_SIZE) {
                mergedRow.add(new Cell(0, 0));
            }
    
            for (int y = 0; y < GRID_SIZE; y++) {
                Cell cell = mergedRow.get(y);
                cell.setGridPosition(y, x);
                board[x][y] = cell;
                cell.moveTo(y, x);
            }
        }
    }
    
    
    
    private void moveRight() {
        for (int x = 0; x < GRID_SIZE; x++) {
            List<Cell> row = new ArrayList<>();
    
            for (int y = GRID_SIZE - 1; y >= 0; y--) {
                if (!board[x][y].isEmpty()) {
                    row.add(board[x][y]);
                }
            }
    
            List<Cell> mergedRow = new ArrayList<>();
            for (int i = 0; i < row.size(); i++) {
                Cell cell = row.get(i);
                if (i < row.size() - 1 && cell.getValue() == row.get(i + 1).getValue()) {
                    cell.setValue(cell.getValue() * 2);
                    row.get(i + 1).setValue(0);
                    i++;
                    cell.triggerMergeAnimation();
                }
                mergedRow.add(cell);
            }
    
            while (mergedRow.size() < GRID_SIZE) {
                mergedRow.add(new Cell(0, 0));
            }
    
            for (int y = GRID_SIZE - 1, i = 0; y >= 0; y--, i++) {
                Cell cell = mergedRow.get(i);
                cell.setGridPosition(y, x);
                board[x][y] = cell;
                cell.moveTo(y, x);
            }
        }
    }
    
    
    
    private void moveUp() {
        for (int y = 0; y < GRID_SIZE; y++) {
            List<Cell> col = new ArrayList<>();
    
            for (int x = 0; x < GRID_SIZE; x++) {
                if (!board[x][y].isEmpty()) {
                    col.add(board[x][y]);
                }
            }
    
            List<Cell> mergedCol = new ArrayList<>();
            for (int i = 0; i < col.size(); i++) {
                Cell cell = col.get(i);
                if (i < col.size() - 1 && cell.getValue() == col.get(i + 1).getValue()) {
                    cell.setValue(cell.getValue() * 2);
                    col.get(i + 1).setValue(0);
                    i++;
                    cell.triggerMergeAnimation();
                }
                mergedCol.add(cell);
            }
    
            while (mergedCol.size() < GRID_SIZE) {
                mergedCol.add(new Cell(0, 0));
            }
    
            for (int x = 0; x < GRID_SIZE; x++) {
                Cell cell = mergedCol.get(x);
                cell.setGridPosition(y, x);
                board[x][y] = cell;
                cell.moveTo(y, x);
            }
        }
    }
    
    
    
    private void moveDown() {
        for (int y = 0; y < GRID_SIZE; y++) {
            List<Cell> col = new ArrayList<>();
    
            for (int x = GRID_SIZE - 1; x >= 0; x--) {
                if (!board[x][y].isEmpty()) {
                    col.add(board[x][y]);
                }
            }
    
            List<Cell> mergedCol = new ArrayList<>();
            for (int i = 0; i < col.size(); i++) {
                Cell cell = col.get(i);
                if (i < col.size() - 1 && cell.getValue() == col.get(i + 1).getValue()) {
                    cell.setValue(cell.getValue() * 2);
                    col.get(i + 1).setValue(0);
                    i++;
                    cell.triggerMergeAnimation();
                }
                mergedCol.add(cell);
            }
    
            while (mergedCol.size() < GRID_SIZE) {
                mergedCol.add(new Cell(0, 0));
            }
    
            for (int x = GRID_SIZE - 1, i = 0; x >= 0; x--, i++) {
                Cell cell = mergedCol.get(i);
                cell.setGridPosition(y, x);
                board[x][y] = cell;
                cell.moveTo(y, x);
            }
        }
    }
    

    /**
     * Receive key released signal from the keyboard.
     */
    @Override
    public void keyReleased() {

    }

    /**
     * place random 2 or 4 on selected tile
     */
    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == PConstants.LEFT) {
            Cell current = board[e.getY()/App.CELLSIZE][e.getX()/App.CELLSIZE];
            current.place();
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    /**
     * Draw all elements in the game by current frame.
     */
    @Override
    public void draw() {
        // draw game board
        this.background(250); 
        this.textSize(40);
        this.strokeWeight(15);
        
        stroke(156, 139, 124);
        fill(189, 172, 151);
        for (int i = 0; i < board.length; i++) {
            for (int i2 = 0; i2 < board[i].length; i2++) {
                board[i][i2].draw(this);
            }
        }

        //Draw timer
        fill(0);
        textSize(20);
        long elapsed = gameOver ? finalTime - startTime : millis() - startTime;
        long secs = elapsed / 1000;
        text("Time: " + secs + "s", width - 110, 25);

        // GameOver show
        if (gameOver) {
            textSize(50);
            textAlign(PConstants.CENTER, PConstants.CENTER);
            text("GAME OVER", width / 2, height / 2);
            textAlign(PConstants.LEFT, PConstants.BASELINE);
        }
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            GRID_SIZE = Integer.parseInt(args[0]);
        }
        PApplet.main("TwentyFortyEight.App");
    }
}