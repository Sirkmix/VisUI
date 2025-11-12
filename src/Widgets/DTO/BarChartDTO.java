package Widgets.DTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class BarChartDTO extends WidgetDTO{
    
    public List<String> seriesNames;

    public List<String> vdataIds;


    public BarChartDTO(){}

    @Override
    @JsonIgnore
    public String getType() {
        return "BarChart";
    }
}
