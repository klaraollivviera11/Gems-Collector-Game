package model;

import java.awt.Rectangle;

public class Player{
    private int x, y; // posisi pemain
    private int speed; // kecepatan gerak pemain
    private Rectangle bounds; // batasan area untuk collision detection
    private boolean facingRight; // arah hadap pemain
    private Gems carriedGems; // gems yang sedang dibawa oleh pemain
    
    public Player(int startX, int startY){
        // Inisialisasi atribut pemain
        this.x = startX;
        this.y = startY;
        this.speed = 5;
        this.facingRight = true; // arah hadap default ke kanan
        this.carriedGems = null; // tidak ada gems yang dibawa pada awalnya
        this.bounds = new Rectangle(x, y, 48, 64); // ukuran default pemain (lebar 48, tinggi 64)
    }
    
    // method untuk menggerakkan pemain
    public void moveUp(){
        if(y > 200){ // batas atas dengan dinding gems
            y -= speed; // naik ke atas
            bounds.setLocation(x, y);
            
            // update posisi gems yang dibawa
            updateCarriedGemsPosition();
        }
    }
    
    // method untuk menggerakkan pemain ke bawah
    public void moveDown(){
        if(y < 355){ // batas bawah dengan dinding gems
            y += speed; // turun ke bawah
            bounds.setLocation(x, y);
        
            // update posisi gems yang dibawa
            updateCarriedGemsPosition();
        }
    }
    
    // method untuk menggerakkan pemain ke kiri
    public void moveLeft(){
        if(x > 0){
            x -= speed; // bergerak ke kiri
            facingRight = false;
            bounds.setLocation(x, y);
            updateCarriedGemsPosition();
        }
    }

    // method untuk menggerakkan pemain ke kanan    
    public void moveRight(){
        if(x < 750){
            x += speed; // bergerak ke kanan
            facingRight = true;
            bounds.setLocation(x, y);
            updateCarriedGemsPosition();
        }
    }
    
    // method untuk meletakkan gems pada pemain
    private void updateCarriedGemsPosition(){
        // jika ada gems yang sedang dibawa, posisikan di atas pemain
        if(carriedGems != null){
            carriedGems.setX(x + 12);
            carriedGems.setY(y - 20);
        }
    }
    
    // method untuk mengambil gems
    public void pickupGems(Gems ball){
        this.carriedGems = ball;
        ball.setBeingCarried(true);
        updateCarriedGemsPosition();
    }
    
    // method untuk melepaskan gems yang sedang dibawa
    public Gems dropGems(){
        // jika ada gems yang sedang dibawa, lepaskan dan kembalikan objek gems
        if(carriedGems != null){
            carriedGems.setBeingCarried(false);
            Gems droppedGems = carriedGems;
            carriedGems = null;
            return droppedGems;
        }
        return null;
    }
    
    // Getters and Setters
    public int getX() { return x; }
    public int getY() { return y; }
    public Rectangle getBounds() { return bounds; }
    public boolean isFacingRight() { return facingRight; }
    public int getSpeed() { return speed; }
    public Gems getCarriedGems() { return carriedGems; }
    public boolean isCarryingGems() { return carriedGems != null; }
}
