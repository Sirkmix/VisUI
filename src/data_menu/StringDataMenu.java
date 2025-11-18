package data_menu;

import java.util.ArrayList;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

public class StringDataMenu extends DefaultDataMenu{

    private Label name = new Label();

    private TextField userEntry = new TextField();
    


    
    public StringDataMenu(){

        type = "String";


        setSpacing(10);
        setPadding(new Insets(5,10,2,10));

        name.setMinWidth(DefaultDataMenu.NAME_WIDTH);


        HBox.setHgrow(userEntry, Priority.ALWAYS);

        name.getStyleClass().add("data-menu-label");
        userEntry.getStyleClass().add("data-menu-textfield");

        getChildren().addAll(name, userEntry);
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