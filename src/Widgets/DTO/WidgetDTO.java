package Widgets.DTO;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class WidgetDTO implements WidgetDTOInterface {
    public String name;
    public String id;
    public String subType;

    public String vTab;

    public int[] dimension = {0,0,0,0};

    public WidgetDTO() {}

    @Override
    @JsonIgnore
    public String getType() {
        return "Widget";
    }
}
