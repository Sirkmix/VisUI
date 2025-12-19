package Model;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javafx.scene.control.TabPane;
import javafx.scene.control.Tab;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.Node;
import javafx.collections.FXCollections;

import javax.swing.text.View;

import Widgets.ChartWidget;
import Widgets.Widget;
import Widgets.WidgetsBehavior.hasAnimation;
import javafx.animation.AnimationTimer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import VisUIController.VisUIController;
import VisUIController.VTab.VTab;
import data_menu.DefaultDataMenu;
import data_menu.GroupDataMenu;
import data_menu.SpinnerDataMenu;
import data_menu.StringDataMenu;
import Panel.WidgetCreatorPanel;
import Serial.COMPort;
import VData.VData;


// MCV Approach
public class Model {

    private static final Model INSTANCE = new Model();

    private static AnimationTimer timerForAnimation;

    
    public static enum Mode {Home,Add,Move,Delete,WidgetOption,GeneralOptions};

    private static int cellSize = 100;
    private static int CellGap = 10;

    private static int defaultXCellTab = 30;
    private static int defaultYCellTab = 18;

    private static int defaultNTab = 3;

    private static final ObservableList<Color> DEFAULT_COLOR_LIST = FXCollections.observableArrayList();

    private static VisUIController VController;

    private static WidgetCreatorPanel WidgetCreatorPanelController;

    
    private static ObservableList<Widget> WidgetList = FXCollections.observableArrayList();
    private static Widget WidgetToView = new Widget();

    private static ArrayList<DefaultDataMenu> dataMenuList = new ArrayList<DefaultDataMenu>();

    private static ObjectProperty<Mode> currentMode = new SimpleObjectProperty<>(Mode.Home);

    private static ObservableList<VData> VDataList = FXCollections.observableArrayList();

    private static ObservableList<VTab> VTabList = FXCollections.observableArrayList();


    private Model(){};  // singleton
    static {
        DEFAULT_COLOR_LIST.add(Color.rgb(255,94,45));
        DEFAULT_COLOR_LIST.add(Color.rgb(27,154,170));
        DEFAULT_COLOR_LIST.add(Color.rgb(255,196,61));
        DEFAULT_COLOR_LIST.add(Color.rgb(95,83,229));
        DEFAULT_COLOR_LIST.add(Color.rgb(150,255,127));
        DEFAULT_COLOR_LIST.add(Color.rgb(239,71,111));
        DEFAULT_COLOR_LIST.add(Color.rgb(248,255,229));
        DEFAULT_COLOR_LIST.add(Color.rgb(93,245,255));
        DEFAULT_COLOR_LIST.add(Color.rgb(255,138,117));
        DEFAULT_COLOR_LIST.add(Color.rgb(6,214,160));
    }
    public static Model getInstance(){
        return INSTANCE;
    }

    public static void startTimer() {
        if (timerForAnimation == null) {
            timerForAnimation = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    widgetsAnimation();
                }
            };
            timerForAnimation.start();
        }
    }

    public static void stopTimer() {
        if (timerForAnimation != null) {
            timerForAnimation.stop();
        }
    }


    public static Mode getCurrentMode() {
        return currentMode.get();
    }

    public static void setCurrentMode(Mode currentM) {

        Selector.resetSelector();

        currentMode.set(currentM);
    }

    public static void setVisUIController( VisUIController c){
        VController = c;
    }

    public static VisUIController getVisUIController(){
        return VController;
    }

    public static void setWidgetCreatorPanel( WidgetCreatorPanel w ){
        WidgetCreatorPanelController = w;
    }
    public static WidgetCreatorPanel getWidgetCreatorPanel(){
        return WidgetCreatorPanelController;
    }

    public static int getCellSize(){
        return cellSize;
    }
    public static int getCellGap(){
        return CellGap;
    }

    public static int getDefaultXCellTab(){
        return defaultXCellTab;
    }
    public static int getDefaultYCellTab(){
        return defaultYCellTab;
    }

    public static int getDefaultTabNumber(){
        return defaultNTab;
    }


    public static GridPane getGrid(){
        VTab vtab = getSelectedVTab();

        GridPane gp = vtab.getGrid();

        return gp;
    }

    public static VTab getSelectedVTab(){
        TabPane tb = Model.VController.getWidgetPane();
        if( tb == null ){
            return null;
        }

        Tab selected = tb.getSelectionModel().getSelectedItem();

        for (VTab vtab : VTabList) {
            if (vtab.asTab() == selected) {
                return vtab;
            }
        }
        return null;
    }

    public static StackPane getStackPane(){
        StackPane stack = Model.VController.getStackPane();
        return stack;
    }

    public static void resetDataMenuList(){
        dataMenuList.clear();
    }

    public static void addToDataMenuList( DefaultDataMenu d){
        dataMenuList.add(d);
    }

    public static ArrayList<DefaultDataMenu> getDataMenuList(){
        return dataMenuList;
    }

    public static void addWidget( Widget w){

        w.addToGrid();
        
        //w.initialize(); maybe useless
        WidgetList.add(w);

        //showWidgetList();
    }

    public static void changeWidget(){
        for (Widget widget : WidgetList) {
            if( widget.getID() == WidgetToView.getID() ){

                Integer col = GridPane.getColumnIndex(widget.asPane());
                Integer row = GridPane.getRowIndex(widget.asPane());
                Integer colSpan = GridPane.getColumnSpan(widget.asPane());
                Integer rowSpan = GridPane.getRowSpan(widget.asPane());

                getGrid().getChildren().remove(widget.asPane());
                WidgetList.remove(widget);

                getGrid().add(WidgetToView.asPane(), col , row , colSpan , rowSpan );
                WidgetList.add(WidgetToView);
            }
        }
    }

    public static void showWidgetList(){
        for (Widget widget : WidgetList) {

            System.out.println("WidgetList : " + widget + "   " + widget.getSizeX() + "  " + widget.getSizeY() );
        }
    }

    public static void deleteWidget(Node node){

        if( node != null){
            Object data = node.getUserData();
            if (data instanceof Widget) {
                Widget widget = (Widget) data;

                if (widget != null && WidgetList.contains(widget)) {
                    Model.getGrid().getChildren().remove(widget.asPane());
                    WidgetList.remove(widget);
                }

            }
        }
    }

    public static ObservableList<Widget> getWidgetList(){
        return WidgetList;
    }

    public static void setWidgetList( List<Widget> list ){
        WidgetList.clear();

        for( Widget widget : list){
            Selector.getSelectionCell()[0] = widget.dimension[0];
            Selector.getSelectionCell()[1] = widget.dimension[1];
            Selector.getSelectionCell()[2] = widget.dimension[2];
            Selector.getSelectionCell()[3] = widget.dimension[3];
            widget.setWidget(widget.dimension);
            addWidget(widget);
        }
    }

    public static Widget getWidgetToView(){
        return WidgetToView;
    }

    public static void resetWidgetToView(){
        WidgetToView = new Widget();
    }

    public static void setWidgetToView( Widget w ){
        WidgetToView = w.clone();
    }

    public static void changeWidgetType( Class<? extends Widget> type ){
        try {
            WidgetToView = type.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException e) {
            e.getCause().printStackTrace(); // error from constructor behind "type" parameter
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void printDataMenuList(){ // for debug

        System.out.println("\n--- Data Menu List ---\n");
        for( int i = 0 ; i < dataMenuList.size() ; i++){

            System.out.println( i + "  " + dataMenuList.get(i).getClass() + "  " + dataMenuList.get(i).getType() + "  " + dataMenuList.get(i).getUID() );

            if( dataMenuList.get(i).getClass() == StringDataMenu.class ){
            }else if( dataMenuList.get(i).getClass() == SpinnerDataMenu.class  ){
            }else if( dataMenuList.get(i).getClass() == GroupDataMenu.class  ){
                System.out.println( "          " + ((GroupDataMenu) dataMenuList.get(i)).getDataMenuList().size() );
            }

        }

    }

    public static DefaultDataMenu getDataMenuByUID(String id){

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

    public static Color getDefaultColor( int n ){
        if( DEFAULT_COLOR_LIST.size() > n ){
            return DEFAULT_COLOR_LIST.get(n);
        }else{
            Random rand = new Random();

            int r = rand.nextInt(256);
            int g = rand.nextInt(256);
            int b = rand.nextInt(256);
            return Color.rgb(r,g,b);
        }
    }

    public static ObservableList<Color> getDefaultColorList(){
        return DEFAULT_COLOR_LIST;
    }

    public static void addToVDataList( VData VD){
        VDataList.add(VD);
    }

    public static ObservableList<VData> getVDataList(){
        return VDataList;
    }

    public static void setVDataList( List<VData> list ){
        VDataList.clear();

        for( VData vdata : list){
            VDataList.add(vdata);
        }
    }

    public static VData getVDataByID(String id){
        for (VData vdata : VDataList) {
            if (vdata.getId().equals(id)) {
                return vdata;
            }
        }
        return null;
    }

    public static void addToVTabList( VTab VT){
        VTabList.add(VT);
    }

    public static ObservableList<VTab> getVTabList(){
        return VTabList;
    }

    public static void setVTabList( List<VTab> list ){
        VTabList.clear();

        for( VTab tab : list){
            VTabList.add(tab);
        }
    }

    public static VTab getVTabByID(String id){
        for (VTab vtab : VTabList) {
            if (vtab.getId().equals(id)) {
                return vtab;
            }
        }
        return null;
    }

    public static void widgetsAnimation(){
        for( Widget w : WidgetList){
            if (w instanceof hasAnimation animationHolder) {
                animationHolder.Animation();
            }
        }
    }

}
