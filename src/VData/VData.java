package VData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import Serial.COMPort;
import Serial.SerialPorts;
import VisUIController.VTab.VTab;
import VisUIController.VTab.VTabDTO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class VData {

    public static final List<Class<?>> typeList = List.of(Integer.class,Float.class,Double.class,Boolean.class);
    
    private StringProperty name = new SimpleStringProperty("");

    private ObjectProperty<Object> value = new SimpleObjectProperty<>();
    private ObjectProperty<Object> realValue = new SimpleObjectProperty<>();
    private StringProperty expression = new SimpleStringProperty("x");
    private Expression expressionObj;

    private ObjectProperty<Class<?>> type = new SimpleObjectProperty<>();

    private ObjectProperty<COMPort> comPort = new SimpleObjectProperty<COMPort>();

    private IntegerProperty DTSI = new SimpleIntegerProperty();
    private IntegerProperty DTBL = new SimpleIntegerProperty();

    private String id;

    private byte check = 0;

    public static final int NAME_COLUMN_WIDTH = 150;
    public static final int EXPRESSION_COLUMN_WIDTH = 200;
    public static final int TYPE_COLUMN_WIDTH = 150;
    public static final int COMPORT_COLUMN_WIDTH = 150;

    public VData( String name_ , String expression, Class<?> type_ , COMPort com, int dtSI , int dtBL ){

        id = UUID.randomUUID().toString();


        name.set(name_);
        setExpression(expression);
        type.set(type_);
        comPort.set(com);
        DTSI.set(dtSI);
        DTBL.set(dtBL);

        this.comPort.addListener((obs, oldVal, newVal) -> {
            if (oldVal != null) {
                oldVal.unlink(this);
            }
            if (newVal != null) {
                newVal.link(this);
            }
        });
    }



    public String getId() {
        return id;
    }
    public void setId(String id){
        this.id = id;
    }


    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public Object getValue() { return value.get(); }
    public void setValue(Object v) { value.set(v); }
    public ObjectProperty<Object> valuePropertyForListeners() { return value; }

    public String getExpression() { return expression.get(); }
    public void setExpression(String value) { 
        expression.set(value);
        expressionObj = ExpressionParser.buildExpression(this);
     }
    public StringProperty expressionProperty() { return expression; }

    public void evaluate(){
        value.set( ExpressionParser.evaluateExpression(this) );
        System.out.println( name.get() + "    " + value.get());
    }
    public Expression getExpressionObj(){
        return expressionObj;
    }
    public void setRealValue(Object v) { 
        realValue.set(v); 
        evaluate();
    }
    public Object getRealValue(){ return realValue.get(); }

    public Class<?> getType() { return type.get(); }
    public void setType(Class<?> value) { type.set(value); }
    public ObjectProperty<Class<?>> typeProperty() { return type; }

    public COMPort getComPort() { return comPort.get(); }
    public void setComPort(COMPort value) { comPort.set(value); }
    public ObjectProperty<COMPort> comPortProperty() { return comPort; }

    public Integer getDTSI() { return DTSI.get(); }
    public void setDTSI(Integer value) { DTSI.set(value); }
    public IntegerProperty DTSIProperty() { return DTSI; }

    public Integer getDTBL() { return DTBL.get(); }
    public void setDTBL(Integer value) { DTBL.set(value); }
    public IntegerProperty DTBLProperty() { return DTBL; }

    public static VData createDefault() {
        return new VData("newVData","x", Integer.class, new COMPort(), 0, 0);
    }


    // Data Transfer Object

    public VDataDTO toDTO() {
        VDataDTO dto = new VDataDTO();
        dto.id = id;
        dto.name = name.get();
        dto.setTypeClass(type.get());
        dto.comPort = comPort.get().getId();
        dto.expression = expression.get();
        dto.DTSI = DTSI.get();
        dto.DTBL = DTBL.get();

        return dto;
    }

    public static VData fromDTO(VDataDTO dto) {
        String comPortID = dto.comPort;
        //SerialPorts.getPortByID(comPortID); to get comport by id or null in case of error

        VData vdata = new VData(dto.name,dto.expression,dto.getTypeClass(),SerialPorts.getPortByID(comPortID),dto.DTSI,dto.DTBL);
        vdata.setId(dto.id);

        // to link to comport
        SerialPorts.getPortByID(comPortID).link(vdata);

        return vdata;
    }


}

// si check != check.comPort -> valeur différent -> on update
// garder en mémoire ici la liste des widget utilisant la données pour y lancer une fonction update
