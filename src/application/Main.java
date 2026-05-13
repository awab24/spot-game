package application;

import javafx.application.*;

import javafx.scene.layout.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import java.util.Random;
import javafx.animation.PathTransition;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;
import javafx.animation.ParallelTransition;
import javafx.scene.control.Alert;
import javafx.scene.media.AudioClip;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;

public class Main extends Application{
	
	//variables
    private int score = 0;
    private int lives = 3;
    private int level = 1;
    private boolean gameOver = false;
    private int successfulHits = 0;
    private AudioClip hitSound;
    private AudioClip missSound;
    private AudioClip disappearSound;
    Random random = new Random();
    
	//Define game pane as a class variable
    Pane gamePane = new Pane();
    
    //Labels
    private Label scoreLabel =  new Label();
    private Label livesLabel =  new Label();
    private Label levelLabel=   new Label();
    private Timeline spotGenerator;
    
    //timeline
    private void startSpotGenerator() {
        spotGenerator = new Timeline(
            new KeyFrame(Duration.seconds(0.5), event -> createSpot())
        );

        spotGenerator.setCycleCount(Timeline.INDEFINITE);
        spotGenerator.play();
    }

    
    
    private void loadSounds() {

        try {
            hitSound = new AudioClip(
                getClass().getResource("/hit.mp3").toExternalForm()
            );

            missSound = new AudioClip(
                getClass().getResource("/miss.mp3").toExternalForm()
            );

            disappearSound = new AudioClip(
                getClass().getResource("/disappear.mp3").toExternalForm()
            );

        } catch (Exception e) {
            System.out.println("Sound files not found.");
        }
    }
    
    
    
    @Override
	public void start (Stage stage) {
    	
		//pane, set its size, and style
		BorderPane mainPane = new BorderPane();
		mainPane.setPrefSize(900, 600);
		mainPane.setStyle("-fx-background-color: lightgray;");
		
		//scene
		Scene scene = new Scene(mainPane);
		
		//Make the topbar
		HBox topBar = new HBox(30);
		//Insets is for spacing
		topBar.setPadding(new Insets(15));
		topBar.setStyle("-fx-background-color: #222;");
	
        scoreLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        livesLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        levelLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        
        topBar.getChildren().addAll(scoreLabel, livesLabel, levelLabel);
        
        
        gamePane.setPrefSize(900, 600);
        gamePane.setStyle("-fx-background-color: lightgray;");

        mainPane.setTop(topBar);
        mainPane.setCenter(gamePane);
        
        //wrong click detecction
        gamePane.setOnMouseClicked(event -> {

            if (event.getTarget() == gamePane) {

                score -= 15 * level;

                updateLabels();
            }
        });
        
        
        updateLabels();
        loadSounds();
        startSpotGenerator();//timeline

		//Stage
		stage.setTitle("Spot on game");
		stage.setScene(scene);
		stage.show();
	}

    
    private void updateLabels() {
        scoreLabel.setText("Score: " + score);
        livesLabel.setText("Lives: " + lives);
        levelLabel.setText("Level: " + level);
    }
    
    
    private void endGame() {
    	if (missSound != null) {
    	    missSound.play();
    	}
        gameOver = true;
        gamePane.getChildren().clear();
        if (spotGenerator != null) {
            spotGenerator.stop();
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Game Over!");
        alert.setContentText("Final Score: " + score + "\nLevel Reached: " + level);
        alert.show();
    }
    
    
    
    private double getAnimationDuration() {
        return Math.max(0.8, 3.0 - (level - 1) * 0.25);
    }
    private void createSpot() {
    	if (gameOver) return;
    	
    	  double startX = random.nextInt(840) + 30;
          double startY = random.nextInt(540) + 30;

          double endX = random.nextInt(840) + 30;
          double endY = random.nextInt(540) + 30;
          
        Spot spot = new Spot(startX, startY);
       
 
      
 

        Line path = new Line(startX, startY, endX, endY);

        PathTransition move = new PathTransition();
        move.setDuration(Duration.seconds(getAnimationDuration()));
        move.setPath(path);
        move.setNode(spot);
        
        ScaleTransition shrink = new ScaleTransition();
        shrink.setDuration(Duration.seconds(getAnimationDuration()));
        shrink.setNode(spot);
        shrink.setFromX(1);
        shrink.setFromY(1);
        shrink.setToX(0.25);
        shrink.setToY(0.25);

        ParallelTransition animation = new ParallelTransition(move, shrink);
        
         
        
        
        //remove spot and reduce lives if spot not clicked, handle game over event
        animation.setOnFinished(event -> {
        	
            if (gameOver) return;
            if (disappearSound != null) {
                disappearSound.play();
            }
            gamePane.getChildren().remove(spot);

            lives--;
            updateLabels();

            if (lives <= 0) {
                endGame();
            }  
        });
        
        

        spot.setOnMouseClicked(event -> {
        	
        	//to prevent the event from propagating to the pane handler
        	event.consume();
            animation.stop();

            if (hitSound != null) {
                hitSound.play();
            }
            score += 10 * level;
            successfulHits++;

            if (successfulHits % 10 == 0) {
                level++;

                if (lives < 7) {
                    lives++;
                }
            }

            updateLabels();
            gamePane.getChildren().remove(spot);
 
        });
        
        gamePane.getChildren().add(spot);
        animation.play();
    }
    
	public static void main (String[] args) {
		launch(args);
	}
}
