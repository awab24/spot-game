package application;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;

public class Spot extends Circle {

    public Spot(double x, double y) {
        super(30);

        setCenterX(x);
        setCenterY(y);
        //try to put the image, if it is not there, then just fill it with red
        try {
            Image image = new Image(getClass().getResourceAsStream("/red_spot.png"));
            setFill(new ImagePattern(image));
        } catch (Exception e) {
            setFill(Color.RED);
        }
        setStroke(Color.BLACK);
        setStrokeWidth(2);
    }
}