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
    
    
    public DropdownDataMenu(){

        type = "Dropdown";

        name.setMinWidth(DefaultDataMenu.NAME_WIDTH);

        HBox.setHgrow(userEntry, Priority.ALWAYS);

        name.getStyleClass().add("data-menu-label");
        userEntry.getStyleClass().add("data-menu-combobox");

        getChildren().addAll(name, userEntry);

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