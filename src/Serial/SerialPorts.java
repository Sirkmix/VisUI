package Serial;

import java.util.List;
import java.util.concurrent.*;

import com.fazecast.jSerialComm.SerialPort;

import VData.VData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SerialPorts {

    private static final SerialPorts INSTANCE = new SerialPorts();

    private static ObservableList<COMPort> portList = FXCollections.observableArrayList(); // port already defined

    private static ObservableList<SerialPort> availablePortList = FXCollections.observableArrayList(); // port available

    private SerialPorts(){};  // singleton
    static {
        COMPort defaultCom = new COMPort("");
        defaultCom.setName("None");
        portList.add(defaultCom);

        //getAvailablePorts();
    }

    public static SerialPorts getInstance(){
        return INSTANCE;
    }

    public static COMPort getPort(String portName) {
        for (COMPort port : portList) {
            if (port.getName().equals(portName)) {
                return port;
            }
        }
        return null;
    }

    public static COMPort getPortByID(String id) {
        for (COMPort port : portList) {
            if (port.getId().equals(id)) {
                return port;
            }
        }
        return null;
    }


    public static void closePort(String portName) throws Exception {
        COMPort comPort = getPort(portName);
        if (comPort != null) {
            comPort.close();
            portList.remove(comPort);
        }
    }

    public static void sendDataToPort(String portName, String data) throws Exception {
        COMPort comPort = getPort(portName);
        comPort.sendData(data);
    }


    public static void openPort(String portName){
        try{
            COMPort comPort = new COMPort(portName);
            portList.add(comPort);
            comPort.startReading();
        }catch(Exception e){}
        
    }

    public static ObservableList<COMPort> getCOMPortsList(){
        return portList;
    }

    public static void setCOMPortList( List<COMPort> list ){
        portList.clear();

        for( COMPort comPort : list){
            portList.add(comPort);
        }
    }

    public static ObservableList<SerialPort> getAvailablePortsList(){
        refreshPortList();
        return availablePortList;
    }



    public static void getAvailablePorts(){
        refreshPortList();

        for (SerialPort port : availablePortList) {
            System.out.println("Port : " + port.getSystemPortName());
        }
    }

    public static void refreshPortList(){
        availablePortList.clear();

        SerialPort[] ports = SerialPort.getCommPorts();
        for (SerialPort port : ports) {
            availablePortList.add(port);
        }
    }


}
