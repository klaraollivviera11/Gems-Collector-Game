package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import viewmodel.MenuViewModel;

public class MenuView extends JFrame implements MenuViewModel.MenuViewModelListener{
    private MenuViewModel viewModel; // viewModel untuk logika di balik menu
    private JTextField fieldUsername; // input untuk nama pengguna
    private JTable tabelScore; // tabel leaderboard
    private JButton playButton; // button untuk mulai bermain
    private JButton quitButton; // button untuk keluar dari game
    private GameView gameView; // objek game view
    
    public MenuView(){
        this.viewModel = new MenuViewModel();
        this.viewModel.addListener(this); // daftarkan diri sebagai listener
        
        initializeComponents(); // inisialisasi komponen UI
        setupLayout(); // atur layout
        setupEventHandlers(); // daftarkan semua event handler
        
        // load leaderboard awal dari ViewModel
        viewModel.loadLeaderboard();
    }
    
    // inisialisasi komponen-komponen UI
    private void initializeComponents(){
        setTitle("Gems Collector");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Color.WHITE);
        
        // username input
        fieldUsername = new JTextField(15);
        fieldUsername.setFont(new Font("Arial", Font.PLAIN, 16));
        fieldUsername.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        
        // buttons
        playButton = new JButton("Play");
        playButton.setFont(new Font("Arial", Font.PLAIN, 16));
        playButton.setPreferredSize(new Dimension(120, 35));
        playButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        playButton.setBackground(Color.WHITE);
        
        quitButton = new JButton("Quit");
        quitButton.setFont(new Font("Arial", Font.PLAIN, 16));
        quitButton.setPreferredSize(new Dimension(120, 35));
        quitButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        quitButton.setBackground(Color.WHITE);
        
        // leaderboard table
        tabelScore = new JTable();
        tabelScore.setFont(new Font("Arial", Font.PLAIN, 14));
        tabelScore.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        tabelScore.setRowHeight(30);
        tabelScore.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelScore.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        tabelScore.setGridColor(Color.BLACK);
        tabelScore.setShowGrid(true);
        
        // set table header background
        tabelScore.getTableHeader().setBackground(Color.GRAY);
        
         // kolom Score dan Count di tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
    }
    
    // atur layout komponen
    private void setupLayout(){
        setLayout(null); // manual (absolute positioning)
        
        // Judul
        JLabel titleLabel = new JLabel("GEMS COLLECTOR");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBounds(0, 30, 800, 30);
        add(titleLabel);
        
        // username label dan input
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameLabel.setBounds(170, 100, 80, 25);
        add(usernameLabel);
        
        fieldUsername.setBounds(270, 100, 200, 30);
        add(fieldUsername);
        
        // play button
        playButton.setBounds(490, 100, 120, 30);
        add(playButton);
        
        // leaderboard table
        setupLeaderboardTable();
        
        // quit button
        quitButton.setBounds(340, 400, 120, 35);
        add(quitButton);

        // label kredit
        JLabel creditLabel = new JLabel("Credit Assets from OpenGameArt");
        creditLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        creditLabel.setForeground(Color.GRAY);
        creditLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        creditLabel.setBounds(310, 450, 800, 40);
        add(creditLabel);
    }
    
    // inisialisasi dan konfigurasi tabel leaderboard
    private void setupLeaderboardTable(){
        // buat model tabel
        String[] columnNames = {"Username", "Score", "Count"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
        
        tabelScore.setModel(model);
        
        // atur lebar kolom
        tabelScore.getColumnModel().getColumn(0).setPreferredWidth(200); // Username
        tabelScore.getColumnModel().getColumn(1).setPreferredWidth(100); // Score
        tabelScore.getColumnModel().getColumn(2).setPreferredWidth(100); // Count
        
        // center alignment untuk Score dan Count
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabelScore.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tabelScore.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        
        // scroll pane
        JScrollPane scrollPane = new JScrollPane(tabelScore);
        scrollPane.setBounds(200, 160, 400, 200);
        scrollPane.setBackground(Color.WHITE);
        
        add(scrollPane);
    }
    
    // daftar semua action dan event listener
    private void setupEventHandlers(){
        // tombol Play ditekan
        playButton.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                String username = fieldUsername.getText().trim();
                viewModel.startGame(username);
            }
        });
        
        // tombol Quit ditekan
        quitButton.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                int option = JOptionPane.showConfirmDialog(
                    MenuView.this,
                    "Are you sure you want to quit?",
                    "Confirm Quit",
                    JOptionPane.YES_NO_OPTION
                );
                if (option == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        
        // tekan Enter di field username = langsung mulai game
        fieldUsername.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                String username = fieldUsername.getText().trim();
                viewModel.startGame(username);
            }
        });
        
        // klik pada baris tabel akan menampilkan username ke input field
        tabelScore.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                int selectedRow = tabelScore.getSelectedRow();
                if(selectedRow >= 0){
                    String selectedUsername = (String) tabelScore.getValueAt(selectedRow, 0);
                    fieldUsername.setText(selectedUsername);
                }
            }
        });

        // // Mouse click listener untuk tabel
        // tabelScore.addMouseListener(new java.awt.event.MouseAdapter() {
        //     @Override
        //     public void mouseClicked(java.awt.event.MouseEvent e) {
        //         if (e.getClickCount() == 1) {
        //             int selectedRow = tabelScore.getSelectedRow();
        //             if (selectedRow >= 0) {
        //                 String selectedUsername = (String) tabelScore.getValueAt(selectedRow, 0);
        //                 fieldUsername.setText(selectedUsername);
        //             }
        //         }
        
        //         // Double click untuk langsung play
        //         if (e.getClickCount() == 2) {
        //             int selectedRow = tabelScore.getSelectedRow();
        //             if (selectedRow >= 0) {
        //                 String selectedUsername = (String) tabelScore.getValueAt(selectedRow, 0);
        //                 fieldUsername.setText(selectedUsername);
        //                 viewModel.startGame(selectedUsername);
        //             }
        //         }
        //     }
        // });
    }
    
    // implementasi MenuViewModel.MenuViewModelListener 

    // callback ketika leaderboard diperbarui oleh ViewModel
    @Override
    public void onLeaderboardUpdated(DefaultTableModel tableModel){
        SwingUtilities.invokeLater(() -> {
            // kosongkan isi tabel
            DefaultTableModel currentModel = (DefaultTableModel) tabelScore.getModel();
            currentModel.setRowCount(0);
            
            // masukkan data baru dari ViewModel
            for(int i = 0; i < tableModel.getRowCount(); i++){
                Object[] row = new Object[3];
                row[0] = tableModel.getValueAt(i, 0); // Username
                row[1] = tableModel.getValueAt(i, 1); // Score
                row[2] = tableModel.getValueAt(i, 2); // Count
                currentModel.addRow(row);
            }
            
            // refresh table
            tabelScore.revalidate();
            tabelScore.repaint();
        });
    }
    
    // callback ketika ViewModel meminta game dimulai
    @Override
    public void onGameStartRequested(String username){
        SwingUtilities.invokeLater(() -> {
            // sembunyikan menu dan tampilkan game view
            setVisible(false);
            
            if (gameView == null) {
                gameView = new GameView(this);
            }
            
            gameView.startGame(username);
            gameView.setVisible(true);
        });
    }
    
    // callback jika terjadi error dari ViewModel
    @Override
    public void onError(String message){
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }
    
    // method untuk menampilkan kembali menu utama (biasanya setelah game selesai)
    public void showMenu(){
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            if(gameView != null){
                gameView.setVisible(false);
            }
            
            // kosongkan field username dan fokuskan
            fieldUsername.setText("");
            fieldUsername.requestFocus();
        });
    }
}