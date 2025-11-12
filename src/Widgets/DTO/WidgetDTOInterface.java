package Widgets.DTO;

import com.fasterxml.jackson.annotation.*;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = WidgetDTO.class, name = "Widget"),
    @JsonSubTypes.Type(value = ChartDTO.class, name = "Chart")
})
public interface WidgetDTOInterface {
    String getType();
}
