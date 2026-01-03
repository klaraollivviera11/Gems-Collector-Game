package model;

//import konektor
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//kelas DB
public class DB{
	private String ConAddress = "jdbc:mysql://localhost:3306/TMD?user=root&password="; //alamat koneksi ke MySQL

	//konfigurasi koneksi==>jdbc:mysql://localhost:3306/nama_database?user=nama_user&password=password
	private Statement stmt = null;
	private ResultSet rs = null;
	private Connection conn = null;

	public DB() throws Exception, SQLException{
		//method DB
		//konstruktor: melakukan koneksi ke MySQL dan basis data
		//menerima masukan berupa string alamat koneksi ke MySQL dan basis data

		try{
			//membuat driver MySQL
			Class.forName("com.mysql.cj.jdbc.Driver").newInstance();
			//membuat koneksi ke MySQL
			conn = DriverManager.getConnection(ConAddress);
			conn.setTransactionIsolation(conn.TRANSACTION_READ_COMMITTED);
		}catch(SQLException es){
			throw  es;
		}
	}

	public void createQuery(String Query) throws Exception, SQLException{
		//method createQuery
		//mengeksekusi query tanpa mengubah isi data
		//menerima masukan berupa string query
		try{
			stmt = conn.createStatement();
			
			//eksekusi query
			rs = stmt.executeQuery(Query);
			if(stmt.execute(Query)){
				//ambil hasil query
				rs = stmt.getResultSet();
			}
		}catch(SQLException es){
			//eksepsi jika query gagal dieksekusi
			throw es;	
		}
	}

	public void createUpdate(String Query) throws Exception, SQLException{
		//method createQuery
		//mengeksekusi query yang menguvah isi data (update, insert, delete)
		//menerima masukan berupa string query

		try{
			stmt = conn.createStatement();
			//eksekusi query
			int hasil = stmt.executeUpdate(Query);
		}catch(SQLException es){
			throw es;
		}
	}

	public ResultSet getResult() throws Exception{
		//methdo getResult
		//memberikan haisl query
		ResultSet Temp = null;
		try{
			return rs;
		}catch(Exception ex){
			//eksepsi jika hasil tidak dapat dikembalikan
			return Temp;
		}
	}

	public void closeResult() throws SQLException, Exception{
		//method closeResult
		//menutup hubungan dari eksekusi query
		if(rs != null){
			try {
				rs.close();
			}catch(SQLException sqlEx){
				rs = null;
				throw sqlEx;
			}
		}

		if(stmt != null){
			try {
				stmt.close();
			}catch(SQLException sqlEx){
				stmt = null;
				throw sqlEx;
			}
		}
	}

	public void closeConnection() throws SQLException, Exception{
		//method closeConnection
		//menutup hubungan dengan MySQL dan basis data
		if(conn != null){
			try{
				conn.close();
			}catch(SQLException sqlEx){
				conn = null;
			}
		}
	}
}