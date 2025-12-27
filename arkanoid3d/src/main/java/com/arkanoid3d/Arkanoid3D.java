package com.arkanoid3d;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Point3D;
import javafx.scene.*;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Sphere;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Arkanoid 3D - A 3D clone of the classic Arkanoid game
 * Features 3D polygon graphics and speech synthesis
 */
public class Arkanoid3D extends Application {

    // Game dimensions
    private static final double GAME_WIDTH = 800;
    private static final double GAME_HEIGHT = 600;
    private static final double ARENA_WIDTH = 400;
    private static final double ARENA_HEIGHT = 300;
    private static final double ARENA_DEPTH = 500;

    // Game objects
    private Box paddle;
    private Sphere ball;
    private List<Brick> bricks;
    private Group root3D;
    private SubScene scene3D;

    // Ball physics
    private double ballVelX = 3;
    private double ballVelY = -4;
    private double ballVelZ = 2;
    private static final double BALL_SPEED = 5;
    private static final double BALL_RADIUS = 10;

    // Paddle properties
    private static final double PADDLE_WIDTH = 80;
    private static final double PADDLE_HEIGHT = 15;
    private static final double PADDLE_DEPTH = 40;
    private double paddleSpeed = 15;

    // Game state
    private int score = 0;
    private int lives = 3;
    private int level = 1;
    private boolean gameRunning = true;
    private boolean gamePaused = false;

    // Input state
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean upPressed = false;
    private boolean downPressed = false;

    // UI elements
    private Text scoreText;
    private Text livesText;
    private Text levelText;
    private Text messageText;

    // Speech synthesizer
    private SpeechSynthesizer speech;

    // Camera
    private PerspectiveCamera camera;

    // Random for effects
    private Random random = new Random();

    @Override
    public void start(Stage primaryStage) {
        // Initialize speech synthesizer
        speech = new SpeechSynthesizer();

        // Create root group for 3D content
        root3D = new Group();

        // Create camera
        camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-700);
        camera.setTranslateY(100);
        camera.setNearClip(0.1);
        camera.setFarClip(2000);
        camera.setFieldOfView(45);

        // Add rotation to camera for better view
        Rotate rotateX = new Rotate(-20, Rotate.X_AXIS);
        camera.getTransforms().add(rotateX);

        // Create 3D subscene
        scene3D = new SubScene(root3D, GAME_WIDTH, GAME_HEIGHT, true, SceneAntialiasing.BALANCED);
        scene3D.setFill(Color.rgb(10, 10, 30));
        scene3D.setCamera(camera);

        // Create game objects
        createArena();
        createPaddle();
        createBall();
        createBricks();
        addLighting();

        // Create 2D overlay for UI
        Group root2D = new Group();
        scoreText = createUIText("Score: 0", 20, 30);
        livesText = createUIText("Lives: 3", 20, 60);
        levelText = createUIText("Level: 1", 20, 90);
        messageText = createUIText("", GAME_WIDTH / 2 - 100, GAME_HEIGHT / 2);
        messageText.setFont(Font.font("Arial", 30));

        root2D.getChildren().addAll(scoreText, livesText, levelText, messageText);

        // Combine 3D and 2D
        Group mainRoot = new Group(scene3D, root2D);
        Scene scene = new Scene(mainRoot, GAME_WIDTH, GAME_HEIGHT);
        scene.setFill(Color.BLACK);

        // Input handling
        setupInput(scene);

        // Game loop
        AnimationTimer gameLoop = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                if (!gamePaused && gameRunning) {
                    updatePaddle();
                    updateBall();
                    checkCollisions();
                    updateUI();
                }

                lastUpdate = now;
            }
        };
        gameLoop.start();

        primaryStage.setTitle("Arkanoid 3D - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Welcome message
        speech.speak("Welcome to Arkanoid 3D! Press Space to start.");
        messageText.setText("Press SPACE to Start");
        gamePaused = true;
    }

    private Text createUIText(String text, double x, double y) {
        Text t = new Text(text);
        t.setFont(Font.font("Arial", 20));
        t.setFill(Color.WHITE);
        t.setX(x);
        t.setY(y);
        return t;
    }

    private void createArena() {
        PhongMaterial wallMaterial = new PhongMaterial();
        wallMaterial.setDiffuseColor(Color.rgb(30, 30, 80, 0.5));
        wallMaterial.setSpecularColor(Color.rgb(100, 100, 200));

        // Floor
        Box floor = new Box(ARENA_WIDTH, 5, ARENA_DEPTH);
        floor.setTranslateY(ARENA_HEIGHT / 2);
        floor.setMaterial(wallMaterial);

        // Ceiling
        Box ceiling = new Box(ARENA_WIDTH, 5, ARENA_DEPTH);
        ceiling.setTranslateY(-ARENA_HEIGHT / 2);
        ceiling.setMaterial(wallMaterial);

        // Left wall
        Box leftWall = new Box(5, ARENA_HEIGHT, ARENA_DEPTH);
        leftWall.setTranslateX(-ARENA_WIDTH / 2);
        leftWall.setMaterial(wallMaterial);

        // Right wall
        Box rightWall = new Box(5, ARENA_HEIGHT, ARENA_DEPTH);
        rightWall.setTranslateX(ARENA_WIDTH / 2);
        rightWall.setMaterial(wallMaterial);

        // Back wall
        Box backWall = new Box(ARENA_WIDTH, ARENA_HEIGHT, 5);
        backWall.setTranslateZ(ARENA_DEPTH / 2);
        PhongMaterial backMaterial = new PhongMaterial();
        backMaterial.setDiffuseColor(Color.rgb(20, 20, 50, 0.3));
        backWall.setMaterial(backMaterial);

        root3D.getChildren().addAll(floor, ceiling, leftWall, rightWall, backWall);
    }

    private void createPaddle() {
        paddle = new Box(PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_DEPTH);
        paddle.setTranslateY(ARENA_HEIGHT / 2 - 30);
        paddle.setTranslateZ(-ARENA_DEPTH / 2 + 50);

        PhongMaterial paddleMaterial = new PhongMaterial();
        paddleMaterial.setDiffuseColor(Color.DODGERBLUE);
        paddleMaterial.setSpecularColor(Color.WHITE);
        paddleMaterial.setSpecularPower(30);
        paddle.setMaterial(paddleMaterial);

        root3D.getChildren().add(paddle);
    }

    private void createBall() {
        ball = new Sphere(BALL_RADIUS);
        resetBallPosition();

        PhongMaterial ballMaterial = new PhongMaterial();
        ballMaterial.setDiffuseColor(Color.WHITE);
        ballMaterial.setSpecularColor(Color.LIGHTYELLOW);
        ballMaterial.setSpecularPower(50);
        ball.setMaterial(ballMaterial);

        root3D.getChildren().add(ball);
    }

    private void resetBallPosition() {
        ball.setTranslateX(0);
        ball.setTranslateY(ARENA_HEIGHT / 2 - 60);
        ball.setTranslateZ(-ARENA_DEPTH / 2 + 100);

        // Random initial direction
        double angle = random.nextDouble() * Math.PI / 2 - Math.PI / 4;
        ballVelX = BALL_SPEED * Math.sin(angle);
        ballVelY = -BALL_SPEED * 0.8;
        ballVelZ = BALL_SPEED * Math.cos(angle) * 0.5;
    }

    private void createBricks() {
        bricks = new ArrayList<>();

        int rows = 4 + level;
        int cols = 8;
        int layers = 2 + (level / 2);

        double brickWidth = 40;
        double brickHeight = 15;
        double brickDepth = 25;
        double spacing = 5;

        double startX = -((cols - 1) * (brickWidth + spacing)) / 2;
        double startY = -ARENA_HEIGHT / 2 + 50;
        double startZ = ARENA_DEPTH / 2 - 100;

        Color[] colors = {
            Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN,
            Color.CYAN, Color.BLUE, Color.PURPLE, Color.MAGENTA
        };

        for (int layer = 0; layer < layers; layer++) {
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    double x = startX + col * (brickWidth + spacing);
                    double y = startY + row * (brickHeight + spacing);
                    double z = startZ - layer * (brickDepth + spacing);

                    Color color = colors[(row + layer) % colors.length];
                    int hitPoints = (layers - layer); // Deeper bricks are harder

                    Brick brick = new Brick(x, y, z, brickWidth, brickHeight, brickDepth, color, hitPoints);
                    bricks.add(brick);
                    root3D.getChildren().add(brick.getBox());
                }
            }
        }
    }

    private void addLighting() {
        // Ambient light
        AmbientLight ambient = new AmbientLight(Color.rgb(50, 50, 70));
        root3D.getChildren().add(ambient);

        // Point light above the arena
        PointLight pointLight = new PointLight(Color.WHITE);
        pointLight.setTranslateY(-200);
        pointLight.setTranslateZ(-100);
        root3D.getChildren().add(pointLight);

        // Secondary light for depth
        PointLight secondaryLight = new PointLight(Color.rgb(100, 100, 255));
        secondaryLight.setTranslateY(100);
        secondaryLight.setTranslateZ(-300);
        root3D.getChildren().add(secondaryLight);
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            if (code == KeyCode.LEFT || code == KeyCode.A) leftPressed = true;
            if (code == KeyCode.RIGHT || code == KeyCode.D) rightPressed = true;
            if (code == KeyCode.UP || code == KeyCode.W) upPressed = true;
            if (code == KeyCode.DOWN || code == KeyCode.S) downPressed = true;
            if (code == KeyCode.SPACE) {
                if (!gameRunning) {
                    restartGame();
                } else {
                    gamePaused = !gamePaused;
                    if (gamePaused) {
                        messageText.setText("PAUSED");
                        speech.speak("Game paused");
                    } else {
                        messageText.setText("");
                        speech.speak("Game resumed");
                    }
                }
            }
            if (code == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        scene.setOnKeyReleased(event -> {
            KeyCode code = event.getCode();
            if (code == KeyCode.LEFT || code == KeyCode.A) leftPressed = false;
            if (code == KeyCode.RIGHT || code == KeyCode.D) rightPressed = false;
            if (code == KeyCode.UP || code == KeyCode.W) upPressed = false;
            if (code == KeyCode.DOWN || code == KeyCode.S) downPressed = false;
        });
    }

    private void updatePaddle() {
        double x = paddle.getTranslateX();
        double z = paddle.getTranslateZ();

        if (leftPressed && x > -ARENA_WIDTH / 2 + PADDLE_WIDTH / 2 + 10) {
            paddle.setTranslateX(x - paddleSpeed);
        }
        if (rightPressed && x < ARENA_WIDTH / 2 - PADDLE_WIDTH / 2 - 10) {
            paddle.setTranslateX(x + paddleSpeed);
        }
        if (upPressed && z < ARENA_DEPTH / 2 - PADDLE_DEPTH - 10) {
            paddle.setTranslateZ(z + paddleSpeed * 0.5);
        }
        if (downPressed && z > -ARENA_DEPTH / 2 + PADDLE_DEPTH + 10) {
            paddle.setTranslateZ(z - paddleSpeed * 0.5);
        }
    }

    private void updateBall() {
        double x = ball.getTranslateX() + ballVelX;
        double y = ball.getTranslateY() + ballVelY;
        double z = ball.getTranslateZ() + ballVelZ;

        // Wall collisions
        if (x <= -ARENA_WIDTH / 2 + BALL_RADIUS || x >= ARENA_WIDTH / 2 - BALL_RADIUS) {
            ballVelX = -ballVelX;
            x = Math.max(-ARENA_WIDTH / 2 + BALL_RADIUS, Math.min(x, ARENA_WIDTH / 2 - BALL_RADIUS));
        }

        if (y <= -ARENA_HEIGHT / 2 + BALL_RADIUS) {
            ballVelY = -ballVelY;
            y = -ARENA_HEIGHT / 2 + BALL_RADIUS;
        }

        // Back wall collision
        if (z >= ARENA_DEPTH / 2 - BALL_RADIUS) {
            ballVelZ = -ballVelZ;
            z = ARENA_DEPTH / 2 - BALL_RADIUS;
        }

        // Ball went past paddle (lost life)
        if (z <= -ARENA_DEPTH / 2) {
            loseLife();
            return;
        }

        ball.setTranslateX(x);
        ball.setTranslateY(y);
        ball.setTranslateZ(z);
    }

    private void checkCollisions() {
        // Paddle collision
        if (checkPaddleCollision()) {
            // Calculate bounce angle based on where ball hit paddle
            double hitX = (ball.getTranslateX() - paddle.getTranslateX()) / (PADDLE_WIDTH / 2);
            double hitZ = (ball.getTranslateZ() - paddle.getTranslateZ()) / (PADDLE_DEPTH / 2);

            ballVelX = BALL_SPEED * hitX * 0.8;
            ballVelY = -Math.abs(ballVelY);
            ballVelZ = BALL_SPEED * (0.3 + Math.abs(hitZ) * 0.5);

            // Normalize velocity
            double speed = Math.sqrt(ballVelX * ballVelX + ballVelY * ballVelY + ballVelZ * ballVelZ);
            double targetSpeed = BALL_SPEED + level * 0.5;
            ballVelX = ballVelX / speed * targetSpeed;
            ballVelY = ballVelY / speed * targetSpeed;
            ballVelZ = ballVelZ / speed * targetSpeed;
        }

        // Brick collisions
        Iterator<Brick> iterator = bricks.iterator();
        while (iterator.hasNext()) {
            Brick brick = iterator.next();
            if (checkBrickCollision(brick)) {
                brick.hit();
                if (brick.isDestroyed()) {
                    root3D.getChildren().remove(brick.getBox());
                    iterator.remove();
                    score += 10 * brick.getOriginalHitPoints();
                    speech.speak(getRandomHitPhrase());
                } else {
                    score += 5;
                }

                // Bounce ball
                reflectOffBrick(brick);
                break; // Only one collision per frame
            }
        }

        // Check for level complete
        if (bricks.isEmpty()) {
            levelComplete();
        }
    }

    private boolean checkPaddleCollision() {
        double bx = ball.getTranslateX();
        double by = ball.getTranslateY();
        double bz = ball.getTranslateZ();

        double px = paddle.getTranslateX();
        double py = paddle.getTranslateY();
        double pz = paddle.getTranslateZ();

        return Math.abs(bx - px) < PADDLE_WIDTH / 2 + BALL_RADIUS &&
               Math.abs(by - py) < PADDLE_HEIGHT / 2 + BALL_RADIUS &&
               Math.abs(bz - pz) < PADDLE_DEPTH / 2 + BALL_RADIUS &&
               ballVelY > 0;
    }

    private boolean checkBrickCollision(Brick brick) {
        double bx = ball.getTranslateX();
        double by = ball.getTranslateY();
        double bz = ball.getTranslateZ();

        Box box = brick.getBox();
        double px = box.getTranslateX();
        double py = box.getTranslateY();
        double pz = box.getTranslateZ();

        double hw = box.getWidth() / 2;
        double hh = box.getHeight() / 2;
        double hd = box.getDepth() / 2;

        return Math.abs(bx - px) < hw + BALL_RADIUS &&
               Math.abs(by - py) < hh + BALL_RADIUS &&
               Math.abs(bz - pz) < hd + BALL_RADIUS;
    }

    private void reflectOffBrick(Brick brick) {
        Box box = brick.getBox();
        double bx = ball.getTranslateX();
        double by = ball.getTranslateY();
        double bz = ball.getTranslateZ();

        double px = box.getTranslateX();
        double py = box.getTranslateY();
        double pz = box.getTranslateZ();

        double hw = box.getWidth() / 2;
        double hh = box.getHeight() / 2;
        double hd = box.getDepth() / 2;

        // Determine which face was hit
        double overlapX = hw + BALL_RADIUS - Math.abs(bx - px);
        double overlapY = hh + BALL_RADIUS - Math.abs(by - py);
        double overlapZ = hd + BALL_RADIUS - Math.abs(bz - pz);

        if (overlapX < overlapY && overlapX < overlapZ) {
            ballVelX = -ballVelX;
        } else if (overlapY < overlapZ) {
            ballVelY = -ballVelY;
        } else {
            ballVelZ = -ballVelZ;
        }
    }

    private String getRandomHitPhrase() {
        String[] phrases = {
            "Nice!", "Great shot!", "Boom!", "Excellent!",
            "Destroyed!", "Gone!", "Smashed!", "Perfect!"
        };
        return phrases[random.nextInt(phrases.length)];
    }

    private void loseLife() {
        lives--;
        if (lives <= 0) {
            gameOver();
        } else {
            speech.speak("Ouch! " + lives + " lives remaining.");
            resetBallPosition();
            gamePaused = true;
            messageText.setText("Press SPACE to continue\nLives: " + lives);
        }
    }

    private void gameOver() {
        gameRunning = false;
        speech.speak("Game Over! Your score is " + score + " points.");
        messageText.setText("GAME OVER\nScore: " + score + "\nPress SPACE to restart");
    }

    private void levelComplete() {
        level++;
        speech.speak("Level complete! Starting level " + level);
        messageText.setText("Level " + (level - 1) + " Complete!\nPress SPACE for Level " + level);
        gamePaused = true;

        // Create new bricks for next level
        createBricks();
        resetBallPosition();

        // Increase difficulty
        paddleSpeed = Math.max(8, paddleSpeed - 0.5);
    }

    private void restartGame() {
        // Clear existing bricks
        for (Brick brick : bricks) {
            root3D.getChildren().remove(brick.getBox());
        }
        bricks.clear();

        // Reset game state
        score = 0;
        lives = 3;
        level = 1;
        paddleSpeed = 15;
        gameRunning = true;
        gamePaused = false;
        messageText.setText("");

        // Recreate game objects
        createBricks();
        resetBallPosition();
        paddle.setTranslateX(0);
        paddle.setTranslateZ(-ARENA_DEPTH / 2 + 50);

        speech.speak("New game started! Good luck!");
    }

    private void updateUI() {
        scoreText.setText("Score: " + score);
        livesText.setText("Lives: " + lives);
        levelText.setText("Level: " + level);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
