package model;

//import konektor
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class THasil extends DB{
    public THasil() throws Exception, SQLException{
        //konstruktor
        super();
    }

    public void getByUsername(String username){
        //mengeksekusi query untuk mengambil data berdasarkan username
        try {
            String query = "SELECT * FROM thasil WHERE username = '" + username + "'";
            createQuery(query);
        } catch (Exception e) {
            //tampilkan kesalahan jika terjadi kesalahan
            System.out.println(e.getMessage());
        }
    }

    public void create(String username){
        //mengeksekusi query untuk membuat data baru
        try {
            String query = "INSERT INTO thasil (username, skor, count) VALUES ('" + username + "', 0, 0)";
            createUpdate(query);
        } catch (Exception e) {
            //tampilkan kesalahan jika terjadi kesalahan
            System.out.println(e.getMessage());
        }
    }

    public void update(String username, int skor, int count){
        //mengeksekusi query untuk mengupdate data berdasarkan username
        try {
            String query = "UPDATE thasil SET skor = " + skor + ", count = " + count + " WHERE username = '" + username + "'";
            createUpdate(query);
        } catch (Exception e) {
            //tampilkan kesalahan jika terjadi kesalahan
            System.out.println(e.getMessage());
        }
    }

    public DefaultTableModel getTabel(){
        //mengembalikan tabel hasil dari query
        try {
            Object[] kolom = {"Username", "Score", "Count"}; //kolom tabel
            DefaultTableModel tabel = new DefaultTableModel(null, kolom); // inisialisasi tabel
 
            //query untuk mengambil data dari tabel thasil, diurutkan berdasarkan skor secara menurun
            String query = "SELECT * FROM thasil ORDER BY skor DESC";
            this.createQuery(query);

            while(this.getResult().next()){
                Object[] row = new Object[3];
                row[0] = this.getResult().getString("username");
                row[1] = this.getResult().getInt("skor");
                row[2] = this.getResult().getInt("count");

                tabel.addRow(row);
            }

            return tabel;
        } catch (Exception e) {
            //tampilkan kesalahan jika terjadi kesalahan
            System.out.println(e.getMessage());
            return null;
        }
    }
}