package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import model.*;
import viewmodel.GameViewModel;

public class GameView extends JFrame implements GameViewModel.GameViewModelListener{
    private GameViewModel viewModel; // game view model untuk logika game
    private MenuView menuView; // menu view untuk logika menu
    private GamePanel gamePanel; // komponen UI
    private Timer gameTimer; // untuk mengatur FPS
    private int currentScore = 0; // untuk mengatur score saat ini
    private int currentCount = 0; // untuk mengatur count saat ini
    
    // array untuk menyimpan status tombol yang ditekan (key states)
    private boolean[] keys = new boolean[256];
    private boolean showGemsInfo = false;
    
    // Load images
    private Image backgroundImage;
    private Image blueGemImage;
    private Image redGemImage;
    private Image greenGemImage;
    private Image whiteGemImage;
    private Image characterLeftImage;
    private Image characterRightImage;
    private Image cartImage;
    private Image gemsInfoImage;
    private Image ropeTexture;

    // variabel untuk timer dan status game over
    private int remainingTime = 0;
    private boolean isGameOver = false;
    
    // koknstruktor
    public GameView(MenuView menuView){
        this.menuView = menuView;
        this.viewModel = new GameViewModel();
        this.viewModel.addListener(this); // daftarkan sebagai listener untuk menerima
        
        // inisialisasi komponen-komponen UI
        loadImages();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        //  set game timer (60 FPS)
        gameTimer = new Timer(16, e -> {
            viewModel.updateGame(); // update logic game
            gamePanel.repaint(); // refresh tampilan
            handleKeyInput(); // handle input dari keyboard
        });
    }
    
    private void loadImages(){
        try{
            // load semua asset gambar dari folder resources
            backgroundImage = new ImageIcon(getClass().getResource("/assets/images/background2.png")).getImage();
            blueGemImage = new ImageIcon(getClass().getResource("/assets/images/blue.png")).getImage();
            redGemImage = new ImageIcon(getClass().getResource("/assets/images/red.png")).getImage();
            greenGemImage = new ImageIcon(getClass().getResource("/assets/images/green.png")).getImage();
            whiteGemImage = new ImageIcon(getClass().getResource("/assets/images/white.png")).getImage();
            characterLeftImage = new ImageIcon(getClass().getResource("/assets/images/character_left.png")).getImage();
            characterRightImage = new ImageIcon(getClass().getResource("/assets/images/character_right.png")).getImage();
            cartImage = new ImageIcon(getClass().getResource("/assets/images/cart.png")).getImage();
            gemsInfoImage = new ImageIcon(getClass().getResource("/assets/images/gems_information.png")).getImage();
            ropeTexture = new ImageIcon(getClass().getResource("/assets/images/rope.png")).getImage();
            
            System.out.println("All images loaded successfully!");
        }catch(Exception e){
            System.err.println("Error loading images: " + e.getMessage());
        }
    }
    
    // inisialisasi komponen-komponen dasar window
    private void initializeComponents(){
        setTitle("Collect the Skill Gemss - Game");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // tidak langsung close, 
        
        // frame menyesuaikan ukuran background
        int bgWidth = backgroundImage.getWidth(null);
        int bgHeight = backgroundImage.getHeight(null);
        setSize(bgWidth, bgHeight + 100); 
        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(bgWidth, bgHeight));
        
        setLocationRelativeTo(null);
        setResizable(false);
        gamePanel.setBackground(Color.BLACK);
    }
    
    // layout komponen UI
    private void setupLayout(){
        setLayout(new BorderLayout());

        // panel game utama di tengah
        add(gamePanel, BorderLayout.CENTER);
        
        // panel instruksi di bawah 
        JPanel instructionsPanel = new JPanel();
        instructionsPanel.setBackground(Color.DARK_GRAY);

        JLabel instructionsLabel = new JLabel("Use Arrow Keys to Move | Click to Throw Lasso | Bring Gems to Cart | Space to Quit | I for Gems Info");
        instructionsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionsLabel.setForeground(Color.WHITE);
        instructionsPanel.add(instructionsLabel);
        
        add(instructionsPanel, BorderLayout.SOUTH);
    }
    
    // method untuk mengatur event handlers (keyboard, mouse, window)
    private void setupEventHandlers(){
        // listener untuk input keyboard
        addKeyListener(new KeyAdapter(){
            @Override
            public void keyPressed(KeyEvent e){
                keys[e.getKeyCode()] = true; // tandai tombol sebagai ditekan
                
                // space key untuk stop game dan kembali ke menu
                if(e.getKeyCode() == KeyEvent.VK_SPACE){
                    if(isGameOver){
                        stopGame();
                    }else{
                        stopGame();
                    }
                }
                
                // key I untuk toggle info gems
                if(e.getKeyCode() == KeyEvent.VK_I){
                    showGemsInfo = !showGemsInfo;
                    gamePanel.repaint();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e){
                keys[e.getKeyCode()] = false; // tandai tombol sebagai dilepas
            }
        });
        
        // listener untuk mouse click (untuk melempar lasso)
        gamePanel.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e){
                // hanya bisa lempar lasso jika game sedang berjalan dan belum game over
                if(viewModel.isPlaying() && !isGameOver){
                    viewModel.throwLasso(e.getX(), e.getY());
                }
            }
        });
        
        // listener untuk window closing
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e){
                stopGame(); // stop game dan kembali ke menu
            }
        });
        
        setFocusable(true);
        requestFocus();
    }
    
    // method untuk menangani input keyboard secara kontinyu
    private void handleKeyInput(){
        // tidak handle input jika game tidak berjalan atau game over
        if(!viewModel.isPlaying() || isGameOver){
            return;
        }
        
        // handle movement keys (Arrow keys atau WASD)
        if(keys[KeyEvent.VK_UP] || keys[KeyEvent.VK_W]){
            viewModel.movePlayer("up");
        }
        if(keys[KeyEvent.VK_DOWN] || keys[KeyEvent.VK_S]){
            viewModel.movePlayer("down");
        }
        if(keys[KeyEvent.VK_LEFT] || keys[KeyEvent.VK_A]){
            viewModel.movePlayer("left");
        }
        if(keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]){
            viewModel.movePlayer("right");
        }
    }
    
    // method untuk memulai game
    public void startGame(String username){
        isGameOver = false;
        viewModel.startGame(username);
        remainingTime = 60; // default 60 detik
        gameTimer.start();
        requestFocus();
    }
    
    // method untuk menghentikan game dan kembali ke menu
    public void stopGame(){
        gameTimer.stop();
        isGameOver = false;
        viewModel.stopGame();
        menuView.showMenu();
    }
    
    // implementasi GameViewModel.GameViewModelListener 

    // dipanggil ketika score atau count berubah
    @Override
    public void onScoreChanged(int score, int count){
        SwingUtilities.invokeLater(() -> {
            this.currentScore = score;
            this.currentCount = count;
        });
    }
    
    // dipanggil ketika state game berubah (playing/stopped)
    @Override
    public void onGameStateChanged(boolean isPlaying){
        SwingUtilities.invokeLater(() -> {
            if (!isPlaying) {
                gameTimer.stop();
            }
        });
    }
    
    // dipanggil ketika gems berhasil ditangkap
    @Override
    public void onGemsCaught(Gems gems){
        System.out.println("Gems caught! Bring it to the cart!");
    }
    
    // dipanggil ketika gems berhasil diantarkan ke keranjang
    @Override
    public void onGemsDelivered(Gems gems){
        System.out.println("Gems delivered! Value: " + gems.getValue());
    }

    // dipanggil ketika timer berubah
    @Override
    public void onTimerChanged(int remainingTime){
        this.remainingTime = remainingTime;
    }

    // dipanggil ketika waktu habis (game over)
    @Override
    public void onTimeUp(){
        if(!isGameOver){
            isGameOver = true;
            System.out.println(">>> Waktu habis, game over dipicu");
            System.out.println(">>> status game over" + isGameOver);

            SwingUtilities.invokeLater(() -> {
                System.out.println(">>> Memanggil repaint dari Swing thread");
                gamePanel.repaint();
            });
        }
    }
    
    // Inner class GamePanel - Custom JPanel untuk rendering game
    private class GamePanel extends JPanel{
        private Map<String, Color> gemsColors; // map warna untuk setiap tipe gems
        
        public GamePanel(){
            // inisialisasi warna untuk setiap tipe gems (fallback jika gambar tidak ada)
            gemsColors = new HashMap<>();
            gemsColors.put("blue", new Color(100, 150, 255));
            gemsColors.put("green", new Color(100, 255, 100));
            gemsColors.put("white", new Color(255, 255, 255));
            gemsColors.put("red", new Color(255, 100, 100));
        }
        
        // method utama untuk rendering semua elemen game
        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // jika game over, hanya tampilkan game over screen
            if(isGameOver){
                drawGameOverOverlay(g2d);
                return;
            }
            
            // jika game tidak berjalan, tidak perlu render apapun
            if(!viewModel.isPlaying()){
                return;
            }
            
            // ambil state game dari ViewModel
            GameState gameState = viewModel.getGameState();
            
            // draw background sesuai desain asli
            drawBackground(g2d);

            // draw game info (timer, score, count)
            drawGameInfo(g2d);
            
            // draw gems
            for(Gems gems : gameState.getGems()){
                drawGems(g2d, gems);
            }
            
            // draw player
            drawPlayer(g2d, gameState.getPlayer());
            
            // draw carried gems (if any)
            Player player = gameState.getPlayer();
            if(player.isCarryingGems()){
                drawGems(g2d, player.getCarriedGems());
            }
            
            // draw lasso
            drawLasso(g2d, gameState.getLasso(), gameState.getPlayer());
            
            // draw cart/basket
            drawCart(g2d);
            
            // draw gems information overlay (jika showGemsInfo = true)
            if(showGemsInfo){
                drawGemsInfoOverlay(g2d);
            }
        }

        // method untuk menggambar layar game over
        private void drawGameOverOverlay(Graphics2D g2d){
            // black screen overlay
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            // judul 
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 64));
            String gameOverText = "GAME OVER";
            FontMetrics fm = g2d.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(gameOverText)) / 2;
            int textY = getHeight() / 2 - 80;
            g2d.drawString(gameOverText, textX, textY);
            
            // final Score
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            String scoreText = "Final Score: " + currentScore;
            fm = g2d.getFontMetrics();
            textX = (getWidth() - fm.stringWidth(scoreText)) / 2;
            textY = getHeight() / 2 - 10;
            g2d.drawString(scoreText, textX, textY);
            
            // count gems
            String countText = "Gems Collected: " + currentCount;
            fm = g2d.getFontMetrics();
            textX = (getWidth() - fm.stringWidth(countText)) / 2;
            textY = getHeight() / 2 + 40;
            g2d.drawString(countText, textX, textY);
            
            // instruksi keluar
            g2d.setFont(new Font("Arial", Font.PLAIN, 20));
            String instruction = "Press SPACE to return to Main Menu";
            fm = g2d.getFontMetrics();
            textX = (getWidth() - fm.stringWidth(instruction)) / 2;
            textY = getHeight() / 2 + 120;
            g2d.drawString(instruction, textX, textY);
        }

        // method untuk memformat waktu dalam format MM:SS
        private String formatTime(int seconds){
            int minutes = seconds / 60;
            int secs = seconds % 60;
            return String.format("%02d:%02d", minutes, secs);
        }

        // method untuk menggambar informasi game (timer, score, count)
        private void drawGameInfo(Graphics2D g2d){
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            
            // draw timer di tengah
            String timeText = formatTime(remainingTime);
            
            // timer shadow
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(timeText, 400, 29);
            
            // timer main text - warna berubah jika waktu < 10 detik
            if(remainingTime <= 10 && remainingTime > 0){
                g2d.setColor(Color.RED); // merah jika waktu hampir habis
            }else{
                g2d.setColor(Color.WHITE);
            }
            g2d.drawString(timeText, 400, 30);
            
            // score dan count di kiri atas
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString("Score: " + currentScore, 20, 29);
            g2d.drawString("Count: " + currentCount, 20, 54);
            
            g2d.setColor(Color.WHITE);
            g2d.drawString("Score: " + currentScore, 20, 30);
            g2d.drawString("Count: " + currentCount, 20, 55);
        }
        
        // method untuk menggambar background
        private void drawBackground(Graphics2D g2d){
            // draw background image langsung full screen
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }

        // method untuk menggambar gems
        private void drawGems(Graphics2D g2d, Gems gems){
            Image gemsImage = getGemsImage(gems.getType());
            int gemsSize = gems.getSize();
            
            // gambar shadow gems
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillOval(gems.getX() + 2, gems.getY() + 2, gemsSize, gemsSize);
        
            // gambar gems image
            g2d.drawImage(gemsImage, gems.getX(), gems.getY(), gemsSize, gemsSize, null);
        }
        
        // method untuk menggambar player
        private void drawPlayer(Graphics2D g2d, Player player){
            // pilih gambar berdasarkan arah player
            Image playerImage = player.isFacingRight() ? characterRightImage : characterLeftImage;
                
            // gambar shadow player
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillRect(player.getX() + 2, player.getY() + 2, 48, 64);
                
            // gambar player image
            g2d.drawImage(playerImage, player.getX(), player.getY(), 48, 64, null);
        }
        
        // method untuk menggambar lasso
        private void drawLasso(Graphics2D g2d, Lasso lasso, Player player){
            if (!lasso.isActive()) return; // tidak gambar jika lasso tidak aktif
            
            Point tip = lasso.getLassoTip();
            int playerCenterX = player.getX() + 22; // titik tengah player
            int playerCenterY = player.getY() + 10;
            
            // gunakan texture untuk tali lasso
            drawTexturedRope(g2d, playerCenterX, playerCenterY, tip.x, tip.y);
            
            // gambar lingkaran lasso di ujung
            g2d.setColor(new Color(160, 82, 45));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(tip.x - 8, tip.y - 8, 16, 16);
            
            // reset stroke ke default
            g2d.setStroke(new BasicStroke(1));
        }

        // method untuk menggambar tali dengan texture
        private void drawTexturedRope(Graphics2D g2d, int x1, int y1, int x2, int y2){
            // hitung jarak dan sudut tali
            double dx = x2 - x1;
            double dy = y2 - y1;
            double distance = Math.sqrt(dx * dx + dy * dy);
            double angle = Math.atan2(dy, dx);
            
            // hitung jumlah segmen berdasarkan jarak
            int segments = (int) (distance / 10); // Setiap 10px satu segmen
            if (segments < 1) segments = 1;
            
            // simpan transformasi asli
            AffineTransform originalTransform = g2d.getTransform();
            
            // gambar segmen tali
            for(int i = 0; i < segments; i++){
                double ratio = (double) i / segments;
                int segX = (int) (x1 + dx * ratio);
                int segY = (int) (y1 + dy * ratio);
                
                // set transformasi untuk rotasi texture
                g2d.translate(segX, segY);
                g2d.rotate(angle);
                
                // gambar texture segment
                g2d.drawImage(ropeTexture, -5, -5, 10, 10, null);
                
                // reset transformasi
                g2d.setTransform(originalTransform);
            }
        }
        
        // method untuk menggambar keranjang/cart
        private void drawCart(Graphics2D g2d){
            int cartX = getWidth() - 80; // posisi di kanan layar
            int cartY = 280; // posisi tetap vertikal
                
            // gambar shadow cart
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillRect(cartX + 2, cartY + 2, 64, 48);
                
            // gambar cart image
            g2d.drawImage(cartImage, cartX, cartY, 64, 48, null);
        }
        
        // method untuk menggambar overlay informasi gems
        private void drawGemsInfoOverlay(Graphics2D g2d){
            if(gemsInfoImage != null){
                // gambar image informasi gems
                g2d.drawImage(gemsInfoImage, 50, 230, 150, 128, null);
            }
            
            // reset stroke ke default
            g2d.setStroke(new BasicStroke(1));
        }
        
        // helper method untuk mendapatkan image gems berdasarkan tipe
        private Image getGemsImage(String gemsType){
            switch(gemsType){
                case "blue": return blueGemImage;
                case "red": return redGemImage;
                case "green": return greenGemImage;
                case "white": return whiteGemImage;
                default: return null;
            }
        }
    }
}