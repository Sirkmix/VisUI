package Widgets.DTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class ChartDTO extends WidgetDTO{

    public double xTimeData;

    public List<String> hexColorSetList;
    public List<String> seriesNames;
    public List<String> vdataIds;

    public ChartDTO() {
    }

    @Override
    @JsonIgnore
    public String getType() {
        return "Chart";
    }
}
