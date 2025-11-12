package data_menu;

import java.util.ArrayList;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class DropdownDataMenu extends DefaultDataMenu{

    Label name = new Label();

    ComboBox userEntry = new ComboBox();
    
    HBox hbox = new HBox();

    int nameWidth = 300;

    int dropdownWidth = 200;
    int dropdownHeight = 30;
    int dropdownMaxHeight = 150;

    
    public DropdownDataMenu(){

        type = "Dropdown";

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

        userEntry.setMinWidth(dropdownWidth);
        HBox.setHgrow(userEntry, Priority.ALWAYS);

        userEntry.setMinHeight(dropdownHeight);
        userEntry.setPrefHeight(dropdownHeight);
        userEntry.setMaxHeight(dropdownMaxHeight);
        

        hbox.getChildren().add(userEntry);

    }

    public void setName(String s){
        name.setText(s);
    }

    public String getString(){
        return (String) userEntry.getValue();
    }

    public void addItem(String i){
        userEntry.getItems().add(i);
        userEntry.getSelectionModel().selectFirst();
    }

    public void clear(){
        userEntry.getItems().clear();
    }

    public ComboBox getUserEntry(){
        return userEntry;
    }

}