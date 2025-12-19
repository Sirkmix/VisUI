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

    Rectangle colorPreviewRectangle = new Rectangle();
    

    private static final int NAME_WIDTH = 140;

    private static final int HEX_TEXTFIELD_WIDTH = 60;
    private static final int COLOR_TEXTFIELD_WIDTH = 50;

    private static final int COLOR_PREVIEW_SIZE = 25;


    public ColorDataMenu(){

        type = "Color";


        name.setMinWidth(NAME_WIDTH);
        name.getStyleClass().add("data-menu-label");


        redLabel.setText("R");
        greenLabel.setText("G");
        blueLabel.setText("B");

        redLabel.getStyleClass().add("data-menu-label");
        greenLabel.getStyleClass().add("data-menu-label");
        blueLabel.getStyleClass().add("data-menu-label");


        userEntryLabel.setMinWidth(HEX_TEXTFIELD_WIDTH);
        userEntryLabel.getStyleClass().add("data-menu-label");

        setSize(userEntryRed, COLOR_TEXTFIELD_WIDTH);
        setSize(userEntryGreen, COLOR_TEXTFIELD_WIDTH);
        setSize(userEntryBlue, COLOR_TEXTFIELD_WIDTH);

        userEntryRed.getStyleClass().add("data-menu-textfield");
        userEntryGreen.getStyleClass().add("data-menu-textfield");
        userEntryBlue.getStyleClass().add("data-menu-textfield");

        separator.setOrientation(Orientation.VERTICAL);
        separator.getStyleClass().add("data-menu-separator");

        colorPreviewRectangle.setWidth(COLOR_PREVIEW_SIZE);
        colorPreviewRectangle.setHeight(COLOR_PREVIEW_SIZE);

        // default color
        setColor( Color.rgb(255,255,255));
        setColorHexLabel();


        getChildren().add(name);
        getChildren().add(colorPreviewRectangle);
        getChildren().add(userEntryLabel);
        getChildren().add(separator);
        getChildren().add(redLabel);
        getChildren().add(userEntryRed);
        getChildren().add(greenLabel);
        getChildren().add(userEntryGreen);
        getChildren().add(blueLabel);
        getChildren().add(userEntryBlue);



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

    public void setSize( TextField t , int w){
        t.setMinWidth(w);
        t.setPrefWidth(w);
        t.setMaxWidth(w);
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
        colorPreviewRectangle.setFill(c);
        colorPreviewRectangle.setStrokeWidth(2);
        colorPreviewRectangle.setStroke(Color.rgb(0,0,0));
    }

    public Label getUserEntry(){
        return userEntryLabel;
    }

    public Color getColor(){
        Color color = Color.web(userEntryLabel.getText());
        return color;
    }
}
