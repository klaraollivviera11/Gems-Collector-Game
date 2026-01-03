import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MenuView;

public class Main{
    /*
     * Saya Klara Ollivviera Augustine Gunawan dengan NIM 2306205 
     * mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah
     * Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya maka saya
     * tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
    */
    
    public static void main(String[] args){
        // Set look and feel
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }catch(Exception e){
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
        
        // Start application
        SwingUtilities.invokeLater(() -> {
            try{
                MenuView menuView = new MenuView();
                menuView.setVisible(true);
            }catch(Exception e) {
                System.err.println("Error starting application: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
