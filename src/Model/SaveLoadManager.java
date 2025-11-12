package Model;

import javax.swing.*;
import java.io.*;
import java.util.List;
import java.util.stream.Collectors;
import java.lang.reflect.Type;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import Serial.SerialPorts;
import VData.VData;
import VData.VDataDTO;
import Serial.COMPort;
import Serial.COMPortDTO;
import VisUIController.VTab.VTab;
import VisUIController.VTab.VTabDTO;
import Widgets.Widget;
import Widgets.DTO.WidgetDTO;
import Widgets.DTO.WidgetDTOFactory;
import Widgets.DTO.WidgetDTOInterface;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SaveLoadManager {
    
    private static final SaveLoadManager INSTANCE = new SaveLoadManager();

    private static final ObjectMapper mapper;

    static {
        mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT); 
        mapper.activateDefaultTyping(
            BasicPolymorphicTypeValidator.builder().allowIfSubType(Object.class).build(),
            ObjectMapper.DefaultTyping.NON_FINAL
        );
    }

    private SaveLoadManager(){}; // singleton
    public static SaveLoadManager getInstance(){
        return INSTANCE;
    }

    public static void save(){

        String toSave = getSave();

        createSaveFile( toSave );

    }

    public static void load() {

    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Charger un fichier JSON");

    int userSelection = fileChooser.showOpenDialog(null);

    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File file = fileChooser.getSelectedFile();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            SaveFileDTO saveData = mapper.readValue(reader, SaveFileDTO.class);

            if (saveData != null ) {
                // load data from save file

                // load vtab
                List<VTab> vtabList = saveData.VTabs.stream().map(VTab::fromDTO).collect(Collectors.toList());
                Model.setVTabList(vtabList);

                // load comport
                List<COMPort> comPortList = saveData.ComPorts.stream().map(COMPort::fromDTO).collect(Collectors.toList());
                SerialPorts.setCOMPortList(comPortList);

                // load vdata (must load comPort before to link it)
                List<VData> vdataList = saveData.VDatas.stream().map(VData::fromDTO).collect(Collectors.toList());
                Model.setVDataList(vdataList);

                // load widget
                //List<Widget> widgetList = saveData.Widgets.stream().map(dtoInterface -> Widget.fromDTO((WidgetDTO) dtoInterface)).collect(Collectors.toList());
                List<Widget> widgetList = saveData.Widgets.stream().map(WidgetDTOFactory::createFromDTO).collect(Collectors.toList());
                Model.setWidgetList(widgetList);

                JOptionPane.showMessageDialog(null, "Chargement réussi : " + vtabList.size() + " VTabs chargés.");
            } else {
                JOptionPane.showMessageDialog(null, "Fichier vide ou format invalide.");
            }

            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erreur lors du chargement : " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    private static void createSaveFile(String jsonText) {

        // Create file selector
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Nommer votre fichier");

        // filter .json file
        fileChooser.setSelectedFile(new File("save.json")); 
        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fichier = fileChooser.getSelectedFile();

            if (!fichier.getName().toLowerCase().endsWith(".json")) {
                fichier = new File(fichier.getAbsolutePath() + ".json");
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichier))) {
                writer.write(jsonText);
                JOptionPane.showMessageDialog(null, "Fichier créé : " + fichier.getAbsolutePath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erreur lors de la création du fichier : " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(null, "Création du fichier annulée.");
        }
    }

    public static String getSave(){

        SaveFileDTO saveData = new SaveFileDTO();

        // vtab
        ObservableList<VTab> vTabList = Model.getVTabList();
        saveData.VTabs = vTabList.stream().map(VTab::toDTO).collect(Collectors.toList());

        // com port
        ObservableList<COMPort> comPortList = SerialPorts.getCOMPortsList();
        saveData.ComPorts = comPortList.stream().map(COMPort::toDTO).collect(Collectors.toList());

        // vdata
        ObservableList<VData> vdataList = Model.getVDataList();
        saveData.VDatas = vdataList.stream().map(VData::toDTO).collect(Collectors.toList());

        // widget
        ObservableList<Widget> widgetList = Model.getWidgetList();
        saveData.Widgets = widgetList.stream().map(Widget::toDTO).collect(Collectors.toList());

        try {
            return mapper.writeValueAsString(saveData);
        } catch (IOException e) {
            e.printStackTrace();
            return "{}";
        }
    }

    


}
