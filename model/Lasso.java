package model;

import java.awt.Point;

public class Lasso{
    private int playerX, playerY; // posisi pemain
    private int targetX, targetY; // posisi target lasso
    private boolean isActive; // apakah lasso aktif
    private boolean isExtending; // apakah lasso sedang diperpanjang
    private double currentLength; // panjang lasso saat ini
    private double maxLength; // panjang maksimum lasso
    private double speed; // kecepatan gerak panjang lasso
    
    public Lasso(){
        // inisialisasi atribut
        this.maxLength = 300; 
        this.speed = 10;
        this.isActive = false; // lasso tidak aktif 
        this.isExtending = false; // lasso tidak sedang diperpanjang 
        this.currentLength = 0;
    }
    
    // method untuk melempar lasso ke target tertentu
    public void throwLasso(int playerX, int playerY, int targetX, int targetY){
        // set posisi pemain dan target, aktifkan lasso, dan mulai memperpanjang
        this.playerX = playerX; 
        this.playerY = playerY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.isActive = true;
        this.isExtending = true;
        this.currentLength = 0;
    }
    
    // method untuk menarik lasso kembali
    public void update(){
        if(isActive){ // jika lasso aktif
            if(isExtending){ // jika lasso sedang diperpanjang
                // perpanjang lasso hingga mencapai panjang maksimum
                currentLength += speed;

                // jika panjang lasso sudah mencapai maksimum, hentikan perpanjangan
                if(currentLength >= maxLength){
                    isExtending = false; 
                }
            }else{ // jika lasso tidak sedang diperpanjang

                // tarik lasso kembali ke pemain dengan mengurangi panjangnya
                currentLength -= speed;

                // jika panjang lasso sudah kurang dari atau sama dengan 0, matikan lasso
                if(currentLength <= 0){
                    isActive = false;
                    currentLength = 0; // reset panjang lasso
                }
            }
        }
    }
    
    // method untuk mendapatkan posisi ujung lasso
    public Point getLassoTip(){

        // jika lasso tidak aktif, kembalikan posisi pemain
        if (!isActive) return new Point(playerX, playerY);
        
        // hitung posisi ujung lasso berdasarkan panjang saat ini dan posisi target
        double distance = Math.sqrt(Math.pow(targetX - playerX, 2) + Math.pow(targetY - playerY, 2));
        double ratio = Math.min(currentLength / distance, 1.0);
        
        // hitung posisi ujung lasso
        int tipX = (int)(playerX + (targetX - playerX) * ratio);
        int tipY = (int)(playerY + (targetY - playerY) * ratio);
        
        // kembalikan posisi ujung lasso sebagai Point
        return new Point(tipX, tipY);
    }
    
    // Getters and Setters
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }

    public double getCurrentLength() { return currentLength; }
    public void setCurrentLength(double currentLength) { this.currentLength = currentLength; }

    public int getPlayerX() { return playerX; }
    public void setPlayerX(int playerX) { this.playerX = playerX; }
    
    public int getPlayerY() { return playerY; }
    public void setPlayerY(int playerY) { this.playerY = playerY; }

    public boolean isExtending() { return isExtending; }
    public void setExtending(boolean extending) { this.isExtending = extending; }

    public int getTargetX() { return targetX; }
    public void setTargetX(int targetX) { this.targetX = targetX; }

    public int getTargetY() { return targetY; }
    public void setTargetY(int targetY) { this.targetY = targetY; }
    
    public double getMaxLength() { return maxLength; }
    public void setMaxLength(double maxLength) { this.maxLength = maxLength; }
    
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
}