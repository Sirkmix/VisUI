package Serial;

import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fazecast.jSerialComm.*;

import VData.BitExtractor;
import VData.VData;
import VisUIController.VTab.VTab;
import VisUIController.VTab.VTabDTO;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleObjectProperty;


public class COMPort implements Runnable {

    private static final int nFakeDataBytes = 32;
    private static final int delayFakeData = 2000; // ms

    private static final int DEFAULT_BAUDRATE = 9600;
    private static final int DEFAULT_NUMDATABITS = 8;
    private static final int DEFAULT_BUFFER_SIZE = 1024;

    public static final int NAME_COLUMN_WIDTH = 150;

    public static final List<String> stopBitsList = List.of("1","1.5","2");
    public static final List<String> parityList = List.of("No parity","Odd","Even","Mark (Always 1)","Space (Allways 0)");

    private String id;

    private StringProperty name = new SimpleStringProperty(""); // name give by user, like myCom
    private StringProperty portName = new SimpleStringProperty(""); // name of the com, like COM12
    private ObjectProperty<SerialPort> serialPort = new SimpleObjectProperty<SerialPort>();
    private IntegerProperty baudrate = new SimpleIntegerProperty(DEFAULT_BAUDRATE);
    private IntegerProperty numDataBits = new SimpleIntegerProperty(DEFAULT_NUMDATABITS);
    private StringProperty stopBits = new SimpleStringProperty(stopBitsList.getFirst());
    private StringProperty parity = new SimpleStringProperty(parityList.getFirst());

    private long timeID;

    private byte[] lastFrame;

    private ObservableList<VData> vdataLinkList = FXCollections.observableArrayList();

    
    private InputStream inputStream;
    private OutputStream outputStream;
    private Thread readThread;
    private volatile boolean running;

    private BooleanProperty isCustom = new SimpleBooleanProperty(false);


    private volatile boolean importing = false;
    private Thread importThread;
    private File importFile;

    public COMPort(String portName) {
        this(portName,false);
    }

    public COMPort(String portName, boolean isCustom) {

        this.id = UUID.randomUUID().toString();

        this.portName.set(portName);
        this.serialPort.set(SerialPort.getCommPort(portName));
        this.inputStream = serialPort.get().getInputStream();
        this.outputStream = serialPort.get().getOutputStream();
        this.running = false;

        this.isCustom.set(isCustom);

        startReading();
    }


    public COMPort(){
        this.id = UUID.randomUUID().toString();
    }


    public String getId() {
        return id;
    }

    public void startReading() {
        if (this.running) {
            System.out.println("Already running.");
            return;
        }

        this.running = true;
        this.readThread = new Thread(this);
        this.readThread.setDaemon(true); // to stop thread when closing app
        this.readThread.start();
    }

    @Override
    public void run() {
        byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
        Random random = new Random();
    
        while (running) {
            if (importing) {
                try {
                    Thread.sleep(100); // this thread is execute separately from the import thread
                } catch (InterruptedException e) {
                    break;
                }
            } else if (isCustom.get()) {
                byte[] fakeFrame = new byte[nFakeDataBytes];
                random.nextBytes(fakeFrame);
                onDataReceived(fakeFrame);
                try {
                    Thread.sleep(delayFakeData);
                } catch (InterruptedException e) {
                    break;
                }
            } else {
                try {
                    if (serialPort.get().isOpen() && inputStream.available() > 0) {
                        int numBytes = inputStream.read(buffer);
                        if (numBytes > 0) {
                            byte[] frame = Arrays.copyOf(buffer, numBytes);
                            onDataReceived(frame);
                        }
                    } else {
                        Thread.sleep(50);
                    }
                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void onDataReceived( byte[] dataFrame ){

        if( Arrays.equals( lastFrame , dataFrame ) ){

        }else{
            timeID = System.currentTimeMillis();
            lastFrame = dataFrame;

            // the expression is know by the vdata itself
            for (VData vdata : vdataLinkList) {
                vdata.setRealValue( BitExtractor.extractValue(dataFrame, vdata.getDTSI(), vdata.getDTBL(), vdata.getType() ));
            }
        }

    }


    public void stopReading() {
        this.running = false;
        if (readThread != null) {
            try {
                readThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendData(String data) throws IOException {
        if (outputStream != null) {
            outputStream.write(data.getBytes());
            outputStream.flush();
            System.out.println("Sent: " + data);
        }
    }

    public void close() throws IOException {
        stopReading();
        if (serialPort != null) {
            serialPort.get().closePort();
        }
    }

    public static COMPort createDefault() {
        COMPort com = new COMPort();
        com.setName("None");
        return com;
    }

    public void link(VData vdata){
        if (!vdataLinkList.contains(vdata)) {
            vdataLinkList.add(vdata);
        }
    }

    public void unlink(VData vdata) {
        vdataLinkList.remove(vdata);
    }


    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public String getPortName() { return portName.get(); }
    //public void setPortName(String value) { portName.set(value); }
    public StringProperty portNameProperty() { return portName; }

    public SerialPort getSerialPort() { return serialPort.get(); }
    public void setSerialPort(SerialPort value) { 
        serialPort.set(value);
        if( serialPort.get() != null ){
            serialPort.get().setBaudRate(baudrate.get());
            serialPort.get().setNumDataBits( numDataBits.get() );
            serialPort.get().setNumStopBits(stopBitsList.indexOf(value));
            serialPort.get().setParity(parityList.indexOf(value));
        }
     }
    public ObjectProperty<SerialPort> serialPortProperty() { return serialPort; }

    public Boolean getIsCustom() { return isCustom.get(); }
    public void setIsCustom(Boolean value) { isCustom.set(value); }
    public BooleanProperty isCustomProperty() { return isCustom; }

    public Integer getBaudrate() { return baudrate.get(); }
    public void setBaudrate(Integer value) { 
        baudrate.set(value);
        if( serialPort.get() != null ){
            serialPort.get().setBaudRate(baudrate.get());
        } 
     }
    public IntegerProperty baudrateProperty() { return baudrate; }

    public Integer getNumDataBits() { return numDataBits.get(); }
    public void setNumDataBits(Integer value) { 
        numDataBits.set(value); 
        if( serialPort.get() != null ){
            serialPort.get().setNumDataBits( numDataBits.get() );
        }  
    }
    public IntegerProperty numDataBitsProperty() { return numDataBits; }

    public String getStopBits() { return stopBits.get(); }
    public void setStopBits(String value) { 
        stopBits.set(value); 
        if( serialPort.get() != null ){
            serialPort.get().setNumStopBits(stopBitsList.indexOf(value));
        }  
    }
    public StringProperty stopBitsProperty() { return stopBits; }

    public String getParity() { return parity.get(); }
    public void setParity(String value) { 
        parity.set(value); 
        if( serialPort.get() != null ){
            serialPort.get().setParity(parityList.indexOf(value));
        } 
    }
    public StringProperty parityProperty() { return parity; }


    public void setImport(File file) {
        this.importFile = file;
        this.importing = true;

        importThread = new Thread(() -> {
            Pattern csvPattern = Pattern.compile("^([^,]+),(RX|TX),([0-9A-Fa-f]+)$");
            Pattern jsonPattern = Pattern.compile("\\{.*\"timestamp\"\\s*:\\s*\"([^\"]+)\",\\s*\"type\"\\s*:\\s*\"(RX|TX)\",\\s*\"data\"\\s*:\\s*\"([0-9A-Fa-f]+)\".*\\}");
            Pattern kvPattern = Pattern.compile(".*ts=([^\\s]+)\\s+type=(RX|TX)\\s+data=([0-9A-Fa-f]+).*");

            while (importing) {
                try (BufferedReader reader = new BufferedReader(new FileReader(importFile))) {
                    String line;
                    long previousTimestamp = -1;

                    while (importing && (line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;

                        String timestampStr = null;
                        String type = null;
                        String frameStr = null;

                        Matcher m;

                        // Format CSV
                        m = csvPattern.matcher(line);
                        if (m.matches()) {
                            timestampStr = m.group(1);
                            type = m.group(2);
                            frameStr = m.group(3);
                        }

                        // Format JSON
                        else if ((m = jsonPattern.matcher(line)).matches()) {
                            timestampStr = m.group(1);
                            type = m.group(2);
                            frameStr = m.group(3);
                        }

                        // Format KV log style
                        else if ((m = kvPattern.matcher(line)).matches()) {
                            timestampStr = m.group(1);
                            type = m.group(2);
                            frameStr = m.group(3);
                        }

                        // pass to next line if format unknown
                        if (timestampStr == null || frameStr == null) continue;

                        try {
                            long currentTimestamp = parseTimestampMillis(timestampStr);

                            if (previousTimestamp != -1) {
                                long delay = currentTimestamp - previousTimestamp;
                                if (delay > 0) Thread.sleep(delay);
                            }
                            previousTimestamp = currentTimestamp;

                            byte[] frame = hexStringToByteArray(frameStr);
                            onDataReceived(frame);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    break;
                }
            }
        });

        importThread.setDaemon(true);
        importThread.start();
    }

    public void resetImport() {
        this.importing = false;
        if (importThread != null) {
            try {
                importThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        this.importFile = null;
    }

    private long parseTimestampMillis(String dateTimeStr) throws Exception {
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        java.time.LocalDateTime dateTime = java.time.LocalDateTime.parse(dateTimeStr, formatter);
        return java.time.ZonedDateTime.of(dateTime, java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }


    // Data Transfer Object

    public COMPortDTO toDTO() {
        COMPortDTO dto = new COMPortDTO();
        dto.id = id;
        dto.name = name.get();
        dto.portName = portName.get();
        dto.baudrate = baudrate.get();
        dto.numDataBits = numDataBits.get();
        dto.stopBits = stopBits.get();
        dto.parity = parity.get();
        return dto;
    }

    public static COMPort fromDTO(COMPortDTO dto) {
        COMPort comPort = new COMPort(dto.portName);
        comPort.id = dto.id;
        comPort.name.set(dto.name);
        comPort.baudrate.set(dto.baudrate);
        comPort.numDataBits.set(dto.numDataBits);
        comPort.stopBits.set(dto.stopBits);
        comPort.parity.set(dto.parity);
        return comPort;
    }

}

