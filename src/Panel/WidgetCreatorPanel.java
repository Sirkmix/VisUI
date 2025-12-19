package Panel;
import java.io.IOException;
import java.util.Random;

import Model.Debug;
import Model.Model;
import Model.Selector;
import Panel.side_bar.SideBar;
import Widgets.Widget;
import data_menu.DataMenuList;
import data_menu.DefaultDataMenu;
import data_menu.GroupDataMenu;
import Widgets.ChartWidget;
import Widgets.BarChartWidget;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ToggleButton;




public class WidgetCreatorPanel extends Pane {

    private boolean isNewWidget;

    @FXML
    private SplitPane root;

    @FXML
    private Button applyButton;

    @FXML
    private Label configureWidgetTypeLabel;
    @FXML
    private Label previewLabel;


    @FXML
    private VBox mainVBox;
    @FXML
    private VBox dataMenuVBox;

    @FXML
    private VBox previewVBox;
    @FXML
    private HBox buttonHBox;





    public WidgetCreatorPanel() {
        this(true);
    }


    public WidgetCreatorPanel( boolean reset ) {

        isNewWidget = reset;

        this.setVisible(true);

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("WidgetCreatorPanel.fxml"));
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }

        root.setId("WidgetCreatorPanel");

        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
        });
       
        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
        });


        Model.setWidgetCreatorPanel(this);

        if( isNewWidget ){
                Model.resetWidgetToView();
        }


        mainVBox.getStyleClass().add("sideBarVBox");
        dataMenuVBox.getStyleClass().add("sideBarVBox");
        root.setPadding(new Insets(SideBar.MAIN_VBOX_PADDING));

        mainVBox.setPadding(new Insets(2*SideBar.MAIN_VBOX_PADDING));
        dataMenuVBox.setPadding(new Insets(2*SideBar.MAIN_VBOX_PADDING));
        dataMenuVBox.setFillWidth(true);

        buttonHBox.getStyleClass().add("transparentBox");


        configureWidgetTypeLabel.getStyleClass().add("hugeLabel");
        previewLabel.getStyleClass().add("bigLabel");


        applyButton.getStyleClass().add("importantButton");
        


        Model.getWidgetToView().setWidget(Selector.getSelectionCell());

        

        Model.getWidgetToView().setDataMenu();

        Model.getWidgetToView().setPreviewMode(true);



        previewVBox.setFillWidth(false);

        Node widgetNode = Model.getWidgetToView().asPane();
        VBox.setVgrow(widgetNode, Priority.NEVER);
        if(widgetNode instanceof Region region){
            region.setMaxWidth(Region.USE_PREF_SIZE);
        }

        previewVBox.getChildren().clear(); 
        previewVBox.getChildren().add(Model.getWidgetToView().asPane());


        configureWidgetTypeLabel.setText( "Configure");

        applyButton.setOnAction(value ->  {
                addPreviewToGrid();
            });



    }

    public void setSize(){
        //System.out.println("si tu me voit, c'est qu'il faut venir résoudre un bug de redimensionnement de la fenetre (quand on config un widget), je suis dans WidgetCreatorPanel ligne 151");

        
        // A CHANGER   !!!!!!!

        /* 
        for (var datamenu : dataMenuVBox.getChildren()) {

            if (datamenu instanceof Pane pane) {

                Object userData = pane.getUserData();
                
                

                if (userData instanceof GroupDataMenu) {
                    ((GroupDataMenu)userData).setWidth( dataMenuVBox.getWidth() - 2*DefaultDataMenu.INDENT );
                }else{

                    DefaultDataMenu menu = (DefaultDataMenu) datamenu.getUserData();
                    menu.setWidth( dataMenuVBox.getWidth() - 2*DefaultDataMenu.INDENT );
                }
            }
        }*/
        
    }

    public void setPreviewSize( int[] size){
        Model.getWidgetToView().setWidget(size);
    }

    
    public SplitPane asSplitPane() {
        return root;
    }


    public void resetDataMenu(){
        dataMenuVBox.getChildren().clear();
        Model.resetDataMenuList();
    }

    public void addDataMenu( DefaultDataMenu d){
        dataMenuVBox.getChildren().add( d );
        Model.addToDataMenuList(d);
    }

    public VBox getWidgetVBox(){
        return mainVBox;
    }


    public void setWidgetTypeToConfigure( Class<? extends Widget> type ){

        System.out.println( type );
        if( Model.getWidgetToView().getClass() != type ){

            Model.changeWidgetType(type);

            Model.getWidgetToView().setPreviewMode(true);
            Model.getWidgetToView().setWidget(Selector.getSelectionCell());

            previewVBox.getChildren().clear(); 
            previewVBox.getChildren().add(Model.getWidgetToView().asPane());

            configureWidgetTypeLabel.setText( "Configure " + Model.getWidgetToView().getClass().getSimpleName() );

            Model.getWidgetToView().setDataMenu();

            setSize();
        }
    }

    public void addPreviewToGrid(){
        Model.getWidgetToView().setPreviewMode(false);
        Model.getWidgetToView().setWidget(Model.getWidgetToView().getDimension());

        //Model.getWidgetToView().showInfo(); // for debug


        if( isNewWidget ){
            Model.addWidget(Model.getWidgetToView());
        }else{
            Model.changeWidget();
        }
        
        Model.getVisUIController().setMode(Model.Mode.Home);
    }


}