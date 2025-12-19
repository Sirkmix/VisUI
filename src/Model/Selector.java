package Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import Panel.WidgetCreatorPanel;
import Widgets.ChartWidget;
import Widgets.Widget;
import javafx.collections.ListChangeListener;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.effect.Light.Point;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Line;
import javafx.scene.layout.GridPane;


public class Selector {

    private static final Selector INSTANCE = new Selector();

    private static Pane SelectorPane;


    private static int[] CellSelection = {0,0,0,0}; // x , y , sx , sy

    private static int[] Selection = {0,0,0,0}; // x , y , sx , sy
    
    private static boolean selectionIsOK = true;

    private static final double MOVE_LINES_DIST = 20.0;
    private static boolean moveLinesAdded = false;

    private static boolean resizeUP = false;
    private static boolean resizeDOWN = false;
    private static boolean resizeRIGHT = false;
    private static boolean resizeLEFT = false;

    private Selector(){}; // singleton
    public static Selector getInstance(){
        return INSTANCE;
    }

    public static int[] getSelectionCell(){
        return CellSelection;
    }

    public static int getXCell(){
        return CellSelection[0];
    }
    public static int getYCell(){
        return CellSelection[1];
    }
    public static int getSXCell(){
        return CellSelection[2];
    }
    public static int getSYCell(){
        return CellSelection[3];
    }

    public static int[] getSelection(){
        return Selection;
    }

    public static int getX(){
        return Selection[0];
    }
    public static int getY(){
        return Selection[1];
    }
    public static int getSX(){
        return Selection[2];
    }
    public static int getSY(){
        return Selection[3];
    }

    public static void setSelectorPane(Pane p){
        SelectorPane = p;
    }

    public static Pane getSelectorPane(){
        return SelectorPane;
    }


    public static void setSelectorColor( Model.Mode m ){

        if( m == Model.Mode.Add && !selectionIsOK ){
            m = Model.Mode.Delete;
        }

        switch (m) {
        case Add:
            SelectorPane.setStyle("-fx-background-color: #ff7d3133; -fx-border-color: #ff7d3177");
            break;
        case Move:
            SelectorPane.setStyle("-fx-background-color: #7186ff66; -fx-border-color: #7186ff99");
            break;
        case WidgetOption:
            SelectorPane.setStyle("-fx-background-color: #58dbdb66; -fx-border-color: #58dbdb99");
            break;
        case Delete:
            SelectorPane.setStyle("-fx-background-color: #ff000066; -fx-border-color: #ff000099");
            break;
        default:
            SelectorPane.setStyle("-fx-background-color: #ffffff66; -fx-border-color: #ffffff99");
        }
    }


    public static void MouseExited( MouseEvent event ){
        if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move || Model.getCurrentMode() == Model.Mode.Delete || Model.getCurrentMode() == Model.Mode.WidgetOption ){

            SelectorPane.setVisible(false);
        }
    }

    public static void MouseMoved( MouseEvent event ){
        if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move || Model.getCurrentMode() == Model.Mode.Delete || Model.getCurrentMode() == Model.Mode.WidgetOption ){
            double x = event.getX();
            double y = event.getY();


            // default size of selection
            int sx = Model.getCellSize();
            int sy = Model.getCellSize();
            
            SelectorPane.setVisible(true);
            GridPane grid = Model.getGrid();
            grid.getChildren().remove(SelectorPane);

            setSelectorColor( Model.getCurrentMode() );

            selectionIsOK = true;



            int col = (int) (x / Model.getCellSize());
            int row = (int) (y / Model.getCellSize());
            int colSpan = 1;
            int rowSpan = 1;

            
            // get widget on mouse
            for (Node node : grid.getChildren()) {

                if ( "Widget".equals(node.getId()) ) {


                    if( Utils.PointIsInPane(event.getX(),event.getY(),(Pane)node) ){

                        if( Model.getCurrentMode() == Model.Mode.Add ){
                            selectionIsOK = false;
                        }

                        col = GridPane.getColumnIndex(node);
                        row = GridPane.getRowIndex(node);
                        colSpan = GridPane.getColumnSpan(node);
                        rowSpan = GridPane.getRowSpan(node);

                        Selector.getSelectionCell()[0] = col;
                        Selector.getSelectionCell()[1] = row;
                        Selector.getSelectionCell()[2] = colSpan;
                        Selector.getSelectionCell()[3] = rowSpan;


                        x = col;
                        y = row;
                        sx = colSpan * Model.getCellSize();
                        sy = rowSpan * Model.getCellSize();



                        if( Model.getCurrentMode() == Model.Mode.Move ){

                            if (!moveLinesAdded) {
                                moveLinesAdded = !moveLinesAdded;

                                Line dNE = new Line();
                                Line dNW = new Line();
                                Line dSE = new Line();
                                Line dSW = new Line();

                                Line lUP = new Line();
                                Line lDOWN = new Line();
                                Line lEAST = new Line();
                                Line lWEST = new Line();

                                dNE.setStyle("-fx-stroke: #7186ff99;");
                                dNW.setStyle("-fx-stroke: #7186ff99;");
                                dSE.setStyle("-fx-stroke: #7186ff99;");
                                dSW.setStyle("-fx-stroke: #7186ff99;");

                                lUP.setStyle("-fx-stroke: #7186ff99;");
                                lDOWN.setStyle("-fx-stroke: #7186ff99;");
                                lEAST.setStyle("-fx-stroke: #7186ff99;");
                                lWEST.setStyle("-fx-stroke: #7186ff99;");

                                SelectorPane.getChildren().addAll(dNE,dNW,dSE,dSW,lUP,lDOWN,lEAST,lWEST); //dNE = diagonal north east , lUP = line UP

                                for( int i = 0 ; i < SelectorPane.getChildren().size(); i++ ){
                                    ((Line)  SelectorPane.getChildren().get(i)).setStrokeWidth(1);
                                }
                            }

                            if ( moveLinesAdded) {
                                updateMoveLines();
                            }

                        }
                    }
                     
                }else{
                    moveLinesAdded = false;
                    SelectorPane.getChildren().clear();
                }

            }
            // for debug
            //System.out.println(x+"  "+y+"  "+sx+"  "+sy);
            
            Utils.setPaneSize(SelectorPane,sx-Model.getCellGap(),sy-Model.getCellGap());
            grid.add(SelectorPane, col , row , colSpan , rowSpan );
        }
    }

    public static void MousePressed( MouseEvent event ){

        if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move || Model.getCurrentMode() == Model.Mode.Delete || Model.getCurrentMode() == Model.Mode.WidgetOption ){
            double x = event.getX();
            double y = event.getY();
            Selection[0] = (int) x;
            Selection[1] = (int) y;


            if( Model.getCurrentMode() == Model.Mode.Move ){

                GridPane grid = Model.getGrid();
                for (Node node : grid.getChildren()) {

                    if ( "Widget".equals(node.getId()) ) {
                        if( Utils.PointIsInPane(event.getX(),event.getY(),(Pane)node) ){
                            Point2D localPoint = node.screenToLocal(event.getScreenX(), event.getScreenY());

                            // test the position of the mouse to determine if we resize or move the widget
                            Point2D[] polygon = { new Point2D(0.0,0.0) , new Point2D(0.0,0.0) , new Point2D(0.0,0.0) , new Point2D(0.0,0.0) };

                            // case Up
                            polygon[0] = new Point2D( 0 , 0 );
                            polygon[1] = new Point2D( Math.sqrt(2)*MOVE_LINES_DIST , Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[2] = new Point2D( SelectorPane.getWidth() - Math.sqrt(2)*MOVE_LINES_DIST , Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[3] = new Point2D( SelectorPane.getWidth() , 0.0 );
                            if( Utils.PointIsInPolygon(polygon,localPoint) ){
                                resizeUP = true;
                            }

                            // case Down
                            polygon[0] = new Point2D( 0 , SelectorPane.getHeight() );
                            polygon[1] = new Point2D( Math.sqrt(2)*MOVE_LINES_DIST , SelectorPane.getHeight() - Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[2] = new Point2D( SelectorPane.getWidth() - Math.sqrt(2)*MOVE_LINES_DIST , SelectorPane.getHeight() - Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[3] = new Point2D( SelectorPane.getWidth() , SelectorPane.getHeight() );
                            if( Utils.PointIsInPolygon(polygon,localPoint) ){
                                resizeDOWN = true;
                            }

                            // case Right
                            polygon[0] = new Point2D( SelectorPane.getWidth() , 0 );
                            polygon[1] = new Point2D( SelectorPane.getWidth() - Math.sqrt(2)*MOVE_LINES_DIST , Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[2] = new Point2D( SelectorPane.getWidth() - Math.sqrt(2)*MOVE_LINES_DIST , SelectorPane.getHeight() - Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[3] = new Point2D( SelectorPane.getWidth() , SelectorPane.getHeight() );
                            if( Utils.PointIsInPolygon(polygon,localPoint) ){
                                resizeRIGHT = true;
                            }

                            // case Left
                            polygon[0] = new Point2D( 0 , 0 );
                            polygon[1] = new Point2D( Math.sqrt(2)*MOVE_LINES_DIST , Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[2] = new Point2D( Math.sqrt(2)*MOVE_LINES_DIST , SelectorPane.getHeight() - Math.sqrt(2)*MOVE_LINES_DIST );
                            polygon[3] = new Point2D( 0 , SelectorPane.getHeight() );
                            if( Utils.PointIsInPolygon(polygon,localPoint) ){
                                resizeLEFT = true;
                            }

                            

                        }
                        
                    }
                }

                
            }
        }
    }

    public static void MouseReleased( MouseEvent event ){

        if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move || Model.getCurrentMode() == Model.Mode.Delete || Model.getCurrentMode() == Model.Mode.WidgetOption ){
            double x = event.getX();
            double y = event.getY();
            Selection[2] = (int) x;
            Selection[3] = (int) y;


            if( Model.getCurrentMode() == Model.Mode.Add && selectionIsOK ){

                Model.getWidgetToView().setWidget( CellSelection );

                StackPane stack = Model.getStackPane();

                for( int i = 0 ; i < stack.getChildren().size() ; i++ ){
                    Node n = stack.getChildren().get(i);

                    if( n.getId() == "WidgetCreatorPanel"){
                        stack.getChildren().remove( stack.getChildren().get(i) );
                    }else{
                        stack.getChildren().get(i).toBack();
                    }
                }

                stack.getChildren().add(Model.getWidgetCreatorPanel().asSplitPane());
                stack.getChildren().get( stack.getChildren().size() - 1 ).toFront();

            }

            // resize or move
            if( Model.getCurrentMode() == Model.Mode.Move ){

                if( selectionIsOK ){
                    GridPane grid = Model.getGrid();
                    for (Node node : grid.getChildren()) {
                        if ( "Widget".equals(node.getId()) ) {
                            if( Utils.PointIsInPane(Selection[0],Selection[1],(Pane)node) ){

                                // get dimension of selector : the new dimension for the widget
                                int[] selectorDimension = { GridPane.getColumnIndex(SelectorPane) , GridPane.getRowIndex(SelectorPane) , GridPane.getColumnSpan(SelectorPane) , GridPane.getRowSpan(SelectorPane) };

                                // set dimension to widget
                                if( node != null){
                                    Object data = node.getUserData();
                                    if (data instanceof Widget) {
                                        Widget widget = (Widget) data;

                                        widget.setWidget( selectorDimension );
                                    }
                                }

                                // set dimension to grid
                                GridPane.setColumnIndex( node , selectorDimension[0] );
                                GridPane.setRowIndex( node , selectorDimension[1] );
                                GridPane.setColumnSpan( node , selectorDimension[2] );
                                GridPane.setRowSpan( node , selectorDimension[3] );

                                resetSelector();
                            }
                        }
                    }
                }

            }

            
            if( ( Model.getCurrentMode() == Model.Mode.WidgetOption || Model.getCurrentMode() == Model.Mode.Delete ) && selectionIsOK ){
                GridPane grid = Model.getGrid();

                List<Node> widgetToDelete = new ArrayList<>();

                // get widget on mouse
                for (Node node : new ArrayList<>(grid.getChildren())) {
                //for (Node node : grid.getChildren()) {

                    if ( "Widget".equals(node.getId()) ) {

                        if( Utils.PointIsInPane(event.getX(),event.getY(),(Pane)node) ){

                            if( Model.getCurrentMode() == Model.Mode.WidgetOption ){
                                Model.showWidgetList();

                                // clone widget to configure in widget creator panel
                                if( node != null){
                                    Object data = node.getUserData();
                                    if (data instanceof Widget) {
                                        Widget widget = (Widget) data;

                                        Model.setWidgetToView( widget.clone() );
                                    }
                                }

                                WidgetCreatorPanel widgetCreatorPanel = new WidgetCreatorPanel(false);

                                int[] widgetSelectedSize = { GridPane.getColumnIndex(node) , GridPane.getRowIndex(node) , (int) (Math.ceil(node.getBoundsInParent().getWidth()/100)) , (int) (Math.ceil(node.getBoundsInParent().getHeight()/100)) }; // x , y , sx , sy
                                Model.getWidgetCreatorPanel().setPreviewSize(widgetSelectedSize);

                                CellSelection = widgetSelectedSize;

                                StackPane stack = Model.getStackPane();

                                for( int i = 0 ; i < stack.getChildren().size() ; i++ ){
                                    Node n = stack.getChildren().get(i);

                                    if( n.getId() == "WidgetCreatorPanel"){
                                        stack.getChildren().remove( stack.getChildren().get(i) );
                                    }else{
                                        stack.getChildren().get(i).toBack();
                                    }
                                }

                                stack.getChildren().add(Model.getWidgetCreatorPanel().asSplitPane());
                                stack.getChildren().get( stack.getChildren().size() - 1 ).toFront();

                                
                            }
                            if( Model.getCurrentMode() == Model.Mode.Delete ){
                                widgetToDelete.add(node);
                            }
                        }
                    }
                }

                // because we can't delete in grid.getChildren() without making errors
                for (Node node : widgetToDelete) {
                    Model.deleteWidget(node);
                }
            }

        }
    }

    public static void MouseDragged( MouseEvent event ){

        if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move || Model.getCurrentMode() == Model.Mode.Delete || Model.getCurrentMode() == Model.Mode.WidgetOption ){
            double X = Math.max( event.getX() , 0.0 );
            double Y = Math.max( event.getY() , 0.0 );

            int x1 = Selection[0];
            int y1 = Selection[1];

            // size of selection
            int x2 = (int) X;
            int y2 = (int) Y;
            
            int x = (int) Math.floor( Math.min(x1,x2)/Model.getCellSize() );
            int y = (int) Math.floor( Math.min(y1,y2)/Model.getCellSize() );

            int sx = (int) ( Math.ceil( (double) Math.max(x1,x2)/Model.getCellSize() ) - Math.floor( (double) Math.min(x1,x2)/Model.getCellSize() ) ) ;
            int sy = (int) ( Math.ceil( (double) Math.max(y1,y2)/Model.getCellSize() ) - Math.floor( (double) Math.min(y1,y2)/Model.getCellSize() ) ) ;


            SelectorPane.setVisible(true);
            GridPane grid = Model.getGrid();

            if( Model.getCurrentMode() == Model.Mode.Move ){
                for (Node node : grid.getChildren()) {
                    if ( "Widget".equals(node.getId()) ) {
                        if( Utils.PointIsInPane(Selection[0],Selection[1],(Pane)node) ){

                            double dX = X - Selection[0];
                            double dY = Y - Selection[1];

                            x = GridPane.getColumnIndex(node);
                            y = GridPane.getRowIndex(node);


                            if( !resizeUP && !resizeDOWN && !resizeRIGHT && !resizeLEFT ){

                                x = x + (int)(dX/Model.getCellSize());
                                y = y + (int)(dY/Model.getCellSize());


                                sx = (int) ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() ));
                                sy = (int) ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() ));

                            }else{
                                if( resizeUP ){

                                    x = GridPane.getColumnIndex(node);
                                    sx = (int) ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() ));

                                    y = y + (int)(dY/Model.getCellSize());
                                    y = (int) Utils.constrain(y, 0 ,  GridPane.getRowIndex(node) + ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() )) - 1 );
                                    sy = (int) ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() )) + (GridPane.getRowIndex(node)-y);

                                    updateMoveLines();
                                }
                                if( resizeDOWN ){
                                    
                                    x = GridPane.getColumnIndex(node);
                                    sx = (int) ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() ));

                                    y = GridPane.getRowIndex(node);
                                    sy = (int) Utils.constrain( ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() )) + (dY/Model.getCellSize()) , 1 , Model.getSelectedVTab().getY() - y );

                                    updateMoveLines();
                                }
                                if( resizeRIGHT ){

                                    x = GridPane.getColumnIndex(node);
                                    sx = (int) ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() ) + (dX/Model.getCellSize()) );
                                    sx = (int) Utils.constrain( sx , 1 , Model.getSelectedVTab().getX() - x );

                                    y = GridPane.getRowIndex(node);
                                    sy = (int) ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() ));

                                    updateMoveLines();
                                }
                                if( resizeLEFT ){

                                    x = x + (int)(dX/Model.getCellSize());
                                    x = (int) Utils.constrain(x, 0 ,  GridPane.getColumnIndex(node) + ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() )) - 1 );
                                    sx = (int) ( Math.ceil( (double) ((Pane)node).getWidth()/Model.getCellSize() )) + (GridPane.getColumnIndex(node)-x);

                                    y = GridPane.getRowIndex(node);
                                    sy = (int) ( Math.ceil( (double) ((Pane)node).getHeight()/Model.getCellSize() ));

                                    updateMoveLines();
                                }
                            }
                        }
                    }
                }
            }

            
            x = (int) Utils.constrain(x,0,grid.getColumnConstraints().size());
            y = (int) Utils.constrain(y,0,grid.getRowConstraints().size());

            sx = (int) Utils.constrain(sx,0,grid.getColumnConstraints().size()-x);
            sy = (int) Utils.constrain(sy,0,grid.getRowConstraints().size()-y);




            CellSelection[0] = x;
            CellSelection[1] = y;
            CellSelection[2] = sx;
            CellSelection[3] = sy;


            
                
            
            grid.getChildren().remove(SelectorPane);

            setSelectorColor(Model.getCurrentMode());

            Utils.setPaneSize(SelectorPane, sx*Model.getCellSize()-Model.getCellGap(), sy*Model.getCellSize()-Model.getCellGap() );
 
            

            if( Model.getCurrentMode() == Model.Mode.Add || Model.getCurrentMode() == Model.Mode.Move){ 

                selectionIsOK = true;
                for (Node node : grid.getChildren()) {
                    if ( "Widget".equals(node.getId()) ) {


                        int aX = GridPane.getColumnIndex(SelectorPane);
                        int aY = GridPane.getRowIndex(SelectorPane);
                        int aW = GridPane.getColumnSpan(SelectorPane);
                        int aH = GridPane.getRowSpan(SelectorPane);
                
                        int bX = GridPane.getColumnIndex(node);
                        int bY = GridPane.getRowIndex(node);
                        int bW = GridPane.getColumnSpan(node);
                        int bH = GridPane.getRowSpan(node);

                        boolean overlap = aX < bX + bW && aX + aW > bX && aY < bY + bH && aY + aH > bY;

                        if (overlap) {
                            if (Model.getCurrentMode() == Model.Mode.Add) {
                                selectionIsOK = false;
                            }
                            if (Model.getCurrentMode() == Model.Mode.Move) {
                                
                                if (!Utils.PointIsInPane(Selection[0], Selection[1], (Pane)node)) {
                                    selectionIsOK = false;
                                }
                            }
                        }
                    }
                }


                grid.add(SelectorPane, x , y , sx , sy );
            }else{
                selectionIsOK = false; // prevent delete from dragging
            }

            
        }
    }


    public static void resetSelector(){

        Arrays.fill(CellSelection, 0);
        Arrays.fill(Selection, 0);

        moveLinesAdded = false;

        resizeUP = false;
        resizeDOWN = false;
        resizeLEFT = false;
        resizeRIGHT = false;

        SelectorPane.getChildren().clear();
    }



    public static void updateMoveLines(){

        if ( moveLinesAdded) {
            if( SelectorPane.getChildren().size() >= 7 ){ // verify if the selector had the 8 lines
                // diag
                ((Line) SelectorPane.getChildren().get(0)).setStartX(SelectorPane.getWidth());
                ((Line) SelectorPane.getChildren().get(0)).setStartY(0);
                ((Line) SelectorPane.getChildren().get(0)).setEndX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(0)).setEndY(Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(1)).setStartX(0);
                ((Line) SelectorPane.getChildren().get(1)).setStartY(0);
                ((Line) SelectorPane.getChildren().get(1)).setEndX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(1)).setEndY(Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(2)).setStartX(SelectorPane.getWidth());
                ((Line) SelectorPane.getChildren().get(2)).setStartY(SelectorPane.getHeight());
                ((Line) SelectorPane.getChildren().get(2)).setEndX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(2)).setEndY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(3)).setStartX(0);
                ((Line) SelectorPane.getChildren().get(3)).setStartY(SelectorPane.getHeight());
                ((Line) SelectorPane.getChildren().get(3)).setEndX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(3)).setEndY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);


                // horizontal and vertical lines
                ((Line) SelectorPane.getChildren().get(4)).setStartX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(4)).setStartY(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(4)).setEndX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(4)).setEndY(Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(5)).setStartX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(5)).setStartY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(5)).setEndX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(5)).setEndY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(6)).setStartX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(6)).setStartY(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(6)).setEndX(SelectorPane.getWidth()-Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(6)).setEndY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);

                ((Line) SelectorPane.getChildren().get(7)).setStartX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(7)).setStartY(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(7)).setEndX(Math.sqrt(2)*MOVE_LINES_DIST);
                ((Line) SelectorPane.getChildren().get(7)).setEndY(SelectorPane.getHeight()-Math.sqrt(2)*MOVE_LINES_DIST);
            }
        }

    }

}
