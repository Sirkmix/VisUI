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
    

    private static final int DEFAULT_MIN = 0;
    private static final int DEFAULT_MAX = 100;
    private static final int DEFAULT_INITIAL_VALUE = 0;
    private static final int DEFAULT_INCREMENT = 1;

    
    public SpinnerDataMenu(){

        type = "Spinner";

        setIntegerValueFactory( new SpinnerValueFactory.IntegerSpinnerValueFactory( DEFAULT_MIN , DEFAULT_MAX, DEFAULT_INITIAL_VALUE,DEFAULT_INCREMENT) );

        name.setMinWidth(DefaultDataMenu.NAME_WIDTH);

        HBox.setHgrow(userEntry, Priority.ALWAYS);

        name.getStyleClass().add("data-menu-label");
        userEntry.getStyleClass().add("data-menu-spinner");

        getChildren().addAll(name, userEntry);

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