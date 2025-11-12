package data_menu;

import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Separator;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;

public class ColorDataMenu extends DefaultDataMenu{

    Label name = new Label();

    Label userEntryLabel = new Label();

    Label redLabel = new Label();
    Label greenLabel = new Label();
    Label blueLabel = new Label();
    TextField userEntryRed = new TextField();
    TextField userEntryGreen = new TextField();
    TextField userEntryBlue = new TextField();

    Separator separator = new Separator();

    Rectangle rectangle = new Rectangle();
    
    HBox hbox = new HBox();

    int nameWidth = 140;

    int textFieldHexWidth = 60;
    int textFieldColorWidth = 50;

    int textFieldHeight = 25;

    public ColorDataMenu(){

        type = "Color";

        pane.getChildren().add(hbox);
        hbox.setPadding(new Insets(5,10,2,10));
        hbox.setSpacing(10);
        hbox.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-background-radius: 0 0 0 0; -fx-border-radius: 0 0 0 0;");
        HBox.setHgrow(hbox, Priority.ALWAYS);

        pane.widthProperty().addListener((obs, oldVal, newVal) -> {
            hbox.setPrefWidth(pane.getWidth());
       });

        name.setMinWidth(nameWidth);
        hbox.getChildren().add(name);

        redLabel.setText("R");
        greenLabel.setText("G");
        blueLabel.setText("B");

        userEntryLabel.setMinWidth(textFieldHexWidth);

        setSize(userEntryRed, textFieldColorWidth, textFieldHeight);
        setSize(userEntryGreen, textFieldColorWidth, textFieldHeight);
        setSize(userEntryBlue, textFieldColorWidth, textFieldHeight);

        separator.setOrientation(Orientation.VERTICAL);

        rectangle.setWidth(textFieldHeight);
        rectangle.setHeight(textFieldHeight);

        // default color
        setColor( Color.rgb(255,0,255));
        setColorHexLabel();


        hbox.getChildren().add(rectangle);
        hbox.getChildren().add(userEntryLabel);
        hbox.getChildren().add(separator);
        hbox.getChildren().add(redLabel);
        hbox.getChildren().add(userEntryRed);
        hbox.getChildren().add(greenLabel);
        hbox.getChildren().add(userEntryGreen);
        hbox.getChildren().add(blueLabel);
        hbox.getChildren().add(userEntryBlue);



        userEntryRed.textProperty().addListener((observable, oldValue, newValue) -> {
            try{
                if (!newValue.matches("\\d*")) {
                    userEntryRed.setText(newValue.replaceAll("[^\\d]", ""));
                }
            }catch(Exception e){}

            testColorValue(userEntryRed);
            setColorHexLabel();
        });
        userEntryGreen.textProperty().addListener((observable, oldValue, newValue) -> {
            try{
                if (!newValue.matches("\\d*")) {
                    userEntryGreen.setText(newValue.replaceAll("[^\\d]", ""));
                }
            }catch(Exception e){}
            testColorValue(userEntryGreen);
            setColorHexLabel();
        });
        userEntryBlue.textProperty().addListener((observable, oldValue, newValue) -> {
            try{
                if (!newValue.matches("\\d*")) {
                    userEntryBlue.setText(newValue.replaceAll("[^\\d]", ""));
                }
            }catch(Exception e){}

            testColorValue(userEntryBlue);
            setColorHexLabel();
        });

        
    }

    public void setName(String s){
        name.setText(s);
    }

    public void setSize( TextField t , int w, int h){
        t.setMinWidth(w);
        t.setPrefWidth(w);
        t.setMaxWidth(w);

        t.setMinHeight(h);
        t.setPrefHeight(h);
        t.setMaxHeight(h);
    }

    public void setColor( Color c){
        setColorRectangle(c);

        userEntryRed.setText( String.valueOf((int) (255*c.getRed())) );
        userEntryGreen.setText( String.valueOf((int) (255*c.getGreen())) );
        userEntryBlue.setText( String.valueOf((int) (255*c.getBlue())) );
    }
    
    public void testColorValue( TextField t ){

        try {  
            Integer.parseInt( t.getText() );  
            if( Integer.parseInt( t.getText() ) < 0 ){
                t.setText("0");
            }
            if( Integer.parseInt( t.getText() ) > 255 ){
                t.setText("255");
            }
        } catch(NumberFormatException e){  
        }
    }

    public void setColorHexLabel(){
        String hex = "#";
        try { 
            hex = hex + ("00").substring(Integer.toHexString(Integer.parseInt(userEntryRed.getText())).length(),2) + Integer.toHexString(Integer.parseInt(userEntryRed.getText()));
        } catch(NumberFormatException e){  
            hex = hex + "00";
        }
        try { 
            hex = hex + ("00").substring(Integer.toHexString(Integer.parseInt(userEntryGreen.getText())).length(),2) + Integer.toHexString(Integer.parseInt(userEntryGreen.getText()));
        } catch(NumberFormatException e){  
            hex = hex + "00";
        }
        try { 
            hex = hex + ("00").substring(Integer.toHexString(Integer.parseInt(userEntryBlue.getText())).length(),2) + Integer.toHexString(Integer.parseInt(userEntryBlue.getText()));
        } catch(NumberFormatException e){  
            hex = hex + "00";
        }

        userEntryLabel.setText(hex);

        setColorRectangle( Color.valueOf(hex) );
    }

    public void setColorRectangle( Color c){
        rectangle.setFill(c);
        rectangle.setStrokeWidth(2);
        rectangle.setStroke(Color.rgb(0,0,0));
    }

    public Label getUserEntry(){
        return userEntryLabel;
    }

    public Color getColor(){
        Color color = Color.web(userEntryLabel.getText());
        return color;
    }
}
