package VisUIController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import Model.Model;
import Model.SaveLoadManager;
import Model.Selector;
import Model.Utils;
import Panel.OptionsPanel;
import Panel.WidgetCreatorPanel;
import Serial.SerialPorts;
import VisUIController.VTab.VTab;
import javafx.animation.AnimationTimer;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ListChangeListener;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


public class VisUIController {
    
    @FXML
    private VBox TabVBox;

    @FXML
    private ImageView homeButton;
    @FXML
    private ImageView addButton;
    @FXML
    private ImageView moveButton;
    @FXML
    private ImageView widgetOptionButton;
    @FXML
    private ImageView deleteButton;
    @FXML
    private ImageView loadButton;
    @FXML
    private ImageView saveButton;
    @FXML
    private ImageView generalOptionButton;

    @FXML
    private Label timerText;
    

    public StackPane stack;

    public Pane selectorPane;

    public TabPane WidgetPane;

    public WidgetCreatorPanel widgetCreatorPanel;


    
    @FXML
    public void initialize() {

        Model.setVisUIController(this);
        Selector.setSelectorPane(selectorPane);


        //create stackpane
        stack = new StackPane();
        stack.setAlignment(Pos.TOP_LEFT);
        TabVBox.getChildren().add( stack );

        //create tabpane
        WidgetPane = new TabPane();
        WidgetPane.setId("WidgetPane");
        WidgetPane.setSide(Side.BOTTOM);
        WidgetPane.setPrefHeight( 90000 );
        WidgetPane.setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        stack.getChildren().add(WidgetPane);


        // vtab on the observablelist will be add automatically to tabpane
        Model.getVTabList().addListener((ListChangeListener<VTab>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (VTab vtab : change.getAddedSubList()) {
                        WidgetPane.getTabs().add(vtab.asTab());
                    }
                }
                if (change.wasRemoved()) {
                    for (VTab vtab : change.getRemoved()) {
                        WidgetPane.getTabs().remove(vtab.asTab());
                    }
                }
            }
        });

        // create default tab on launch
        for( int i = 0 ; i < Model.getDefaultTabNumber() ; i++ ){
            VTab tab = new VTab( "Tab " + (i+1) ,Model.getDefaultXCellTab(),Model.getDefaultYCellTab());
            Model.addToVTabList(tab);
        }

        // timer on top bar
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                timerText.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                }
            };
        timer.start();



        //selector
        selectorPane = new Pane();
        Utils.setPaneSize(selectorPane,Model.getCellSize()-Model.getCellGap(),Model.getCellSize()-Model.getCellGap());
        selectorPane.setId("SelectorPane");
        getGrid(WidgetPane,0).add(selectorPane, 0, 0, 1, 1);
        selectorPane.setVisible(false);
        Selector.setSelectorPane(selectorPane);

        


        homeButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.Home);
                event.consume();
            }
       });
       addButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
        @Override
        public void handle(MouseEvent event) {
                setMode(Model.Mode.Add);
                event.consume();
            }
        });
        moveButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.Move);
                event.consume();
            }
        });
        deleteButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.Delete);
                event.consume();
            }
        });
        widgetOptionButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.WidgetOption);
                event.consume();
            }
        });
        loadButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.Home);

                SaveLoadManager.load();

                // do load
                event.consume();
            }
        });
        saveButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.Home);

                SaveLoadManager.save();

                event.consume();
            }
        });
        generalOptionButton.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setMode(Model.Mode.GeneralOptions);
                event.consume();
            }
        });

    }

    public void setMode( Model.Mode mode ){
        
        if( Model.getCurrentMode() != mode){
            Model.setCurrentMode(mode);
        }

        if( mode == Model.Mode.Home ){
            StackPane stack = (StackPane) TabVBox.getChildren().get(1);
            for( int i = 0 ; i < stack.getChildren().size() ; i++ ){
                Node n = stack.getChildren().get(i);
                if( n.getId() == "WidgetPane"){
                    stack.getChildren().get(i).toFront();
                }else{
                    stack.getChildren().get(i).toBack();
                }
            }

            Utils.setPaneSize(selectorPane,0,0);
            selectorPane.setVisible(false);
        }

        if( mode == Model.Mode.Add || mode == Model.Mode.Move || mode == Model.Mode.WidgetOption || mode == Model.Mode.Delete ){
            StackPane stack = (StackPane) TabVBox.getChildren().get(1);
            for( int i = 0 ; i < stack.getChildren().size() ; i++ ){
                Node n = stack.getChildren().get(i);
                
                if( n.getId() == "WidgetPane"){
                    stack.getChildren().get(i).toFront();
                }
                if( n.getId() == "SelectorPane"){
                    stack.getChildren().get(i).toBack();
                }
            }

            selectorPane.setVisible(true);
            Selector.setSelectorColor(mode);
        }


        if( mode == Model.Mode.GeneralOptions ){

             OptionsPanel optionsPanel = new OptionsPanel();

             for( int i = 0 ; i < stack.getChildren().size() ; i++ ){
                Node n = stack.getChildren().get(i);

                if( n.getId() == "GeneralOptionsPanel"){
                    stack.getChildren().remove( stack.getChildren().get(i) );
                }else{
                    stack.getChildren().get(i).toBack();
                }
            }
            stack.getChildren().add(optionsPanel.asPane());
            stack.getChildren().get( stack.getChildren().size() - 1 ).toFront();
        }

        System.out.println(mode);
    }

    public StackPane getStackPane(){
        return stack;
    }

    public GridPane getGrid( TabPane tabpane , int n ){
        try{

            Tab t = tabpane.getTabs().get(n);
            ScrollPane sp = (ScrollPane) t.getContent();
            GridPane grid = (GridPane) sp.getContent();
            return grid;

        }catch( Exception e){
            System.out.println(e);
        }
        return null;
    }

    public Pane getPane( String id , GridPane gridPane , int col ,int row ){
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                if( node.getId() == id && node.getClass() == Pane.class ){
                    return (Pane) node;
                }
            }
        }

        return null;
    }

    public TabPane getWidgetPane(){
        return WidgetPane;
    }

}


