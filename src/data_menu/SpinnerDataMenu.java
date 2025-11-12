package data_menu;

import java.util.ArrayList;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;


public class SpinnerDataMenu extends DefaultDataMenu{

    Label name = new Label();

    Spinner userEntry = new Spinner();
    
    HBox hbox = new HBox();

    int nameWidth = 300;

    int titledPaneWidth = 200;
    int titledPaneHeight = 25;

    int defaultMin = 0;
    int defaultMax = 100;
    int defaultInitialValue = 0;
    int defaultIncrement = 1;

    
    public SpinnerDataMenu(){

        type = "Spinner";

        setIntegerValueFactory( new SpinnerValueFactory.IntegerSpinnerValueFactory( defaultMin , defaultMax, defaultInitialValue,defaultIncrement) );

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

        
        userEntry.setMinWidth(titledPaneWidth);
        HBox.setHgrow(userEntry, Priority.ALWAYS);

        userEntry.setMinHeight(titledPaneHeight);
        userEntry.setPrefHeight(titledPaneHeight);
        userEntry.setMaxHeight(titledPaneHeight);

        hbox.getChildren().add(userEntry);

    }

    public void setName(String s){
        name.setText(s);
    }

    public double getDoubleValue(){
        return Double.parseDouble( userEntry.getValue().toString() );
    }

    public int getIntValue(){
        return Integer.parseInt( userEntry.getValue().toString() );
    }

    public void setIntegerValueFactory( SpinnerValueFactory<Integer> valueFactory ) {
        userEntry.setValueFactory(valueFactory);
    }

    public void setDoubleValueFactory( SpinnerValueFactory<Double> valueFactory ) {
        userEntry.setValueFactory(valueFactory);
    }

    public Spinner getSpinner(){
        return userEntry;
    }

}