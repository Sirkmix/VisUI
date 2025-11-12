package Widgets;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import Model.Model;
import Model.Utils;
import Serial.SerialPorts;
import data_menu.GroupDataMenu;
import data_menu.SpinnerDataMenu;
import data_menu.StringDataMenu;
import data_menu.TableViewDataMenu;
import data_menu.ColorDataMenu;
import data_menu.DropdownDataMenu;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.util.StringConverter;
import VData.VData;
import Widgets.DTO.BarChartDTO;
import Widgets.DTO.WidgetDTOInterface;
import Widgets.DataBindings.CategorySeriesBinding;
import Widgets.DataBindings.SeriesBinding;

public class BarChartWidget extends Widget{

    private static final int MAX_DATA_SERIES = 10;

    private CategoryAxis xAxis = new CategoryAxis();
    private NumberAxis yAxis = new NumberAxis();

    private BarChart barChart = new BarChart(xAxis,yAxis);
    private ArrayList<CategorySeriesBinding> seriesBindings = new ArrayList<CategorySeriesBinding>();
    private XYChart.Series<String, Number> dataSerie = new XYChart.Series<String, Number>();
    private ObservableList<Color> colorList = Model.getDefaultColorList();

    private VBox ChartVBox;

    public void cloneFrom(BarChartWidget other) {
        super.cloneFrom(other);

        this.seriesBindings = new ArrayList<>();
        for (CategorySeriesBinding binding : other.seriesBindings) {
            CategorySeriesBinding copy = new CategorySeriesBinding(this.dataSerie);
            copy.setName(binding.getName());
            copy.setVData(binding.getVData());
            this.seriesBindings.add(copy);
        }

    }

    @Override
    public BarChartWidget clone() {
        BarChartWidget copy = new BarChartWidget();
        copy.cloneFrom(this);
        return copy;
    }

    public void buildUI(){

        super.buildUI();

        this.xAxis = new CategoryAxis(); 
        this.yAxis = new NumberAxis();


        this.barChart = new BarChart(this.xAxis,this.yAxis);

        this.dataSerie = new XYChart.Series<>();
        this.barChart.getData().add(dataSerie);


        this.ChartVBox = new VBox();
        this.vbox.getChildren().add(this.ChartVBox);
        this.ChartVBox.getChildren().add(this.barChart);

        this.ChartVBox.setPrefWidth(dimension[2] * Model.getCellSize());
        this.ChartVBox.setPrefHeight(dimension[3] * Model.getCellSize() - titleHeight - Model.getCellGap());

        VBox.setVgrow(ChartVBox, Priority.ALWAYS);

        this.barChart.setMaxWidth(dimension[2] * Model.getCellSize());
        this.barChart.setMaxHeight(dimension[3] * Model.getCellSize()-titleHeight);
        VBox.setVgrow(this.barChart, Priority.ALWAYS);

    }


    public BarChartWidget(){

        this.type = "BarChart";
        System.out.println("ici barchart");

        buildUI();
    }

    @Override
    public void setWidget(int[] selection) {
        super.setWidget(selection);
    
        int cellSize = Model.getCellSize();
        int titleHeight = 25;
    
        double width = selection[2] * cellSize;
        double height = selection[3] * cellSize - titleHeight;
    
        if (isPreviewMode) {
            int maxWidth = 740;
            int maxHeight = 480;
    
            width = Math.min(width, maxWidth);
            height = Math.min(height, maxHeight - titleHeight);
    
            VBox.setVgrow(ChartVBox, Priority.NEVER);
            VBox.setVgrow(barChart, Priority.NEVER);
    
            ChartVBox.setPrefSize(width, height);
            ChartVBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            ChartVBox.setMinSize(0, 0);
    
            barChart.setPrefSize(width, height);
            barChart.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            barChart.setMinSize(0, 0);
    
        } else {
    
            VBox.setVgrow(ChartVBox, Priority.ALWAYS);
            VBox.setVgrow(barChart, Priority.ALWAYS);
    
            ChartVBox.setMinSize(0, 0);
            ChartVBox.setPrefHeight(height);
            ChartVBox.setPrefWidth(width);
    
            barChart.setMinSize(0, 0);
            barChart.setPrefHeight(height);
            barChart.setPrefWidth(width);
    
            ChartVBox.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            barChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }
    }

    @Override
    public void setDataMenu(){
        super.setDataMenu();

        int spinValue = 1; // default modify if we get existant widget
        if( seriesBindings.size() > 0 ){
            spinValue = seriesBindings.size();
        }

        SpinnerDataMenu nDataSet = new SpinnerDataMenu();
        nDataSet.setName("Number of data set");
        nDataSet.setUID("NBData");
        nDataSet.setIntegerValueFactory( new SpinnerValueFactory.IntegerSpinnerValueFactory( 1 , MAX_DATA_SERIES, spinValue, 1) );
        nDataSet.getSpinner().getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            setDataSet(); 
        });
        Model.getWidgetCreatorPanel().addDataMenu( nDataSet );

        GroupDataMenu DataSetGroup = new GroupDataMenu();
        DataSetGroup.setName("Data Set");
        DataSetGroup.setUID("DataSetGroup");
        Model.getWidgetCreatorPanel().addDataMenu( DataSetGroup );
        setDataSet();

    }

    public void setDataSet(){

        int nToShow = ((SpinnerDataMenu) Model.getDataMenuByUID("NBData")).getIntValue();

        int nActual = ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).getDataMenuList().size();

        

        // remove if too data set
        if( nToShow < nActual ){
            for( int i = 0 ; i < nActual ; i++ ){
                if( i+1 > nToShow){
                    ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).removeLastDataMenu();


                    if (!seriesBindings.isEmpty()) {
                        seriesBindings.removeLast();
                    }
                }
            }
        }

        // add data set
        if( nToShow > nActual || nActual == 0 ){ // nShow = 0 for existing widget, we have to add data set for existing data

            boolean widgetExist = false;
            if( nActual == 0  ){
                widgetExist = true;
            }

            for( int i = 0 ; i < nToShow ; i++ ){
                if( i+1 > nActual ){

                    final int finalI = i; // to be used in lambda listener

                    GroupDataMenu group = new GroupDataMenu();
                    group.setName("Set " + (i+1) );
                    ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).addDataMenu(group);

                    CategorySeriesBinding binding = new CategorySeriesBinding(dataSerie);
                    seriesBindings.add(binding);

                    StringDataMenu setName = new StringDataMenu();
                    setName.setName("Set Name" );
                    if( seriesBindings.size() > i ){
                        setName.setString(seriesBindings.get(i).getName());
                    }else{
                        setName.setString( "Set " + (i+1) );
                    }
                    
                    
                    setName.setUID("SeriesName"+(i+1));
                    setName.getUserEntry().textProperty().addListener((obs, oldValue, newValue) -> {
                        setSeriesName(newValue,finalI);
                    });
                    group.addDataMenu(setName);


                    TableViewDataMenu setVData = new TableViewDataMenu();
                    setVData.setName("VData");
                    setVData.setComboBoxValues("type", VData.typeList );
                    setVData.setComboBoxValues("comPort", SerialPorts.getCOMPortsList() );
                    setVData.setObservableList( Model.getVDataList() , VData.class );
                    setVData.addDeleteColumn();
                    setVData.setUserEntryVisible();
                    setVData.getUserEntry().valueProperty().addListener((obs, oldValue, newValue) -> {
                        setVData( (VData) setVData.getUserEntry().getValue(),finalI);
                    });
                    if(widgetExist && seriesBindings.get(finalI).getVData() != null ){
                        setVData.setUserEntry( seriesBindings.get(finalI).getVData() );
                    }
                    group.addDataMenu(setVData);

                }
            }

        }

        setColorStyle();

    }

    public void setColor( Color color , int index ){
        colorList.set(index, color);

        setColorStyle();
    }


    public void setColorStyle(){
        /*
         *  TODO
        */
    }


    public void setSeriesName(String name , int index){
        if (index < seriesBindings.size()) {
            seriesBindings.get(index).setName(name);
        }
    }

    public void setVData( VData vdata , int index){
        seriesBindings.get(index).setVData(vdata);
    }

    public void showInfo(){
        super.showInfo();

        System.out.println("-----");
        System.out.println("series binding number : " + seriesBindings.size());
        
    }

    protected void fillDTO(BarChartDTO dto) {
        super.fillDTO(dto);

        // series name
        dto.seriesNames = seriesBindings.stream().map(CategorySeriesBinding::getName).toList();

        // series vdata
        dto.vdataIds = seriesBindings.stream().map(binding -> binding.getVData() != null ? binding.getVData().getId() : null).toList();
    }
    protected void fillFromDTO(BarChartDTO dto) {
        super.fillFromDTO(dto);

        // load series binding (create series, set name and link to vdata)
        if (dto.vdataIds != null) {
            for (int i = 0; i < dto.vdataIds.size(); i++) {

                CategorySeriesBinding categoryBinding = new CategorySeriesBinding(dataSerie);

                categoryBinding.setName(dto.seriesNames.get(i));

                VData vdata = Model.getVDataByID(dto.vdataIds.get(i));
                if (vdata != null) {
                    categoryBinding.setVData(vdata);
                    seriesBindings.add(categoryBinding);
                }

            }
        }
        
    }

    @Override
    public WidgetDTOInterface toDTO() {
        BarChartDTO dto = new BarChartDTO();
        fillDTO(dto);
        return dto;
    }


    public static BarChartWidget fromDTO(BarChartDTO dto) {
        BarChartWidget barChart = new BarChartWidget(); 
        barChart.fillFromDTO(dto);  
        return barChart;
    }
    
}
