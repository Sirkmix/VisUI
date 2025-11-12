package data_menu;

import java.util.ArrayList;

import Model.Debug;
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
        pane.getChildren().add(titledPane);


        vbox.setPadding(new Insets(2,0,2,0));
        pane.widthProperty().addListener((obs, oldVal, newVal) -> {

            vbox.setMaxWidth(pane.getWidth() - 2*DefaultDataMenu.border);
            titledPane.setMaxWidth(pane.getWidth() - 2*DefaultDataMenu.border);


            for( int i = 0 ; i < dataMenuList.size() ; i++){

                dataMenuList.get(i).setWidth(pane.getWidth() - 2*DefaultDataMenu.border );
            }

       });


        vbox.setSpacing(2);
        

        pane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-background-radius: 0 0 0 0; -fx-border-radius: 0 0 0 0;");

    }

    public void addDataMenu( DefaultDataMenu dataMenu){

        
        dataMenuList.add(dataMenu);

        if( dataMenuList.size() > 1 ){
            Separator separator = new Separator();
            separator.prefWidthProperty().bind(vbox.widthProperty());
            separator.setOrientation(Orientation.HORIZONTAL);
            vbox.getChildren().add(separator);
        }

        

        vbox.getChildren().add(dataMenu.asPane().getChildren().get(0));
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

    @Override
    public void setWidth(double w) {
        super.setWidth(w); 

        
        vbox.setPrefWidth( w - 2*DefaultDataMenu.border );
        vbox.setMinWidth( w - 2*DefaultDataMenu.border );
        vbox.setMaxWidth( w - 2*DefaultDataMenu.border );

        titledPane.setPrefWidth( w );
        titledPane.setMinWidth( w );
        titledPane.setMaxWidth( w );
        

        // Ppropagate to other datamenu
        for (DefaultDataMenu dm : dataMenuList) {
            dm.setWidth( w - 2*DefaultDataMenu.border );
        }
    }

}

