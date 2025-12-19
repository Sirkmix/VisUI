package Widgets;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.fasterxml.jackson.annotation.JsonIgnore;

import Model.Debug;
import Model.Model;
import Model.Selector;
import data_menu.StringDataMenu;

import Panel.WidgetCreatorPanel;
import Widgets.DTO.ChartDTO;
import Widgets.DTO.WidgetDTO;
import Widgets.DTO.WidgetDTOFactory;
import Widgets.DTO.WidgetDTOInterface;


public class Widget {
    
    protected String type = "Widget";

    String subtype = "null";

    private String id = UUID.randomUUID().toString();  // is copy in clone method
    private final String uid = UUID.randomUUID().toString(); // is always unique

    boolean isPreviewMode = false;

    private final StringProperty name = new SimpleStringProperty("name");

    public int[] dimension = {0,0,1,1}; // x , y , sx , sy

    public String vtab;

    Pane pane;

    VBox vbox;

    Pane titlePane;
    protected Pane contentPane;

    Label titleLabel;

    static int minSize = 80;
    static int titleHeight = 25;

    String paneBackgroundColor = "1e2024";
    String paneBorderColor = "000000";

    static int titleTextSize = 15;
    String textColor = "ff5e2d";


    StringDataMenu name_datamenu;


    static {
        WidgetDTOFactory.register("Widget", dto -> Widget.fromDTO((WidgetDTO) dto));
        WidgetDTOFactory.register("Chart", dto -> ChartWidget.fromDTO((ChartDTO) dto));
    }



    public void cloneFrom(Widget other) {
        this.id = other.id;

        this.type = other.type;
        this.subtype = other.subtype;
        this.name.set(other.name.get());

        this.dimension = other.dimension != null ? other.dimension.clone() : null;
        
        
        this.paneBackgroundColor = other.paneBackgroundColor;
        this.paneBorderColor = other.paneBorderColor;
        this.textColor = other.textColor;

        // clone datamenu ? -> to defined
    }

    public Widget clone() {
        Widget copy = new Widget();
        copy.cloneFrom(this);
        return copy;
    }

    public void buildUI(){

        this.pane = new Pane();
        this.pane.setMinWidth(minSize);
        this.pane.setMinHeight(minSize);

        this.pane.setUserData(this);
        pane.setId("Widget");


        vbox = new VBox();
        vbox.getStyleClass().add("widgetMainBox");
        pane.getChildren().add(vbox);

        // title
        titlePane = new Pane();
        titlePane.setMinHeight(titleHeight);
        titlePane.setMaxHeight(titleHeight);
        vbox.getChildren().add(titlePane);

        // content
        contentPane = new Pane();
        VBox.setVgrow(contentPane, Priority.ALWAYS); 
        vbox.getChildren().add(contentPane);

        //this.titlePane.setTranslateX( -1 );
        //this.titlePane.setTranslateY( -1 );

        this.titleLabel = new Label();
        titleLabel.getStyleClass().add("widgetTitleLabel");
        this.titleLabel.setPadding(new Insets(2, 0, 0, 8));
        this.titlePane.getChildren().add(titleLabel);
        this.titleLabel.textProperty().bind(this.name);


        this.titlePane.prefWidthProperty().bind(pane.prefWidthProperty());
        this.vbox.prefWidthProperty().bind(pane.prefWidthProperty());
       
    }

    public Widget(){

        dimension = Selector.getSelectionCell().clone();

        buildUI();
    }


    public Node asPane() {
        return (Node) pane ;
    }

    public void setPreviewMode(boolean preview) {
        this.isPreviewMode = preview;
    }

    public void initialize(){}


    public void setWidget(int[] selection) {
        dimension = selection.clone();
    
        double width = selection[2] * Model.getCellSize() - Model.getCellGap();
        double height = selection[3] * Model.getCellSize() - Model.getCellGap();
    
        if (!isPreviewMode) {
            pane.setPrefSize(width, height);
            pane.setMaxSize(width, height);
        } else {
            int maxWidth = 740;
            int maxHeight = 480;
            pane.setPrefWidth(Math.min(width, maxWidth));
            pane.setPrefHeight(Math.min(height, maxHeight));
            pane.setMaxWidth(Math.min(width, maxWidth));
            pane.setMaxHeight(Math.min(height, maxHeight));
        }
    
        vbox.prefWidthProperty().bind(pane.widthProperty());
        vbox.prefHeightProperty().bind(pane.heightProperty());
    
        titlePane.prefWidthProperty().bind(pane.widthProperty());
    }

    public void addToGrid(){

        titlePane.setTranslateX( 0 );
        titlePane.setTranslateY( 0 );

        if( vtab != null ){ // if we load widget
            Model.getVTabByID(vtab).getGrid().add( pane , Selector.getSelectionCell()[0] , Selector.getSelectionCell()[1] , Selector.getSelectionCell()[2] , Selector.getSelectionCell()[3] );
        }else{
            vtab = Model.getSelectedVTab().getId();
            Model.getGrid().add( pane , Selector.getSelectionCell()[0] , Selector.getSelectionCell()[1] , Selector.getSelectionCell()[2] , Selector.getSelectionCell()[3] );
        }

    }

    public int getX(){
        return dimension[0];
    }
    public int getY(){
        return dimension[1];
    }
    public int getSizeX(){
        return dimension[2];
    }
    public int getSizeY(){
        return dimension[3];
    }

    public int[] getDimension(){
        return dimension;
    }

    public String getType(){
        return type;
    }
    public String getSubType(){
        return subtype;
    }

    public void setName( String n){
        name.set(n);
    }

    public String getName(){
        return name.get();
    }

    public void setDataMenu(){
        
        Model.getWidgetCreatorPanel().resetDataMenu();

        name_datamenu = new StringDataMenu();
        name_datamenu.setString(name.get());
        name_datamenu.setName("Name of Widget");
        name_datamenu.setUID("WidgetName");
        name_datamenu.getUserEntry().textProperty().addListener((obs, oldValue, newValue) -> {
            setName(newValue);
        });
        Model.getWidgetCreatorPanel().addDataMenu( name_datamenu );
    }

    public String getID(){
        return id;
    }

    public String getUID(){
        return uid;
    }

    public void showInfo(){
        System.out.println("------------------");
        System.out.println("this : " + this + "  id : " + id + "   uid : " + uid);
        System.out.println("name : " + this.name.get());
        System.out.println("type : " + this.type);
        System.out.println("subtype : " + this.subtype);
        System.out.println("dimension : " + this.dimension[0] + "  " + this.dimension[1] + "  " + this.dimension[2] + "  " + this.dimension[3] + "  ");
    }


    
    protected void fillDTO(WidgetDTO dto) {
        dto.name = this.name.get();
        dto.id = this.id;
        dto.subType = this.subtype;
        dto.vTab = this.vtab;

        dto.dimension = new int[4];
        dto.dimension[0] = this.dimension[0];
        dto.dimension[1] = this.dimension[1];
        dto.dimension[2] = this.dimension[2];
        dto.dimension[3] = this.dimension[3];
    }
    protected void fillFromDTO(WidgetDTO dto) {
        this.name.set(dto.name);
        this.id = dto.id;
        this.subtype = dto.subType;
        this.vtab = dto.vTab;

        this.dimension[0] = dto.dimension[0];
        this.dimension[1] = dto.dimension[1];
        this.dimension[2] = dto.dimension[2];
        this.dimension[3] = dto.dimension[3];
    }

    public WidgetDTOInterface toDTO() {
        WidgetDTO dto = new WidgetDTO();
        fillDTO(dto);
        return dto;
    }

    public static Widget fromDTO(WidgetDTO dto) {
        Widget w = new Widget();
        w.fillFromDTO(dto);
        return w;
    }

}
