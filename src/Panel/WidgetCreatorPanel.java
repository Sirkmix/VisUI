package Panel;
import java.io.IOException;
import java.util.Random;

import Model.Debug;
import Model.Model;
import Model.Selector;
import Widgets.Widget;
import data_menu.DataMenuList;
import data_menu.DefaultDataMenu;
import data_menu.GroupDataMenu;
import Widgets.ChartWidget;
import Widgets.BarChartWidget;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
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

    private boolean isnewWidget;


    @FXML
    private Pane root;
    @FXML
    private AnchorPane MainAnchor;
    @FXML
    private ScrollPane MainScrollPane;
    @FXML
    private HBox MainHBox;
    @FXML
    private VBox CentralVBox;
    @FXML
    private Button ApplyButton;
    @FXML
    private Label ConfigureWidgetTypeLabel;

    @FXML
    private VBox LeftSubVBox;

    @FXML
    private HBox DataMenuHBox;

    @FXML
    private VBox DataMenuVBox;
    @FXML
    private VBox DataMenuBorder;


    @FXML
    private ToggleButton ChartWidgetButton;
    @FXML
    private ToggleButton BarChartWidgetButton;


    public WidgetCreatorPanel() {
        this(true);
    }


    public WidgetCreatorPanel( boolean reset ) {

        isnewWidget = reset;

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

       DataMenuBorder.widthProperty().addListener((obs, oldVal, newVal) -> {
        setSize();
        });

       Model.setWidgetCreatorPanel(this);

       if( isnewWidget ){
            Model.resetWidgetToView();
       }
       

       int n = CentralVBox.getChildren().size();


       Model.getWidgetToView().setWidget(Selector.getSelectionCell());

       

       Model.getWidgetToView().setDataMenu();

       Model.getWidgetToView().setPreviewMode(true);
       Group widgetHolder = new Group(Model.getWidgetToView().asPane());

       CentralVBox.getChildren().add(n - 1, widgetHolder);




       ConfigureWidgetTypeLabel.setText( "Configure");

       ApplyButton.setOnAction(value ->  {
            addPreviewToGrid();
        });


        // widget type selection
        ChartWidgetButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                widgetTypeButtonControl( ChartWidget.class );
                event.consume();
            }
       });
       BarChartWidgetButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                widgetTypeButtonControl( BarChartWidget.class );
                event.consume();
            }
        });

    }

    public void setSize(){
        MainHBox.setPrefWidth( root.getWidth());
        MainHBox.setPrefHeight( root.getHeight() );

        
        // A CHANGER   !!!!!!!
        for (var datamenu : DataMenuVBox.getChildren()) {

            if (datamenu instanceof Pane pane) {

                Object userData = pane.getUserData();
                
                

                if (userData instanceof GroupDataMenu) {
                    ((GroupDataMenu)userData).setWidth( DataMenuBorder.getWidth() - 2*DefaultDataMenu.border );
                }else{

                    DefaultDataMenu menu = (DefaultDataMenu) datamenu.getUserData();
                    menu.setWidth( DataMenuBorder.getWidth() - 2*DefaultDataMenu.border );
                }
            }
        }
        
    }

    public void setPreviewSize( int[] size){
        Model.getWidgetToView().setWidget(size);
    }

    
    public Pane asPane() {
        return root;
    }

    public void widgetTypeButtonControl( Class<? extends Widget> type ){

        // button control
        for( int i = 0 ; i < LeftSubVBox.getChildren().size() ; i++ ){

            if( LeftSubVBox.getChildren().get(i).isHover() ){
                ((ToggleButton) LeftSubVBox.getChildren().get(i)).setSelected(true);
            }else{
                ((ToggleButton) LeftSubVBox.getChildren().get(i)).setSelected(false);
            }
        }

        // widget preview control
        if( Model.getWidgetToView().getClass() != type ){

            Model.changeWidgetType(type);

            int n = CentralVBox.getChildren().size();

            Model.getWidgetToView().setPreviewMode(true);
            Model.getWidgetToView().setWidget(Selector.getSelectionCell());
     
            Group widgetHolder = new Group(Model.getWidgetToView().asPane());
     
            CentralVBox.getChildren().set( n-2 , widgetHolder );


            ConfigureWidgetTypeLabel.setText( "Configure " + Model.getWidgetToView().getClass().getSimpleName() );

            Model.getWidgetToView().setDataMenu();

            setSize();
            
        }

    }

    public void resetDataMenu(){
        DataMenuVBox.getChildren().clear();
        Model.resetDataMenuList();
    }

    public void addDataMenu( DefaultDataMenu d){
        DataMenuVBox.getChildren().add( d.asPane() );
        Model.addToDataMenuList(d);
    }

    public VBox getWidgetVBox(){
        return CentralVBox;
    }

    public void addPreviewToGrid(){
        Model.getWidgetToView().setPreviewMode(false);
        Model.getWidgetToView().setWidget(Model.getWidgetToView().getDimension());

        //Model.getWidgetToView().showInfo(); // for debug


        if( isnewWidget ){
            Model.addWidget(Model.getWidgetToView());
        }else{
            Model.changeWidget();
        }
        
        Model.getVisUIController().setMode(Model.Mode.Home);
    }


}