import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    // THÔNG SỐ CỬA SỔ (Bài 1)
    int boardWidth = 360;
    int boardHeight = 640;

    // HÌNH ẢNH 
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    // ĐỐI TƯỢNG BIRD (Bài 2)
    int birdX = boardWidth / 8;
    int birdY = boardHeight / 2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    // ĐỐI TƯỢNG PIPE (Bài 3) 
    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64; 
    int pipeHeight = 512;

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false; 

        Pipe(Image img) {
            this.img = img;
        }
    }

    Bird bird;
    int velocityX = -4; //Tốc độ ống nước di chuyển sang trái
    int velocityY = 0; //Tốc độ di chuyển lên/xuống của chim
    int gravity = 1; //Trọng lực kéo chim xuống

    ArrayList<Pipe> pipes;
    Timer gameLoop; //  (Bài 3)
    Timer placePipeTimer; //Bộ đếm thời gian sinh ra ống nước
    
    //CƠ CHẾ ĐIỂM & GAME OVER (Bài 4)
    boolean gameOver = false;
    double score = 0;

    public FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        //Tải hình ảnh
        backgroundImg = new ImageIcon("flappybirdbg.png").getImage();
        birdImg = new ImageIcon("flappybird.png").getImage();
        topPipeImg = new ImageIcon("toppipe.png").getImage();
        bottomPipeImg = new ImageIcon("bottompipe.png").getImage();

        //Khởi tạo chim và mảng chứa các ống nước
        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        //Timer tạo ống nước mới mỗi 1.5 giây (Bài 3)
        placePipeTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
        placePipeTimer.start();

        //Game Loop (Bài 3)
        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();
    }

    //Hàm tạo ống nước với độ dài/ngắn ngẫu nhiên 
    public void placePipes() {
        int randomPipeY = (int) (pipeY - pipeHeight / 4 - Math.random() * (pipeHeight / 2));
        int openingSpace = boardHeight / 4; // Khoảng trống để chim bay qua

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }

    // Hàm vẽ giao diện
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // Vẽ nền
        g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        // Vẽ chim
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
        // Vẽ ống nước
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        // Vẽ Điểm số và Game Over (Bài 4)
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 32));
        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf((int) score), 10, 35);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press Space or Enter to Restart", 10, 70);
        } else {
            g.drawString(String.valueOf((int) score), 10, 35);
        }
    }

    public void move() {
        // Vật lý của chim (Bài 2)
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0); 

        // Di chuyển ống nước (Bài 3)
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

            // Tính điểm (Bài 4)
            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score += 0.5; // Cộng 0.5 vì có 2 ống (trên và dưới) tạo thành 1 cặp
            }

            // Kiểm tra va chạm 
            if (collision(bird, pipe)) {
                gameOver = true;
            }
        }

        //Game Over nếu chim rơi xuống chạm đáy
        if (bird.y > boardHeight) {
            gameOver = true;
        }
    }

    // Hàm kiểm tra va chạm giữa 2 hình chữ nhật
    public boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width && 
               a.x + a.width > b.x && 
               a.y < b.y + b.height && 
               a.y + a.height > b.y;
    }

    // Hàm này chạy mỗi khung hình (do Timer gameLoop kích hoạt)
    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            placePipeTimer.stop();
            gameLoop.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // Ấn Space hoặc Enter
        if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
            // Hiệu ứng bay lên (Bài 2)
            velocityY = -9;

            // Tính năng Restart (Bài 4)
            if (gameOver) {
                bird.y = birdY;
                velocityY = 0;
                pipes.clear();
                score = 0;
                gameOver = false;
                gameLoop.start();
                placePipeTimer.start();
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

    // --- HÀM MAIN TẠO CỬA SỔ (Bài 1) ---
    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        frame.setSize(360, 640);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FlappyBird flappyBirdGame = new FlappyBird();
        frame.add(flappyBirdGame);
        frame.pack();
        flappyBirdGame.requestFocus(); /
        frame.setVisible(true);
    }
}