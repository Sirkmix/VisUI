package Widgets;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

import Model.Model;
import Model.Debug;
import Model.Selector;
import Model.Utils;
import Serial.SerialPorts;
import VData.VData;
import VisUIController.VTab.VTab;
import Widgets.DTO.ChartDTO;
import Widgets.DTO.WidgetDTO;
import Widgets.DTO.WidgetDTOInterface;
import Widgets.DataBindings.SeriesBinding;
import Widgets.WidgetsBehavior.hasAnimation;
import data_menu.ColorDataMenu;
import data_menu.DropdownDataMenu;
import data_menu.GroupDataMenu;
import data_menu.SpinnerDataMenu;
import data_menu.StringDataMenu;
import data_menu.TableViewDataMenu;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.StringConverter;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;

public class ChartWidget extends Widget implements hasAnimation{

    private static final int MAX_DATA_SERIES = 10;
    private static final int MAX_DATA_AGE = 1000; // ms

    private DoubleProperty xTimeData = new SimpleDoubleProperty(30.0);

    private NumberAxis xAxis = new NumberAxis();
    private NumberAxis yAxis = new NumberAxis();

    private LineChart<Number, Number> chart;
    private ArrayList<SeriesBinding> seriesBindings = new ArrayList<SeriesBinding>();
    private ArrayList<XYChart.Series<Number, Number>> SeriesList = new ArrayList<XYChart.Series<Number, Number>>();
    private ObservableList<Color> colorList = Model.getDefaultColorList();


    private VBox ChartVBox;


    public void cloneFrom(ChartWidget other) {
        super.cloneFrom(other);

        this.xTimeData = new SimpleDoubleProperty(other.xTimeData.get());


        this.seriesBindings = new ArrayList<>(other.seriesBindings); 
        this.SeriesList = new ArrayList<>(other.SeriesList);        

        this.colorList = FXCollections.observableArrayList(other.colorList); 


        //Debug.print(SeriesList.size());
        for( int i = 0 ; i < SeriesList.size() ; i++ ){
            chart.getData().add(SeriesList.get(i));
        }

    }

    @Override
    public ChartWidget clone() {
        ChartWidget copy = new ChartWidget();
        copy.cloneFrom(this);
        return copy;
    }

    public void buildUI(){

        super.buildUI();

        this.xAxis = new NumberAxis(); 
        this.yAxis = new NumberAxis();

        this.xAxis.setAutoRanging(false);
        //this.xAxis.setLabel("Time (s)");

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

        this.xAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number object) {
                long millis = object.longValue();
                return timeFormat.format(new Date(millis));
            }
        
            @Override
            public Double fromString(String string) {
                return null; // not used
            }
        });


        this.chart = new LineChart<>(this.xAxis, this.yAxis);
        this.chart.setCreateSymbols(false);
        this.chart.setAnimated(false);
        this.chart.setMinSize(0, 0);
        this.chart.setPadding(new Insets(0, 20, 0, 0));


        this.ChartVBox = new VBox();
        this.vbox.getChildren().add(this.ChartVBox);
        this.ChartVBox.getChildren().add(this.chart);

        this.ChartVBox.setPrefWidth(dimension[2] * Model.getCellSize());
        this.ChartVBox.setPrefHeight(dimension[3] * Model.getCellSize() - titleHeight - Model.getCellGap());

        VBox.setVgrow(ChartVBox, Priority.ALWAYS);

        this.chart.setMaxWidth(dimension[2] * Model.getCellSize());
        this.chart.setMaxHeight(dimension[3] * Model.getCellSize()-titleHeight);
        VBox.setVgrow(this.chart, Priority.ALWAYS);

        // to delete old data periodically
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(MAX_DATA_AGE), e -> {
            for (SeriesBinding binding : this.seriesBindings) {
                binding.updateChart();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

    }

    public ChartWidget(){

        this.type = "Chart";
        System.out.println("ici chart");

         
        xTimeData.addListener((obs, oldVal, newVal) -> {
            int seconds = newVal.intValue();
            xAxis.setTickUnit(Math.max(1000, seconds * 1000 / 10)); // ~10 ticks max

            for( int i = 0 ; i < seriesBindings.size() ; i++ ){
                seriesBindings.get(i).setTimeDataProperty( xTimeData );
            }
        });

        xTimeData.set(xTimeData.get()); // to launch the listener function

        buildUI();
    }

    @Override
    public void initialize(){

        setColorStyle();

        chart.setPrefWidth(Model.getCellSize()*dimension[2]);
        chart.setPrefHeight(Model.getCellSize()*dimension[3]-titleHeight);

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
            VBox.setVgrow(chart, Priority.NEVER);
    
            ChartVBox.setPrefSize(width, height);
            ChartVBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            ChartVBox.setMinSize(0, 0);
    
            chart.setPrefSize(width, height);
            chart.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            chart.setMinSize(0, 0);
    
        } else {
    
            VBox.setVgrow(ChartVBox, Priority.ALWAYS);
            VBox.setVgrow(chart, Priority.ALWAYS);
    
            ChartVBox.setMinSize(0, 0);
            ChartVBox.setPrefHeight(height);
            ChartVBox.setPrefWidth(width);
    
            chart.setMinSize(0, 0);
            chart.setPrefHeight(height);
            chart.setPrefWidth(width);
    
            ChartVBox.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            chart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }
    }

    public void Animation() {
        long currentTime = System.currentTimeMillis();
        long lowerBound = currentTime - (long) xTimeData.get() * 1000L;

        xAxis.setLowerBound(lowerBound);
        xAxis.setUpperBound(currentTime);
        xAxis.setTickUnit(Math.max(1000, xTimeData.get() * 1000 / 10)); // ~10 ticks mark max
    }
    

    @Override
    public void setDataMenu(){
        super.setDataMenu();

        int spinValue = 1; // default modify if we get existant widget
        if( chart.getData().size() > 0 ){
            spinValue = chart.getData().size();
        }

        SpinnerDataMenu nDataSet = new SpinnerDataMenu();
        nDataSet.setName("Number of data set");
        nDataSet.setUID("NBData");
        nDataSet.setIntegerValueFactory( new SpinnerValueFactory.IntegerSpinnerValueFactory( 1 , MAX_DATA_SERIES, spinValue, 1) );
        nDataSet.getSpinner().getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            setDataSet(); 
        });
        Model.getWidgetCreatorPanel().addDataMenu( nDataSet );

        StringDataMenu timeDataMenu = new StringDataMenu();
        timeDataMenu.setString( String.valueOf(xTimeData.get()) );
        timeDataMenu.setName("X axis time range (s)");
        timeDataMenu.getUserEntry().textProperty().addListener((obs, oldValue, newValue) -> {
            xTimeData.set( Double.parseDouble(newValue) );
        });
        Model.getWidgetCreatorPanel().addDataMenu(timeDataMenu);

        GroupDataMenu DataSetGroup = new GroupDataMenu();
        DataSetGroup.setName("Data Set");
        DataSetGroup.setUID("DataSetGroup");
        Model.getWidgetCreatorPanel().addDataMenu( DataSetGroup );
        setDataSet();


        DropdownDataMenu keyDropdown = new DropdownDataMenu();
        keyDropdown.setName("key style");
        keyDropdown.addItem("key + last data");
        keyDropdown.addItem("key only");
        Model.getWidgetCreatorPanel().addDataMenu( keyDropdown );

        //Model.printDataMenuList();

    }

    public void setDataSet(){

        int nToShow = ((SpinnerDataMenu) Model.getDataMenuByUID("NBData")).getIntValue();

        int nActual = chart.getData().size();

        int nShow = ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).getDataMenuList().size();
        

        // remove if too data set
        if( nToShow < nActual ){
            for( int i = 0 ; i < nActual ; i++ ){
                if( i+1 > nToShow){
                    ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).removeLastDataMenu();


                    seriesBindings.removeLast();
                    SeriesList.removeLast();
                    chart.getData().removeLast();
                }
            }
        }

        // add data set
        if( nToShow > nActual || nShow == 0 ){ // nShow = 0 for existing widget, we have to add data set for existing data

            boolean widgetExist = false;
            if( nShow == 0 && nActual != nShow ){
                widgetExist = true;
            }

            for( int i = 0 ; i < nToShow ; i++ ){
                if( i+1 > nActual || nActual != nShow ){

                    XYChart.Series<Number, Number> series;

                    if (!widgetExist) {
                        series = new XYChart.Series<>();
                        series.setName("Data set " + (i + 1));
                        SeriesList.add(series);

                        SeriesBinding binding = new SeriesBinding(series);
                        binding.setTimeDataProperty(xTimeData);
                        seriesBindings.add(binding);

                        chart.getData().add(series);
                    } else {
                        SeriesBinding binding = seriesBindings.get(i);
                        
                        binding.setTimeDataProperty(xTimeData);

                        series = SeriesList.get(i);
                    }


                    final int finalI = i; // to be used in lambda listener

                    GroupDataMenu group = new GroupDataMenu();
                    group.setName("Set " + (i+1) );
                    ((GroupDataMenu) Model.getDataMenuByUID("DataSetGroup")).addDataMenu(group);

                    StringDataMenu setName = new StringDataMenu();
                    setName.setName("Set Name" );
                    if(!widgetExist){
                        setName.setString(series.getName());
                    }else{
                        setName.setString( SeriesList.get(i).getName() );
                    }
                    
                    setName.setUID("SeriesName"+(i+1));
                    setName.getUserEntry().textProperty().addListener((obs, oldValue, newValue) -> {
                        setSeriesName(newValue,finalI);
                    });
                    group.addDataMenu(setName);

                    ColorDataMenu setColor = new ColorDataMenu();
                    setColor.setName("Set Color" );
                    setColor.setColor( colorList.get(finalI) );
                    setColor.getUserEntry().textProperty().addListener((obs, oldValue, newValue) -> {
                        setColor( Color.web(newValue) ,finalI);
                    });
                    group.addDataMenu(setColor);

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
        int n = chart.getData().size();

        String style = "";
        
        for( int i = 0 ; i < n ; i++ ){

            Node line = SeriesList.get(i).getNode().lookup(".chart-series-line");

            line.setStyle("-fx-stroke: " + Utils.toHexString( colorList.get(i) ) + "; -fx-stroke-width: 1px; -fx-effect: null;");

            style = style + "CHART_COLOR_" + (i+1) + ": " + Utils.toHexString( Model.getDefaultColor(i) ) + ";";
            
        }



        chart.setStyle(style);
    }

    public void setSeriesName(String name , int index){
        SeriesList.get(index).setName(name);
    }

    public void setVData( VData vdata , int index){
        seriesBindings.get(index).setVData(vdata);
    }

    public void showInfo(){
        super.showInfo();

        System.out.println("-----");
        System.out.println("time data : " + xTimeData.get());
        System.out.println("series number : " + SeriesList.size());
        System.out.println("series binding number : " + seriesBindings.size());
        
    }

    protected void fillDTO(ChartDTO dto) {
        super.fillDTO(dto);

        dto.xTimeData = this.xTimeData.get();

        // series color
        dto.hexColorSetList = colorList.stream().map(Utils::toHexString).toList();
        // series name
        dto.seriesNames = SeriesList.stream().map(XYChart.Series::getName).toList();
        // series vdata
        dto.vdataIds = seriesBindings.stream().map(binding -> binding.getVData() != null ? binding.getVData().getId() : null).toList();
    }
    protected void fillFromDTO(ChartDTO dto) {
        super.fillFromDTO(dto);

        this.xTimeData.set( dto.xTimeData );

        if (dto.hexColorSetList != null) {
            this.colorList = FXCollections.observableArrayList(
                dto.hexColorSetList.stream().map(Utils::fromHexString).toList());
        }

        // load series (create series, set name and link to vdata)
        if (dto.seriesNames != null) {
            for (int i = 0; i < dto.seriesNames.size(); i++) {
                XYChart.Series<Number, Number> series = new XYChart.Series<>();
                series.setName(dto.seriesNames.get(i));
                SeriesList.add(series);
                SeriesBinding binding = new SeriesBinding(series);
                binding.setTimeDataProperty( xTimeData );

                VData vdata = Model.getVDataByID(dto.vdataIds.get(i));
                if (vdata != null) {
                    binding.setVData(vdata);
                }

                seriesBindings.add(binding);
                chart.getData().add(SeriesList.get(i));
            }
        }

    }

    @Override
    public WidgetDTOInterface toDTO() {
        ChartDTO dto = new ChartDTO();
        fillDTO(dto);
        return dto;
    }


    public static ChartWidget fromDTO(ChartDTO dto) {
        ChartWidget chart = new ChartWidget(); 
        chart.fillFromDTO(dto);  
        return chart;
    }
    
}
