package data_menu;

import Model.Debug;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class DefaultDataMenu {

    public static int border = 10;

    String type = "null";

    String UID = "none";

    boolean OK = true;

    int minHeight = 35;

    Pane pane;


    public DefaultDataMenu(){

        pane = new Pane();

        //pane.getStylesheets().add(getClass().getResource("DataMenu.css").toExternalForm());

        pane.setStyle("-fx-background-color: #ff0000; -fx-border-color: #000000; -fx-background-radius: 0 0 0 0; -fx-border-radius: 0 0 0 0;");

        //pane.getStyleClass().add("paneDataMenu");

        pane.setUserData(this);

        pane.setMinHeight(minHeight);

    }


    public Pane asPane() {
        return pane ;
    }

    public void setWidth( double w){
        pane.setMinWidth(w);
        pane.setPrefWidth(w);
        pane.setMaxWidth(w);
    }

    public DefaultDataMenu asDataMenu(){
        return this;
    }

    public String getType(){
        return type;
    }

    public String getUID(){
        return UID;
    }

    public void setUID(String id){
        UID = id;
    }

    public boolean isOK(){
        return OK;
    }
    
}
