package VData;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class VDataDTO {
    
    public String id;
    public String name;
    public String type;
    public String expression;
    public String comPort; // we use id but we have to rebuild link between object
    public int DTSI;
    public int DTBL;


    @JsonIgnore
    public Class<?> getTypeClass() {
        return switch (type) {
            case "Integer" -> Integer.class;
            case "Float" -> Float.class;
            case "Double" -> Double.class;
            case "Boolean" -> Boolean.class;
            default -> throw new IllegalArgumentException("Unknown type : " + type);
        };
    }

    public void setTypeClass(Class<?> cls) {
        this.type = cls.getSimpleName(); 
    }

}
