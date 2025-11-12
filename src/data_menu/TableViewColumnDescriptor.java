package data_menu;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.property.BooleanProperty;
import javafx.beans.value.ObservableValue;

import java.io.File;
import java.lang.reflect.Method;
import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;

public class TableViewColumnDescriptor<T, V> {
    private String title;
    private Function<T, ObservableValue<V>> property;
    private BiConsumer<T, V> setter;
    private boolean editable;
    private ObservableList<?> comboBoxList;
    private boolean isBool;

    public TableViewColumnDescriptor(String title, Function<T, ObservableValue<V>> property,
                            BiConsumer<T, V> setter, boolean editable, ObservableList<?> comboBoxList, boolean isBool) {
        this.title = title; // column name
        this.property = property; // variable property like "StringProperty"
        this.setter = setter; // function to change the value if edit by user
        this.editable = editable; // is editable
        this.comboBoxList = comboBoxList; // optional, list of element for the combobox
        this.isBool = isBool; // used for boolean property
    }

    public TableViewColumnDescriptor(String title, Function<T, ObservableValue<V>> property,
                            BiConsumer<T, V> setter, boolean editable, ObservableList<?> comboBoxList) {
        this( title , property , setter , editable , comboBoxList, false );
    }

    public TableViewColumnDescriptor(String title, Function<T, ObservableValue<V>> property,
                            BiConsumer<T, V> setter, boolean editable) {
        this( title , property , setter , editable , null , false);
    }

    
    public TableColumn<T, V> buildColumn() {
        TableColumn<T, V> col = new TableColumn<>(title);
        col.setCellValueFactory(cellData -> property.apply(cellData.getValue()));

        if (editable) {
            col.setEditable(true);


            if (isBool) { // case with checkbox for boolean
                TableColumn<T, Boolean> boolCol = (TableColumn<T, Boolean>) col;
            
                boolCol.setCellFactory(tc -> new javafx.scene.control.cell.CheckBoxTableCell<>(
                    index -> {
                        T item = tc.getTableView().getItems().get(index);
                        return (ObservableValue<Boolean>) property.apply(item);
                    }
                ));
            
                boolCol.setEditable(true);
                boolCol.setOnEditCommit(event -> {
                    setter.accept(event.getRowValue(), (V) event.getNewValue());
                });
            
                return (TableColumn<T, V>) boolCol;
            }

            // case with combobox
            if (comboBoxList != null) {

                ObservableList<V> typedComboBoxList = (ObservableList<V>) comboBoxList;

                col.setCellFactory(ComboBoxTableCell.forTableColumn(new StringConverter<V>() {
                    @Override
                    public String toString(V object) {
                        if (object == null) return "";
                        // list of method to test on the object
                        String[] methodsToTest = {"getName", "getSystemPortName"};  
                        
                        for (String methodName : methodsToTest) {
                            try {
                                Method method = object.getClass().getMethod(methodName);
                                Object result = method.invoke(object);
                                
                                if (result != null) {
                                    return result.toString();
                                }
                            } catch (Exception e) {
                            }
                        }
                        return object.toString();
                    }
                
                    @Override
                    public V fromString(String string) {
                        if (!typedComboBoxList.isEmpty() && typedComboBoxList.get(0) instanceof Class<?>) {
                            for (V item : typedComboBoxList) {
                                if (((Class<?>) item).getSimpleName().equals(string)) {
                                    return item;
                                }
                            }
                        }
                        return (V) string; // fallback
                    }
                }, typedComboBoxList));


                col.setOnEditCommit(event -> setter.accept(event.getRowValue(), event.getNewValue()));

            } else { // default case with a textfield

                col.setCellFactory(TextFieldTableCell.forTableColumn(new StringConverter<>() {
                    @Override
                    public String toString(V object) {
                        return object == null ? "" : object.toString();
                    }

                    // useless for the moment
                    @Override
                    public V fromString(String string) {
                        return (V) string;
                    }
                }));
                col.setOnEditCommit(event -> setter.accept(event.getRowValue(), event.getNewValue()));
            }
        }

        return col;
    }


}

