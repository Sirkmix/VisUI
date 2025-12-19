package data_menu;

import java.util.ArrayList;

import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;


public class DataMenuList extends VBox {
    

    HBox headerHBox;
    TextField searchBar;

    VBox dataMenuVBox;
    ScrollPane scrollPane;

    private ArrayList<DefaultDataMenu> dataMenuList = new  ArrayList<DefaultDataMenu>();

    public DataMenuList(){

        headerHBox = new HBox();
        headerHBox.setMinWidth(300);
        headerHBox.setId("headerHBox");
        searchBar = new TextField();
        searchBar.setPromptText("Search data menu...");
        searchBar.getStyleClass().add("data-menu-textfield");
        headerHBox.getChildren().add(searchBar);
        getChildren().add(headerHBox);

        dataMenuVBox = new VBox();
        dataMenuVBox.setSpacing(4.0);
        scrollPane = new ScrollPane(dataMenuVBox);
        scrollPane.setFitToWidth(true);
        getChildren().add(scrollPane);

    }


    public void addDataMenu( DefaultDataMenu d ){
        dataMenuList.add(d);
        dataMenuVBox.getChildren().add(d);
    }

    DefaultDataMenu getByUID(String uid) {
        for (DefaultDataMenu dm : dataMenuList) {
    
            if (dm.getUID().equals(uid)) {
                return dm;
            }
    
            if (dm.getType().equals("Group")) {
                DefaultDataMenu found = ((GroupDataMenu) dm).getByUID(uid);
                if (found != null) return found;
            }
        }
        return null;
    }

    public void removeDataMenu(DefaultDataMenu d) {
        dataMenuList.remove(d);
        dataMenuVBox.getChildren().remove(d);
    }

    public void clear(){
        dataMenuList.clear();
        dataMenuVBox.getChildren().clear();
    }
}
