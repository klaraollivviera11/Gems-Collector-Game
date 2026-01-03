package viewmodel;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.THasil;

public class MenuViewModel{
    private THasil tHasil; // model untuk mengakses data permainan
    private List<MenuViewModelListener> listeners; // daftar listener yang akan menerima notifikasi dari ViewModel
    
    public interface MenuViewModelListener{ // Interface untuk listener yang akan menerima notifikasi dari ViewModel
        void onLeaderboardUpdated(DefaultTableModel tableModel);
        void onGameStartRequested(String username);
        void onError(String message);
    }
    
    // Konstruktor untuk inisialisasi ViewModel
    public MenuViewModel(){
        // Inisialisasi daftar listener
        this.listeners = new ArrayList<>();
        
        // Inisialisasi model THasil untuk mengakses data permainan
        try{
            this.tHasil = new THasil();
        }catch(Exception e){
            System.err.println("Error connecting to database: " + e.getMessage());
        }
    }
    
    // method untuk menambahkan listener
    public void addListener(MenuViewModelListener listener){
        listeners.add(listener);
    }
    
    // method untuk ambil data tabel dari model THasil
    public void loadLeaderboard(){
        try{
            // ambil data leaderboard dari model THasil
            DefaultTableModel tableModel = tHasil.getTabel();
            notifyLeaderboardUpdated(tableModel);
        }catch(Exception e){
            notifyError("Error loading leaderboard: " + e.getMessage());
        }
    }
    
    // method untuk memulai permainan
    public void startGame(String username){
        if(username == null || username.trim().isEmpty()){
            notifyError("Please enter a username before playing!");
            return;
        }
        
        // validasi panjang username
        if(username.trim().length() < 3){
            notifyError("Username must be at least 3 characters long!");
            return;
        }
        
        // validasi karakter username
        notifyGameStartRequested(username.trim());
    }
    
    // Notification methods

    // untuk memberitahu listener tentang pembaruan leaderboard
    private void notifyLeaderboardUpdated(DefaultTableModel tableModel) {
        for (MenuViewModelListener listener : listeners) {
            listener.onLeaderboardUpdated(tableModel);
        }
    }
    
    // untuk memberitahu listener tentang permintaan memulai permainan
    private void notifyGameStartRequested(String username) {
        for (MenuViewModelListener listener : listeners) {
            listener.onGameStartRequested(username);
        }
    }
    
    // untuk memberitahu listener tentang kesalahan
    private void notifyError(String message) {
        for (MenuViewModelListener listener : listeners) {
            listener.onError(message);
        }
    }
}
