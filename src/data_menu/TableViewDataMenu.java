package data_menu;


import java.lang.reflect.Type;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import Model.Debug;
import Model.Model;
import Model.Utils;
import VData.VData;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Callback;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;

public class TableViewDataMenu<T> extends DefaultDataMenu{

    int nameWidth = 100;

    Label name = new Label("");

    HBox titledHeader = new HBox();

    ComboBox<T> userEntry;

    int userEntryMinWidth = 200;

    TitledPane titledPane;



    private TableView<T> tableView = new TableView<>();

    private Set<String> excludedFields = new HashSet<>();
    private Map<String, List<String>> comboBoxValues = new HashMap<>();
    private List<TableViewColumnDescriptor<T, ?>> columnDescriptors = new ArrayList<>();

    private ObservableList<T> items;
    private Class<T> cls;

    public TableViewDataMenu(){
        tableView.setEditable(true);

        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY); 
        tableView.getStyleClass().add("data-menu-table-view");

        type = "TableView";

        // set header
        titledHeader.setSpacing(10);
        titledHeader.setAlignment(Pos.CENTER_LEFT);

        name.setMinWidth(nameWidth);

        userEntry = new ComboBox<>();
        userEntry.setVisible(false);
        userEntry.setMinWidth(userEntryMinWidth);
        userEntry.getStyleClass().add("data-menu-combobox");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        titledHeader.getChildren().addAll(name, spacer, userEntry);
        HBox.setHgrow(userEntry, Priority.ALWAYS);


        // tableview

        VBox vbox = new VBox();
        titledPane = new TitledPane("",vbox);
        titledPane.setExpanded(false);
        titledPane.setGraphic(titledHeader);
        titledPane.getStyleClass().add("data-menu-titledpane");
        getChildren().add(titledPane);

        HBox.setHgrow(titledPane, Priority.ALWAYS);

        vbox.setPadding(new Insets(0,0,0,0));

        vbox.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(vbox, Priority.ALWAYS);

        // --- add new line
        Button addLine = new Button("Add");
        addLine.getStyleClass().add("simpleButton");
        
        addLine.setOnAction(e -> {
            try {
                Method factoryMethod = cls.getMethod("createDefault");
                T newInstance = (T) factoryMethod.invoke(null);
                items.add(newInstance);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        ScrollPane scrollPane = new ScrollPane(tableView);
        scrollPane.setFitToWidth(true); 
        scrollPane.setPannable(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        vbox.setPadding(new Insets(5));

        //tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.setPrefWidth(Region.USE_COMPUTED_SIZE);
        tableView.setMinWidth(Region.USE_PREF_SIZE);

        vbox.getChildren().addAll(scrollPane, addLine);
    }


    public void excludeField(String fieldName) {
        excludedFields.add(fieldName);
    }

    public void setComboBoxValues(String fieldName, List<String> values) {
        comboBoxValues.put(fieldName, values);
    }

    public void setObservableList(ObservableList<T> items, Class<T> cls) {

        this.items = items;
        this.cls = cls;

        userEntry.getItems().clear();
        userEntry.setItems(items);

        // show data in combobox dynamically for the name
        userEntry.setCellFactory(cb -> new ListCell<>() {
            private ChangeListener<String> nameListener = null;
            private StringProperty currentProperty = null;

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                // to prevent leak memory
                if (currentProperty != null && nameListener != null) {
                    currentProperty.removeListener(nameListener);
                }

                currentProperty = null;
                nameListener = null;

                if (empty || item == null) {
                    setText(null);
                } else {
                    try {
                        Method getNameMethod = getMethod(item, "getName");
                        Method namePropertyMethod = getMethod(item, "nameProperty");

                        if (getNameMethod != null && namePropertyMethod != null) {
                            Object propObj = namePropertyMethod.invoke(item);
                            if (propObj instanceof StringProperty prop) {
                                setText(prop.get());
                                currentProperty = prop;
                                nameListener = (obs, oldVal, newVal) -> setText(newVal);
                                prop.addListener(nameListener);
                            } else {
                                setText(getNameMethod.invoke(item).toString());
                            }
                        } else if (getNameMethod != null) {
                            setText(getNameMethod.invoke(item).toString());
                        } else {
                            setText(item.toString());
                        }
                    } catch (Exception e) {
                        setText(item.toString());
                    }
                }
            }
        });

        // update dynamically the cell who show the selected item
        userEntry.setButtonCell(userEntry.getCellFactory().call(null));


        tableView.getItems().clear();
        tableView.getColumns().clear();
        columnDescriptors.clear();

        for (Field field : cls.getDeclaredFields()) {
            String fieldName = field.getName();

            if (excludedFields.contains(fieldName)) continue;

            try {
                Method propertyMethod = cls.getMethod(fieldName + "Property");

                Class<?> propertyType = propertyMethod.getReturnType();
                Class<?> setterParamType;


                // for the case ObjectProperty<T>, because get T is not easy
                if (propertyType.getSimpleName().contains("ObjectProperty")) {
                    Type genericReturnType = propertyMethod.getGenericReturnType();

                    if (genericReturnType instanceof ParameterizedType parameterizedType) {
                        Type actualType = parameterizedType.getActualTypeArguments()[0];
                    
                        if (actualType instanceof Class<?> actualClass) {
                            setterParamType = actualClass;
                        } else if (actualType instanceof ParameterizedType innerParamType) {
                            Type rawType = innerParamType.getRawType();
                            setterParamType = (rawType instanceof Class<?> rawClass && rawClass.equals(Class.class))
                                ? Class.class
                                : Object.class; // if object type is class<?> return class.class else return object.class
                        } else {
                            setterParamType = Object.class;
                        }
                    } else {
                        setterParamType = Object.class;
                    }



                } else {
                    setterParamType = switch (propertyType.getSimpleName()) {
                        case "StringProperty" -> String.class;
                        case "IntegerProperty" -> Integer.class;
                        case "DoubleProperty" -> Double.class;
                        case "FloatProperty" -> Float.class;
                        case "BooleanProperty" -> Boolean.class;
                        default -> Object.class;
                    };
                }
                
                boolean isBool = propertyType.getSimpleName().equals("BooleanProperty");


                Method setterMethod = cls.getMethod("set" + capitalize(fieldName), setterParamType);


                Function<T, ObservableValue<String>> propertyFunc = t -> {
                    try {
                        return (ObservableValue<String>) propertyMethod.invoke(t);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                };

                BiConsumer<T, Object> setterFunc = (t, val) -> {
                    try {
                        Object convertedValue;

                        if( setterParamType == Class.class ){
                            convertedValue = val; // nothing to do if we return class like integer.class
                        } else if (val instanceof String stringVal) {
                            convertedValue = switch (setterParamType.getSimpleName()) {
                                case "Integer" -> Integer.parseInt(stringVal);
                                case "Double" -> Double.parseDouble(stringVal);
                                case "Float" -> Float.parseFloat(stringVal);
                                case "Boolean" -> Boolean.parseBoolean(stringVal);
                                case "String" -> stringVal;
                                default -> stringVal;
                            };
                        } else {
                            convertedValue = val; // fallback
                        }

                
                        setterMethod.invoke(t, convertedValue);
                
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                };

                boolean isEditable = true;

                ObservableList<String> comboValues = null;
                if (comboBoxValues != null && comboBoxValues.get(fieldName) != null) {
                    comboValues = FXCollections.observableArrayList(comboBoxValues.get(fieldName));
                }


                // create each column
                TableViewColumnDescriptor<T, Object> descriptor = new TableViewColumnDescriptor<>(
                    capitalize(fieldName),
                    (Function<T, ObservableValue<Object>>) t -> { // property
                        try {
                            return (ObservableValue<Object>) propertyMethod.invoke(t);
                        } catch (Exception e) {
                            e.printStackTrace();
                        return null;
                        }
                    },
                    (BiConsumer<T, Object>) setterFunc,
                    isEditable,
                    comboValues != null ? FXCollections.observableArrayList(comboValues) : null,
                    isBool
                );

                columnDescriptors.add(descriptor);
                tableView.getColumns().add(descriptor.buildColumn());

            } catch (NoSuchMethodException e) {
                // ignore fields without matching property or setter
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        tableView.setItems(items);
    }

    public void addDeleteColumn() {
        TableColumn<T, Void> colBtn = new TableColumn<>("Delete");
    
        Callback<TableColumn<T, Void>, TableCell<T, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<T, Void> call(final TableColumn<T, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("❌");
    
                    {
                        btn.getStyleClass().add("simpleButton");
                        btn.setStyle("-fx-text-fill: red;");
                        btn.setOnAction((e) -> {
                            T item = getTableView().getItems().get(getIndex());
                            items.remove(item);
                        });
                    }
    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btn);
                        }
                    }
                };
            }
        };
    
        colBtn.setCellFactory(cellFactory);
        tableView.getColumns().add(colBtn);
    }


    public void addImportColumn( String title, BiConsumer<T, File> onImport, Consumer<T> onClear, List<String> allowedExtensions ) {
        TableColumn<T, Void> importCol = new TableColumn<>(title);


        // define delete column
        importCol.setCellFactory(col -> new TableCell<>() {
            private final Button importButton = new Button("Import");
            private final Button clearButton = new Button("X");
            private final HBox hbox = new HBox(5, importButton, clearButton);

            {
                //importButton.setStyle("-fx-font-size: 14px; -fx-padding: 2 6;");
                //clearButton.setStyle("-fx-font-size: 14px; -fx-padding: 2 6;");

                getStyleClass().add("data-menu-table-row-cell");

                hbox.setAlignment(Pos.CENTER);

                importButton.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Choose file");

                    if (allowedExtensions != null && !allowedExtensions.isEmpty()) {
                        for (String ext : allowedExtensions) {
                            String cleanExt = ext.startsWith(".") ? ext.substring(1) : ext;
                            fileChooser.getExtensionFilters().add(
                                new FileChooser.ExtensionFilter(
                                    cleanExt.toUpperCase() + " files (*." + cleanExt + ")",
                                    "*." + cleanExt
                                )
                            );
                        }
                    } else {
                        fileChooser.getExtensionFilters().add(
                            new FileChooser.ExtensionFilter("All files", "*.*")
                        );
                    }

                    Window window = getTableView().getScene().getWindow();
                    File file = fileChooser.showOpenDialog(window);
                    if (file != null) {
                        onImport.accept(item, file);
                    }
                });

                clearButton.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    onClear.accept(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });

        importCol.setMinWidth(120);


        tableView.getColumns().add(importCol);

        if (tableView.getItems().isEmpty()) {
            System.err.println("[WARN] addImportColumn : no item in table, no import column can be created, you must load observable list BEFORE create import column.");
        }
    }


    private Method getMethod(Object obj, String name) {
        try {
            return obj.getClass().getMethod(name);
        } catch (Exception e) {
            return null;
        }
    }


    // set the first letter as a capital
    private String capitalize(String str) {
        return str.substring(0,1).toUpperCase() + str.substring(1);
    }

    public void setName(String n){
        name.setText(n);
    }

    public void setUserEntryVisible(){
        userEntry.setVisible(true);
    }

    public void setUserEntryHide(){
        userEntry.setVisible(false);
    }

    public ComboBox getUserEntry(){
        return userEntry;
    }

    public void setUserEntry(T entry) {
        if (items == null) {
            throw new IllegalStateException("Observable list is not set. Call setObservableList() first.");
        }
    
        if (!items.contains(entry)) {
            throw new IllegalArgumentException("The entry is not present in the observable list.");
        }
    
        userEntry.getSelectionModel().select(entry);
    }

    public void setColumnWidth(String field, int width) {
        for (TableColumn<T, ?> column : tableView.getColumns()) {
            String columnName = column.getText();
            if (columnName != null && columnName.equalsIgnoreCase(capitalize(field))) {
                column.setPrefWidth(width);
                column.setMinWidth(30); 
                column.setMaxWidth(Double.MAX_VALUE);
                break;
            }
        }
    }

    
}
