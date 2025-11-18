package data_menu;

import java.util.ArrayList;

import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;


/* not fonctionnal */

public class DataMenuList {
    
    Pane pane;

    HBox hbox;

    VBox vbox;

    HBox headerHBox;
    TextField searchBar;

    VBox dataMenuVBox;
    ScrollPane scrollpane;

    private static ArrayList<DefaultDataMenu> dataMenuList = new  ArrayList<DefaultDataMenu>();

    public DataMenuList(){

        pane = new Pane();

        pane.getStylesheets().add(getClass().getResource("DataMenu.css").toExternalForm());

        pane.setUserData(this);

        hbox = new HBox();
        hbox.setId("DataMenuListBackground");
        HBox.setHgrow(hbox, Priority.ALWAYS);
        pane.getChildren().add(hbox);

        vbox = new VBox();
        vbox.setId("DataMenuListBackground");
        VBox.setVgrow(vbox, Priority.ALWAYS);
        vbox.setSpacing(5);
        hbox.getChildren().add(vbox);

        headerHBox = new HBox();
        headerHBox.setMinWidth(300);
        headerHBox.setId("headerHBox");
        searchBar = new TextField();
        searchBar.setPromptText("Search data menu...");
        headerHBox.getChildren().add(searchBar);
        vbox.getChildren().add(headerHBox);

        dataMenuVBox = new VBox();
        dataMenuVBox.setSpacing(4.0);
        ScrollPane scrollPane = new ScrollPane(dataMenuVBox);
        scrollPane.setFitToWidth(true);
        vbox.getChildren().add(dataMenuVBox);

    }

    public Pane asPane() {
        return pane ;
    }

    public void setSize( double w , double h){
        hbox.setMinWidth(w);
        hbox.setPrefWidth(w);
        hbox.setMaxWidth(w);

        vbox.setMinHeight(h);
        vbox.setPrefHeight(h);
        vbox.setMaxHeight(h);

        pane.setMinWidth(w);
        pane.setPrefWidth(w);
        pane.setMaxWidth(w);
    }

    public void addDataMenu( DefaultDataMenu d ){
        dataMenuList.add(d);
        dataMenuVBox.getChildren().add(d);
    }

    DefaultDataMenu getByUID( String uid ){
        DefaultDataMenu toReturn = null;

        for( int i = 0 ; i < dataMenuList.size() ; i++){

            if( dataMenuList.get(i).UID.equals(uid) ){
                return dataMenuList.get(i);
            }
            if( dataMenuList.get(i).type.equals("Group") ){
                toReturn = ((GroupDataMenu) dataMenuList.get(i)).getByUID(uid);
            }
        }
        return toReturn;
    }

    public void clear(){
        dataMenuList.clear();
        dataMenuVBox.getChildren().clear();
    }
}
