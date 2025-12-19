package VisUIController.VTab;

import Model.Model;
import Model.Selector;

import java.util.UUID;

import Model.Debug;
import Serial.COMPort;
import VData.VData;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.paint.Color;

public class VTab {

    private String id;

    private Tab tab = new Tab();
    private ScrollPane sp = new ScrollPane();
    private GridPane grid = new GridPane();

    private StringProperty name = new SimpleStringProperty("");
    private IntegerProperty X = new SimpleIntegerProperty();
    private IntegerProperty Y = new SimpleIntegerProperty();

    private final static int GRID_MINI_PANE_SIZE = 1;

    public VTab( String name , int x , int y){

        id = UUID.randomUUID().toString();

        this.name.set(name);
        this.X.set(x);
        this.Y.set(y);

        tab.setText( this.name.get() );

        grid.setPadding(new Insets(Model.getCellGap()/2, Model.getCellGap()/2, Model.getCellGap()/2, Model.getCellGap()/2));
        grid.setHgap(Model.getCellGap());
        grid.setVgap(Model.getCellGap());


        sp.setContent(grid);
        sp.setPannable(true);

        tab.setContent(sp);

        build();

        // mouse exit grid
        grid.addEventHandler(MouseEvent.MOUSE_EXITED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {

                Selector.MouseExited(event);

                event.consume();
            }
        });

        // mouse move in grid
        grid.addEventHandler(MouseEvent.MOUSE_MOVED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {

                    Selector.MouseMoved(event);

                    event.consume();
                }
            });
            
        //-------------------------------
        // mouse clic and move
        grid.addEventHandler(MouseEvent.MOUSE_PRESSED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {

                if( Model.getCurrentMode() != Model.Mode.Home ){
                    Selector.MousePressed(event);
                    event.consume();
                }

            }
        });
        grid.addEventHandler(MouseEvent.MOUSE_RELEASED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {

                Selector.MouseReleased(event);

                event.consume();
            }
        });
        grid.addEventHandler(MouseEvent.MOUSE_DRAGGED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {

                if( Model.getCurrentMode() != Model.Mode.Home ){
                    Selector.MouseDragged(event);
                    event.consume();
                }
                
            }
        });
    }

    public VTab( String name){
        this(name,Model.getDefaultXCellTab(),Model.getDefaultYCellTab());
    }

    public void build(){

        sp.setPrefSize( X.get() * Model.getCellSize() , Y.get() * Model.getCellSize() );

        int newRowCount = Y.get();
        int newColCount = X.get();

        // row
        ObservableList<RowConstraints> rowConstraints = grid.getRowConstraints();
        int currentRowCount = rowConstraints.size();

        if (newRowCount > currentRowCount) {
            for (int ro = currentRowCount; ro < newRowCount; ro++) {
                RowConstraints row = new RowConstraints();
                row.setPrefHeight(Model.getCellSize()-Model.getCellGap());
                grid.getRowConstraints().add(row);
            }
        }else if (newRowCount < currentRowCount) {
            rowConstraints.subList(newRowCount, currentRowCount).clear();
        }

        // column
        ObservableList<ColumnConstraints> colConstraints = grid.getColumnConstraints();
        int currentColCount = colConstraints.size();

        if (newColCount > currentColCount) {
            for (int co = currentColCount; co < newColCount; co++) {
                ColumnConstraints col = new ColumnConstraints();
                col.setPrefWidth(Model.getCellSize() - Model.getCellGap());
                colConstraints.add(col);
            }
        } else if (newColCount < currentColCount) {
            colConstraints.subList(newColCount, currentColCount).clear();
        }


        // pane
        grid.getChildren().removeIf(node -> {
            Integer rowIndex = GridPane.getRowIndex(node);
            Integer colIndex = GridPane.getColumnIndex(node);
            return rowIndex != null && colIndex != null && (rowIndex >= newRowCount || colIndex >= newColCount);
        });
        for (int ro = 0; ro < newRowCount; ro++) {
            for (int co = 0; co < newColCount; co++) {

                int row = ro;
                int col = co;

                boolean exists = grid.getChildren().stream().anyMatch(node ->
                    GridPane.getRowIndex(node) != null &&
                    GridPane.getColumnIndex(node) != null &&
                    GridPane.getRowIndex(node) == row &&
                    GridPane.getColumnIndex(node) == col
                );
        
                if (!exists) {
                    Pane p = new Pane();
                    p.getStyleClass().add("paneInGrid");

                    Pane pp = new Pane();
                    pp.getStyleClass().add("miniPaneInGrid");

                    pp.layoutXProperty().bind(p.widthProperty().subtract(pp.widthProperty()).divide(2));
                    pp.layoutYProperty().bind(p.heightProperty().subtract(pp.heightProperty()).divide(2));
                    pp.setPadding(new Insets(GRID_MINI_PANE_SIZE));

                    p.getChildren().add(pp);

                    grid.add(p, col, row);

                }
            }
        }


    }

    public void setStyle(){
        // a faire pour changer de style selon le mode
    }

    public Tab asTab(){
        return tab;
    }

    public GridPane getGrid(){
        return grid;
    }

    public String getId(){
        return id;
    }
    public void setId(String id){
        this.id = id;
    }


    public String getName() { return name.get(); }
    public void setName(String value) { 
        name.set(value);
        tab.setText( name.get() );
     }
    public StringProperty nameProperty() { return name; }

    public Integer getX() { return X.get(); }
    public void setX(Integer value) { 
        X.set(value);
        build();
     }
    public IntegerProperty XProperty() { return X; }

    public Integer getY() { return Y.get(); }
    public void setY(Integer value) { 
        Y.set(value);
        build();
     }
    public IntegerProperty YProperty() { return Y; }


    public static VTab createDefault() {
        return new VTab("new Tab", Model.getDefaultXCellTab(),Model.getDefaultYCellTab());
    }

    // Data Transfer Object

    public VTabDTO toDTO() {
        VTabDTO dto = new VTabDTO();
        dto.name = name.get();
        dto.id = this.id;
        dto.x = X.get();
        dto.y = Y.get();
        return dto;
    }

    public static VTab fromDTO(VTabDTO dto) {
        VTab vtab = new VTab(dto.name,dto.x,dto.y);
        vtab.name.set(dto.name);
        vtab.id = dto.id;
        vtab.X.set(dto.x);
        vtab.Y.set(dto.y);
        return vtab;
    }
    
}
