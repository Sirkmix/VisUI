package data_menu;

import java.util.ArrayList;

import Model.Debug;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Separator;
import javafx.scene.control.TitledPane;


public class GroupDataMenu extends DefaultDataMenu{

    VBox vbox;

    TitledPane titledPane;

    ArrayList<DefaultDataMenu> dataMenuList = new ArrayList<DefaultDataMenu>();
    
    public GroupDataMenu(){

        type = "Group";

        vbox = new VBox();

        titledPane = new TitledPane("",vbox);
        titledPane.setExpanded(false);
        getChildren().add(titledPane);

        titledPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            Region title = (Region) titledPane.lookup(".title");
            if (title != null) {
                title.setMinHeight(DefaultDataMenu.MIN_HEIGHT);
                title.setPrefHeight(DefaultDataMenu.MIN_HEIGHT);
            }
        });


        vbox.setPadding(new Insets(5,5,5,5));

        getStyleClass().add("child-data-menu");
        titledPane.getStyleClass().add("data-menu-titledpane");

        vbox.setSpacing(2);

        titledPane.setMaxWidth(Double.MAX_VALUE);
        titledPane.setPrefWidth(Region.USE_COMPUTED_SIZE);
        HBox.setHgrow(titledPane, Priority.ALWAYS);

        vbox.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(vbox, Priority.ALWAYS);
    }

    public void addDataMenu( DefaultDataMenu dataMenu){
        
        dataMenuList.add(dataMenu);
        dataMenu.getStyleClass().add("child-data-menu");

        if( dataMenuList.size() > 1 ){
            Separator separator = new Separator();
            separator.prefWidthProperty().bind(vbox.widthProperty());
            separator.setOrientation(Orientation.HORIZONTAL);
            separator.setPadding(new Insets(0,0,5,0));
            separator.getStyleClass().add("data-menu-separator");

            vbox.getChildren().add(separator);
        }

        vbox.getChildren().add(dataMenu);
    }

    public void removeLastDataMenu(){
        dataMenuList.removeLast();
        vbox.getChildren().removeLast();
        vbox.getChildren().removeLast();
    }

    public void setName(String n){
        titledPane.setText(n);
    }

    public ArrayList<DefaultDataMenu> getDataMenuList(){
        return dataMenuList;
    }

    public DefaultDataMenu getByUID(String id){

        DefaultDataMenu toReturn;

        for( int i = 0 ; i < dataMenuList.size() ; i++){
            
            if( id.equals( dataMenuList.get(i).getUID() ) ){
                return dataMenuList.get(i);
            }

            if( dataMenuList.get(i).getType() == "Group" ){
                toReturn = ((GroupDataMenu) dataMenuList.get(i)).getByUID(id);
                if( toReturn != null ){
                    return toReturn;
                }
            }

        }

        return null;
    }

}

