package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameState{
    private int score; // total score pemain
    private int count; // jumlah gems yang sudah ditangkap pemain
    private String username; // nama pengguna yang sedang bermain
    private boolean isPlaying; // status permainan (sedang bermain atau tidak)
    private List<Gems> gems; // daftar gems yang ada di permainan
    private Player player; // objek pemain yang sedang bermain
    private Lasso lasso; // objek lasso yang digunakan pemain
    private Random random; // objek random untuk menghasilkan warna gems secara acak
    private int gameTimeLimit; // batas waktu permainan dalam detik
    private long gameStartTime; // waktu mulai permainan dalam milidetik
    private int remainingTime; // waktu yang tersisa dalam permainan dalam detik
    
    public GameState(){
        // Inisialisasi atribut permainan
        this.score = 0;
        this.count = 0;
        this.isPlaying = false; // permainan belum dimulai
        this.gems = new ArrayList<>();
        this.lasso = new Lasso();
        this.random = new Random();
    }
    
    // method untuk memulai permainan
    public void startGame(String username){
        this.username = username;
        this.score = 0;
        this.count = 0;
        this.isPlaying = true; // permainan dimulai
        this.gems.clear(); // kosongkan daftar gems
        this.player = new Player(400, 250); // pemain ada diposisi tengah

        // inisialisasi timer
        this.gameTimeLimit = 60;
        this.gameStartTime = System.currentTimeMillis();
        this.remainingTime = gameTimeLimit;
        
        // generate initial gems
        generateGems();
    }

    // method untuk menghasilkan gems
    public void generateGems(){
        String[] warna = {"blue", "green", "white", "red"}; 
        
        // generate gems untuk bagian atas (KANAN KE KIRI) - ZIG ZAG
        for(int i = 0; i < 10; i++){ 
            String type = warna[random.nextInt(warna.length)];
            // spawn dari kanan dengan pola zig-zag
            int zigzagY = 50 + (i % 2) * 80; // Y: 50, 130, 50, 130
            Gems ball = new Gems(800 + i * 300, zigzagY, type, false, 48); 
            gems.add(ball); // tambahkan gems ke daftar
        }
        
        // generate gems untuk bagian bawah (KIRI KE KANAN) - ZIG ZAG  
        for(int i = 0; i < 10; i++){ 
            String type = warna[random.nextInt(warna.length)];
            // spawn dari kiri dengan pola zig-zag - POSISI LEBIH BAWAH
            int zigzagY = 450 + (i % 2) * 80; // Y: 450, 530, 450, 530
            Gems ball = new Gems(-300 - i * 300, zigzagY, type, true, 48);
            gems.add(ball); // tambahkan gems ke daftar
        }
    }
    
    // method untuk menambahkan score
    public void addScore(int points){
        this.score += points;
        this.count++;
    }
    
    // method untuk menghentikan permainan
    public void stopGame() {
        this.isPlaying = false;
    }

    // method untuk mengupdate status permainan
    public void updateTimer(){
        if (!isPlaying) return; // tidak perlu update jika permainan tidak sedang berlangsung
        
        // hitung waktu yang telah berlalu sejak permainan dimulai
        long currentTime = System.currentTimeMillis();
        long elapsedSeconds = (currentTime - gameStartTime) / 1000;
        remainingTime = gameTimeLimit - (int)elapsedSeconds;
        
        if(remainingTime <= 0){
            remainingTime = 0; // game over - waktu habis
        }
    }
    
    // method untuk mendapatkan waktu yang tersisa
    public int getRemainingTime() { 
        return Math.max(0, remainingTime); 
    }

    // method untuk mengecek apakah waktu permainan sudah habis
    public boolean isTimeUp() {
        return remainingTime <= 0;
    }

    // method untuk mengatur batas waktu permainan
    public void setGameTimeLimit(int seconds) {
        this.gameTimeLimit = seconds;
    }
    
    // Getters and Setters
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public boolean isPlaying() { return isPlaying; }
    public void setPlaying(boolean isPlaying) { this.isPlaying = isPlaying; }

    public List<Gems> getGems() { return gems; }
    public void setGems(List<Gems> gems) { this.gems = gems; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public Lasso getLasso() { return lasso; }
    public void setLasso(Lasso lasso) { this.lasso = lasso; }

    public Random getRandom() { return random; }
    public void setRandom(Random random) { this.random = random; }
}
