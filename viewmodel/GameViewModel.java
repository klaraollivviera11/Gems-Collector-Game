package viewmodel;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import model.*;
import utils.Sound;

public class GameViewModel{
    private GameState gameState; // state game yang menyimpan informasi tentang permainan
    private THasil tHasil; // objek untuk mengakses database hasil permainan
    private Random random; // objek random untuk menghasilkan warna gems secara acak
    private List<GameViewModelListener> listeners; // daftar listener yang akan menerima notifikasi dari ViewModel
    private Sound sound; // objek untuk mengelola suara permainan
    
    public interface GameViewModelListener{ // Interface untuk listener yang akan menerima notifikasi dari ViewModel
        void onScoreChanged(int score, int count);
        void onGameStateChanged(boolean isPlaying);
        void onGemsCaught(Gems gems);
        void onGemsDelivered(Gems gems);
        void onTimerChanged(int remainingTime); // Tambah ini
        void onTimeUp();
    }
    
    public GameViewModel(){
        // Inisialisasi atribut permainan
        this.gameState = new GameState();
        this.random = new Random();
        this.listeners = new ArrayList<>();
        this.sound = new Sound();
        
        // load background sound saat initialization
        sound.loadSound("background", "sound.wav");

        // Inisialisasi model THasil untuk mengakses data permainan
        try{
            this.tHasil = new THasil();
        }catch(Exception e){
            System.err.println("Error connecting to database: " + e.getMessage());
        }
    }
    
    // method untuk menambahkan listener
    public void addListener(GameViewModelListener listener){
        listeners.add(listener);
    }
    
    // method untuk memulai permainan
    public void startGame(String username){
        // validasi username
        gameState.startGame(username);

        // start background sound saat game dimulai
        sound.playSoundLoop("background");

        notifyGameStateChanged();
    }
    
    // method untuk menghentikan permainan
    public void stopGame(){
        // stop background sound saat game berhenti
        sound.stopSound("background");
        saveScore();
        gameState.stopGame();
        notifyGameStateChanged();
    }
    
    // method untuk memperbarui permainan
    public void updateGame(){
        // cek apakah game sedang berjalan
        if(!gameState.isPlaying()){
            // jika game tidak sedang berjalan, tidak perlu update
            return;
        }

        // update timer
        int previousTime = gameState.getRemainingTime();
        gameState.updateTimer();
        int currentTime = gameState.getRemainingTime();
        
        // notifikasi perubahan timer hanya jika ada perubahan
        if(previousTime != currentTime){
            notifyTimerChanged(currentTime);
        }
        
        // cek apakah waktu sudah habis
        if(gameState.isTimeUp()){
            // stop sound saat waktu sudah habis
            sound.stopSound("background");
            notifyTimeUp();
            stopGame();
            return;
        }
        
        // update pergerakan gems
        for(Gems gems : gameState.getGems()){
            // update posisi gems
            gems.move();
        }
        
        // update lasso
        gameState.getLasso().update();
        
        // cek collision antara gems
        checkGemsCollisions();

        // cek collision antara lasso dan gems
        checkLassoCollision();
        
        // cek collision antara player dan cart
        checkCartCollision();
        
        // generate new gems jika kurang dari 10
        if(gameState.getGems().size() < 10){
            generateNewGems();
        }
        
        // hapus gems yang sudah keluar dari layar
        removeOffScreenGemss();
    }

    // method untuk mencegah gems collision
    private void checkGemsCollisions(){
        List<Gems> gemss = gameState.getGems(); // ambil daftar gems yang sedang bergerak
        for(int i = 0; i < gemss.size(); i++){
            for(int j = i + 1; j < gemss.size(); j++){
                // cek collision antar gems
                Gems gems1 = gemss.get(i);
                Gems gems2 = gemss.get(j);
                
                // jika gems colliding
                if(gems1.isCollidingWith(gems2)){
                    // pisahkan gems yang collision
                    separateGemss(gems1, gems2);
                }
            }
        }
    }
    
    // method untuk memisahkan gems yang collision
    private void separateGemss(Gems gems1, Gems gems2){
        if(gems1.isMovingRight() == gems2.isMovingRight()){ // Jika kedua gems bergerak ke arah yang sama
            if(gems1.isMovingRight()){ // jika kedua gems bergerak ke kanan
                if(gems1.getX() < gems2.getX()){ // gems1 di kiri, geser ke kanan
                    gems1.setX(gems1.getX() - 10);
                }else{ // gems2 di kiri, geser ke kanan
                    gems2.setX(gems2.getX() - 10);
                }
            }else{ // ika kedua gems bergerak ke kiri
                if(gems1.getX() > gems2.getX()){ // gems1 di kanan, geser ke kiri
                    gems1.setX(gems1.getX() + 10);
                }else{ // gems2 di kanan, geser ke kiri
                    gems2.setX(gems2.getX() + 10);
                }
            }
        }
    }

    // method untuk menggerakkan pemain
    public void movePlayer(String direction){
        if(!gameState.isPlaying()){ // jika game tidak sedang berjalan, tidak perlu menggerakkan pemain
            return;
        }
        
        Player player = gameState.getPlayer(); // ambil objek pemain dari game state
        switch (direction.toLowerCase()){ // cek arah gerakan pemain
            case "up": // gerakkan pemain ke atas
                player.moveUp(); // naikan pemain ke atas
                break;
            case "down": // gerakkan pemain ke bawah
                player.moveDown(); // turunkan pemain ke bawah
                break;
            case "left": // gerakkan pemain ke kiri
                player.moveLeft(); // geser pemain ke kiri
                break;
            case "right": // gerakkan pemain ke kanan
                player.moveRight(); // geser pemain ke kanan
                break;
        }
    }
    
    // method untuk menggerakan lasso
    public void throwLasso(int targetX, int targetY){
        if(!gameState.isPlaying()){ // jika jika game tidak sedang berjalan, tidak perlu menggerakkan pemain
            return;
        }
        
        Player player = gameState.getPlayer(); // ambil objek pemain dari game state
        gameState.getLasso().throwLasso(
            player.getX() + 24,
            player.getY() + 32,
            targetX,
            targetY
        ); // panggil fungsi get lasso
    }
    
    // cek collision lasso dengan gems
    private void checkLassoCollision(){
        Lasso lasso = gameState.getLasso(); // ambil objek lasso dari game state
        if (!lasso.isActive()) return;
        
        Player player = gameState.getPlayer(); // ambil objek pemain dari game state
        if (player.isCarryingGems()) return; // tidak bisa catch gems lain jika sudah bawa
        
        Point lassoTip = lasso.getLassoTip();  
        Rectangle lassoRect = new Rectangle(lassoTip.x - 5, lassoTip.y - 5, 10, 10);
        
        Iterator<Gems> iterator = gameState.getGems().iterator();
        while(iterator.hasNext()){
            Gems gems = iterator.next();
            if(!gems.isCaught() && !gems.isBeingCarried() && gems.getBounds().intersects(lassoRect)){ // gems ditangkap lasso
                player.pickupGems(gems);
                iterator.remove(); // Remove from moving gemss list
                
                notifyGemsCaught(gems);
            }
        }
    }
    
    // method cek collision pemain dengan keranjang
    private void checkCartCollision(){
        Player player = gameState.getPlayer();
        if (!player.isCarryingGems()) return;
        
        // posisi keranjang
        Rectangle cartRect = new Rectangle(720, 280, 64, 48);
        
        // cek apakah pemain menyentuh keranjang
        if(player.getBounds().intersects(cartRect)){
            Gems deliveredGems = player.dropGems();
            if(deliveredGems != null){
                gameState.addScore(deliveredGems.getValue()); // tambah skor berdasarkan poin gems
                notifyScoreChanged(); // beri tahu listener bahwa skor berubah
                notifyGemsDelivered(deliveredGems); // Beri tahu listener bahwa gems berhasil dikirim
            }
        }
    }

    private void generateNewGems(){
        String[] types = {"blue", "green", "white", "red"};
        String type = types[random.nextInt(types.length)];
        
        // random posisi gems dari atas atau bawah
        if(random.nextBoolean()){
            // dari atas: gems muncul dari kanan dan bergerak ke kiri secara zigzag
            int zigzagY = 50 + random.nextInt(50); // Y antara 50-110
            Gems gems = new Gems(800, zigzagY, type, false, 48); // spawn dari kanan

            // cek agar tidak terlalu dekat dengan gems lain
            boolean tooClose = false;
            for(Gems existingGems : gameState.getGems()){
                double distance = Math.sqrt(
                    Math.pow(gems.getX() - existingGems.getX(), 2) + 
                    Math.pow(gems.getY() - existingGems.getY(), 2)
                );
                if(distance < 150){ // Minimum distance 150px
                    tooClose = true;
                }
            }
            
            // jika tidak terlalu dekat, tambahkan gems baru
            if(!tooClose){
                gameState.getGems().add(gems);
            }
        }else{
            // dari bawah: gems muncul dari kiri dan bergerak ke kanan secara zigzag
            int zigzagY = 450 + random.nextInt(120); // Y antara 450-570
            Gems gems = new Gems(-48, zigzagY, type, true, 48); // spawn dari kiri

            // Check jarak dengan gems yang sudah ada
            boolean tooClose = false;
            for(Gems existingGems : gameState.getGems()){
                double distance = Math.sqrt(
                    Math.pow(gems.getX() - existingGems.getX(), 2) + 
                    Math.pow(gems.getY() - existingGems.getY(), 2)
                );
                if(distance < 150){ // Minimum distance 150px
                    tooClose = true;
                }
            }
            
            if(!tooClose){
                gameState.getGems().add(gems);
            }
        }
    }
    
    private void removeOffScreenGemss(){
        // menghapus gems yang keluar layar dan belum tertangkap/diambil
        gameState.getGems().removeIf(gems -> 
            (gems.getX() < -100 || gems.getX() > 900) && !gems.isCaught() && !gems.isBeingCarried()
        );
    }
    
    private void saveScore(){
        try{
            tHasil.getByUsername(gameState.getUsername()); // ambil data pemain dari DB
        
            boolean userExists = false;
            int currentScore = 0;
            int currentCount = 0;
        
            // cek apakah pemain sudah pernah bermain sebelumnya
            if(tHasil.getResult().next()){
                userExists = true;
                currentScore = tHasil.getResult().getInt("skor");
                currentCount = tHasil.getResult().getInt("count");
            }
        
            tHasil.closeResult();
        
            if(userExists){ // apabila pemain pernah bermain
                // update skor pengguna lama
                tHasil.update(
                    gameState.getUsername(),
                    currentScore + gameState.getScore(),
                    currentCount + gameState.getCount()
                );
                System.out.println("Updated score for existing user: " + gameState.getUsername());
            }else{ // kalau belum pernah main, buat data baru
                tHasil.create(gameState.getUsername());
                tHasil.update(
                    gameState.getUsername(),
                    gameState.getScore(),
                    gameState.getCount()
                );
                System.out.println("Created new user and saved score: " + gameState.getUsername());
            }
        
        }catch (Exception e){
            System.err.println("Error saving score: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // method untuk cleanup sound (dipanggil dari View saat window closing)
    public void dispose(){
        sound.dispose();
    }
    
    // notification methods
    // memberi tahu semua listener bahwa skor dan jumlah gems telah berubah
    private void notifyScoreChanged(){
        for(GameViewModelListener listener : listeners){
            listener.onScoreChanged(gameState.getScore(), gameState.getCount());
        }
    }
    
    // memberi tahu semua listener bahwa status permainan telah berubah (mulai/berhenti)
    private void notifyGameStateChanged() {
        for (GameViewModelListener listener : listeners) {
            listener.onGameStateChanged(gameState.isPlaying());
        }
    }
    
    // memberi tahu semua listener bahwa pemain telah menangkap gems
    private void notifyGemsCaught(Gems gems) {
        for (GameViewModelListener listener : listeners) {
            listener.onGemsCaught(gems);
        }
    }
    
    // memberi tahu semua listener bahwa pemain telah mengantarkan gems ke keranjang
    private void notifyGemsDelivered(Gems gems) {
        for (GameViewModelListener listener : listeners) {
            listener.onGemsDelivered(gems);
        }
    }

    // memberi tahu semua listener bahwa waktu permainan berubah (setiap detik)
    private void notifyTimerChanged(int remainingTime) {
        for (GameViewModelListener listener : listeners) {
            listener.onTimerChanged(remainingTime);
        }
    }

    // memberi tahu semua listener bahwa waktu permainan telah habis (game over)
    private void notifyTimeUp() {
        for (GameViewModelListener listener : listeners) {
            listener.onTimeUp();
        }
    }
    
    // Getters
    public GameState getGameState() { return gameState; }
    public boolean isPlaying() { return gameState.isPlaying(); }
}
