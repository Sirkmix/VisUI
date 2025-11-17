package data_menu;

import java.util.ArrayList;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

public class StringDataMenu extends DefaultDataMenu{

    Label name = new Label();

    TextField userEntry = new TextField();
    
    HBox hbox = new HBox();

    int nameWidth = 300;

    int textFieldWidth = 200;
    int textFieldHeight = 25;


    TextFlow textFlow = new TextFlow();
    TextField hiddenInput = new TextField();

    
    public StringDataMenu(){

        type = "String";

        //pane.getChildren().add(hbox);
        hbox.setPadding(new Insets(5,10,2,10));
        hbox.setSpacing(10);
        hbox.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-background-radius: 0 0 0 0; -fx-border-radius: 0 0 0 0;");
        HBox.setHgrow(hbox, Priority.ALWAYS);

        pane.widthProperty().addListener((obs, oldVal, newVal) -> {
            hbox.setPrefWidth(pane.getWidth());
       });

        name.setMinWidth(nameWidth);
        hbox.getChildren().add(name);
        

        userEntry.setMinWidth(textFieldWidth);
        userEntry.setPrefWidth(textFieldWidth);
        HBox.setHgrow(userEntry, Priority.ALWAYS);

        userEntry.setMinHeight(textFieldHeight);
        userEntry.setPrefHeight(textFieldHeight);
        userEntry.setMaxHeight(textFieldHeight);

        hbox.getChildren().add(userEntry);
    }

    public void setName(String s){
        name.setText(s);
    }

    public String getString(){
        return userEntry.getText();
    }
    public void setString(String s){
        userEntry.setText(s);
    }

    public TextField getUserEntry(){
        return userEntry;
    }

}