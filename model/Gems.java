package model;

import java.awt.Rectangle;
import java.util.Random;

public class Gems{
    private int x, y; // posisi gems
    private int poin; // poin nilai gems
    private String warna; // warna gems "blue", "red", "green", "white"
    private boolean isMovingRight; // arah gerak gems
    private int speed; // kecepatan gerak gems
    private boolean isCaught; // apakah gems sudah ditangkap
    private boolean isBeingCarried; // apakah gems sedang dibawa oleh player
    private Rectangle bounds; // batasan area untuk collision detection
    private int size; // ukuran gems
    
    public Gems(int x, int y, String warna, boolean movingRight, int size){
        // inisialisasi atribut
        this.x = x; 
        this.y = y;
        this.warna = warna;
        this.isCaught = false; // belum ditangkap
        this.isBeingCarried = false; // belum ditangkap atau dibawa
        this.speed = 2;
        this.isMovingRight = movingRight;
        this.size = size;
        
        // set poin berdasarkan warna
        switch(warna){
            case "blue": 
                this.poin = 10; 
                break;
            case "green": 
                this.poin = 20; 
                break;
            case "white": 
                this.poin = 30; 
                break;
            case "red": 
                this.poin = 50;
                break;
            default: 
                this.poin = 10;
        }
        
        // Inisialisasi bounds untuk collision detection
        this.bounds = new Rectangle(x, y, size, size); 
    }

    // konstruktor dengan ukuran default
    public Gems(int x, int y, String warna, boolean movingRight){
        this(x, y, warna, movingRight, 48);
    }
    
    // konstruktor dengan ukuran default dan arah gerak acak
    public Gems(int x, int y, String warna){
        this(x, y, warna, new Random().nextBoolean(), 48);
    }
    
    // Method untuk menggerakkan gems
    public void move(){
        // jika gems belum ditangkap atau sedang dibawa
        if(!isCaught && !isBeingCarried){
            // jika isMovingRight true, gems bergerak ke kanan, apabila false bergerak ke kiri
            if(isMovingRight){
                // bergerak ke kanan
                x += speed;
                if(x > 800){ // reset posisi jika keluar layar kanan
                    x = -size;
                }
            }else{
                // bergerak ke kiri
                x -= speed;
                if(x < -size){ // reset posisi jika keluar layar kiri
                    x = 800;
                }
            }
            // update bounds sesuai posisi baru
            bounds.setLocation(x, y);
        }
    }

    // method untuk cek collision dengan gems lain
    public boolean isCollidingWith(Gems other){
        if(this == other) return false; // jangan check dengan diri sendiri

        // Cek apakah bounds dari kedua gems saling berpotongan
        return this.bounds.intersects(other.bounds);
    }
    
    // Getters and Setters
    public int getX() { return x; }
    public void setX(int x){ 
        this.x = x; 
        bounds.setLocation(x, y);
    }
    
    public int getY() { return y; }
    public void setY(int y){ 
        this.y = y; 
        bounds.setLocation(x, y);
    }
    
    public int getValue() { return poin; }
    public void setValue(int poin) { this.poin = poin; }
    public String getType() { return warna; }
    public void setType(String warna) { this.warna = warna; }
    public boolean isCaught() { return isCaught; }
    public void setCaught(boolean caught) { this.isCaught = caught; }
    public boolean isBeingCarried() { return isBeingCarried; }
    public void setBeingCarried(boolean carried) { this.isBeingCarried = carried; }
    public Rectangle getBounds() { return bounds; }
    public void setBounds(Rectangle bounds){ 
        this.bounds = bounds; 
        this.x = bounds.x; 
        this.y = bounds.y; 
    }
    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }
    public boolean isMovingRight() { return isMovingRight; }
    public int getSize() { return size; }

}
