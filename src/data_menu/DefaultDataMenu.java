package data_menu;

import Model.Debug;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;

public class DefaultDataMenu extends HBox {

    protected String type = "null";

    protected String UID = "none";

    protected boolean OK = true;


    public static final int INDENT = 10;
    protected static final int MIN_HEIGHT = 35;


    protected static final int NAME_WIDTH = 300;


    public DefaultDataMenu(){
        getStyleClass().add("data-menu");
        setMinHeight(MIN_HEIGHT);

        setPadding(new Insets(5,10,5,10));

        setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(this, Priority.ALWAYS);

        setFillHeight(true);
    }



    public String getType() { return type; }
    public String getUID() { return UID; }
    public void setUID(String id) { UID = id; }
    public boolean isOK() { return OK; }
    
}
