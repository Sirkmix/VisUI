package Panel;

import java.io.IOException;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import com.fazecast.jSerialComm.SerialPort;

import Model.Model;
import Serial.COMPort;
import Serial.SerialPorts;
import VData.VData;
import VisUIController.VTab.VTab;
import data_menu.DefaultDataMenu;
import data_menu.TableViewDataMenu;
import data_menu.DataMenuList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;


public class OptionsPanel extends Pane {

    @FXML
    private Pane root;

    @FXML
    private HBox MainHBox;

    @FXML
    private ListView listView;

    @FXML
    private HBox DataMenuHBox;

    DataMenuList dataMenuList;


    int ListViewWidth = 400;

    public OptionsPanel(){

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("OptionsPanel.fxml"));
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }

        root.setId("GeneralOptionsPanel");

        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
       });
       
       root.heightProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
       });

       // option list group
       listView.getItems().add("General options");
       listView.getItems().add("VData");
       listView.getItems().add("COM Port");
       listView.getItems().add("Tab");


       listView.setMinWidth(ListViewWidth);
       listView.setMaxWidth(ListViewWidth);
       listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                setToOption(newVal.toString());
            }
        });


        DataMenuHBox.getChildren().clear();

        dataMenuList = new DataMenuList();
        dataMenuList.setSize(DataMenuHBox.getWidth(),DataMenuHBox.getHeight());
        DataMenuHBox.getChildren().add( dataMenuList.asPane() );


        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
       });
       
       root.heightProperty().addListener((obs, oldVal, newVal) -> {
            setSize();
       });

    }

    public Pane asPane() {
        return root;
    }

    public void setSize(){
        MainHBox.setPrefWidth( root.getWidth());
        MainHBox.setPrefHeight( root.getHeight() );
    }

    private void setToOption(String option){

        dataMenuList.clear();

        if( option.equals("General options")){
        }

        if( option.equals("VData")){

            TableViewDataMenu VData_table = new TableViewDataMenu();
            VData_table.setName("VData");
            VData_table.setComboBoxValues("type", VData.typeList );
            VData_table.setComboBoxValues("comPort", SerialPorts.getCOMPortsList() );
            VData_table.setObservableList( Model.getVDataList() , VData.class );
            VData_table.setColumnWidth("name", VData.NAME_COLUMN_WIDTH);
            VData_table.setColumnWidth("expression", VData.EXPRESSION_COLUMN_WIDTH);
            VData_table.setColumnWidth("type", VData.TYPE_COLUMN_WIDTH);
            VData_table.setColumnWidth("comPort", VData.COMPORT_COLUMN_WIDTH);
            //VData_table.setUserEntryVisible();
            VData_table.addDeleteColumn();
            dataMenuList.addDataMenu(VData_table);
        }

        if( option.equals("COM Port")){

            TableViewDataMenu COMPort_table = new TableViewDataMenu();
            COMPort_table.setName("COM");
            COMPort_table.setComboBoxValues("stopBits", COMPort.stopBitsList );
            COMPort_table.setComboBoxValues("parity", COMPort.parityList );
            COMPort_table.setComboBoxValues("serialPort", SerialPorts.getAvailablePortsList() );
            COMPort_table.setObservableList( SerialPorts.getCOMPortsList() , COMPort.class );

            COMPort_table.addImportColumn(
                "Import",
                (item, file) -> { ((COMPort) item).setImport( (File) file); },
                item -> ((COMPort) item).resetImport(),
                List.of(".txt")
            );

            COMPort_table.setColumnWidth("name", COMPort.NAME_COLUMN_WIDTH);
            COMPort_table.addDeleteColumn();
            dataMenuList.addDataMenu(COMPort_table);
        }

        if( option.equals("Tab")){

            TableViewDataMenu VTab_table = new TableViewDataMenu();
            VTab_table.setName("VTab");
            VTab_table.setObservableList( Model.getVTabList() , VTab.class );
            VTab_table.addDeleteColumn();
            dataMenuList.addDataMenu(VTab_table);
        }

    }
    
}
