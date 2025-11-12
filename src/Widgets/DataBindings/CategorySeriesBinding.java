package Widgets.DataBindings;

import VData.VData;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.chart.XYChart;

public class CategorySeriesBinding extends AbstractBinding<XYChart.Series<String, Number>> {

    private StringProperty name = new SimpleStringProperty("Default");

    private final ChangeListener<Object> dataListener = (obs, oldVal, newVal) -> {
        if (newVal instanceof Number number) {
            runFX(() -> {
                XYChart.Data<String, Number> existing = null;
                for (XYChart.Data<String, Number> data : target.getData()) {
                    if (data.getXValue().equals(name.get())) {
                        existing = data;
                        break;
                    }
                }
                if (existing == null) {
                    target.getData().add(new XYChart.Data<>(name.get(), number));
                } else {
                    existing.setYValue(number);
                }
            });
        }
    };

    public CategorySeriesBinding(XYChart.Series<String, Number> series) {
        super(series);

    }

    @Override
    protected void onBind(VData newData) {
        newData.valuePropertyForListeners().addListener(dataListener);
    }

    @Override
    protected void onUnbind(VData oldData) {
        oldData.valuePropertyForListeners().removeListener(dataListener);
    }

    @Override
    protected void onValueChanged(Object newValue) {
        // non utilisé
    }

    public String getName(){
        return name.get();
    }
    public void setName(String n){
        name.set(n);
    }
}
