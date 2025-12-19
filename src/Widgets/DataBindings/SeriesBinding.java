package Widgets.DataBindings;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import VData.VData;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;

public class SeriesBinding extends AbstractBinding<XYChart.Series<Number, Number>> {

    private final Queue<XYChart.Data<Number, Number>> queueData = new ConcurrentLinkedQueue<>();
    private ReadOnlyDoubleProperty xTimeDataProperty;

    private final ChangeListener<Object> dataListener = (obs, oldVal, newVal) -> {
        if (newVal instanceof Number number) {
            long timestamp = System.currentTimeMillis();
            queueData.add(new XYChart.Data<>(timestamp, number));
        }
    };

    public SeriesBinding(XYChart.Series<Number, Number> series) {
        super(series);
    }

    @Override
    protected void onBind(VData newData) {
        newData.valuePropertyForListeners().addListener(dataListener);
        target.getData().clear();
    }

    @Override
    protected void onUnbind(VData oldData) {
        oldData.valuePropertyForListeners().removeListener(dataListener);
    }

    @Override
    protected void onValueChanged(Object newValue) {
        // déjà géré dans dataListener
    }

    public void setTimeDataProperty(ReadOnlyDoubleProperty prop) {
        this.xTimeDataProperty = prop;
    }

    public void updateChart() {
        runFX(() -> {
            XYChart.Data<Number, Number> dataPoint;
            while ((dataPoint = queueData.poll()) != null) {
                target.getData().add(dataPoint);
            }
            if (xTimeDataProperty != null) deleteOldData();
        });
    }


    private void deleteOldData() {
        if (xTimeDataProperty == null) return;

        long maxDuration = (long) (xTimeDataProperty.get() * 1000);
        long now = System.currentTimeMillis();

        ObservableList<XYChart.Data<Number, Number>> data = target.getData();
        int removeCount = 0;

        for (XYChart.Data<Number, Number> d : data) {
            long age = now - d.getXValue().longValue();
            if (age > maxDuration) {
                Node n = d.getNode();
                if (n != null) n.setVisible(false); // retire le Node visuellement
                removeCount++;
            } else {
                break; // comme les points sont chronologiques, on peut arrêter
            }
        }

        if (removeCount > 0) {
            data.remove(0, removeCount);
            XYChart chart = target.getChart();
            if (chart != null) chart.requestLayout();
        }
    }


    /* 
    private void deleteOldData() {
        long maxDuration = (long) (xTimeDataProperty.get() * 1000);
        long now = System.currentTimeMillis();
        target.getData().removeIf(d -> now - d.getXValue().longValue() > maxDuration);
    }*/


    /* 
    private void deleteOldData() {
        long maxDuration = (long) (xTimeDataProperty.get() * 1000);
        long now = System.currentTimeMillis();
    
        System.out.println("\n--- deleteOldData() ---");
        System.out.println("maxDuration (ms) = " + maxDuration);
        System.out.println("now = " + now);
        System.out.println("Data count BEFORE = " + target.getData().size());
    
        target.getData().removeIf(d -> {
            long xValue = d.getXValue().longValue();
            long age = now - xValue;
            boolean toRemove = age > maxDuration;
    
            if (toRemove) {
                System.out.println(
                    "Removing point: X=" + xValue +
                    " | age=" + age + "ms" +
                    " | threshold=" + maxDuration + "ms"
                );
            } else {
                System.out.println(
                    "Keeping point:  X=" + xValue +
                    " | age=" + age + "ms" +
                    " | threshold=" + maxDuration + "ms"
                );
            }
    
            return toRemove;
        });
    
        System.out.println("Data count AFTER = " + target.getData().size());
        System.out.println("------------------------\n");
    }*/


}


/* 
package Widgets.DataBindings;

import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import VData.VData;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.chart.XYChart;

public class SeriesBinding {
    private final XYChart.Series<Number, Number> series;
    private final ObjectProperty<VData> vdataProperty = new SimpleObjectProperty<>();

    private final Queue<XYChart.Data<Number, Number>> queueData = new ConcurrentLinkedQueue<>();

    private ReadOnlyDoubleProperty xTimeDataProperty;

    public SeriesBinding(XYChart.Series<Number, Number> series) {
        this.series = series;

        ChangeListener<Object> dataListener = (obs, oldVal, newVal) -> {
            if (newVal instanceof Number number) {
                long timestamp = System.currentTimeMillis();
                queueData.add(new XYChart.Data<>(timestamp, number));
            }
        };

        vdataProperty.addListener((obs, oldData, newData) -> {
            if (oldData != null) {
                oldData.valuePropertyForListeners().removeListener(dataListener);
            }
            if (newData != null) {
                newData.valuePropertyForListeners().addListener(dataListener);
                series.getData().clear();
            }
        });
    }

    public XYChart.Series<Number, Number> getSeries() {
        return series;
    }

    public ObjectProperty<VData> getVDataProperty() {
        return vdataProperty;
    }

    public void setVData(VData vData) {
        vdataProperty.set(vData);
    }

    public VData getVData(){
        return vdataProperty.get();
    }

    public void setTimeDataProperty( ReadOnlyDoubleProperty xTimeDataProperty){
        this.xTimeDataProperty = xTimeDataProperty;
    }

    public void updateChart() {

        // test if we are in the right thread
        if (!javafx.application.Platform.isFxApplicationThread()) {
            Platform.runLater(this::updateChart);
            return;
        }

        XYChart.Data<Number, Number> dataPoint;
        while ((dataPoint = queueData.poll()) != null) {
            series.getData().add(dataPoint);
        }

        if (xTimeDataProperty != null) {
            deleteOldData(); 
        }
    }

    private void deleteOldData(){
        long maxDuration = (long) (xTimeDataProperty.get() * 1000);
        long now = System.currentTimeMillis();

        List<XYChart.Data<Number, Number>> data = series.getData();

        // check data and his next
        for (int i = 0; i < data.size() - 1; i++) {
            XYChart.Data<Number, Number> current = data.get(i);
            XYChart.Data<Number, Number> next = data.get(i + 1);

            long ageNext = now - next.getXValue().longValue();

            if (ageNext > maxDuration) {
                data.remove(i);
                i--; // because we delete first element
            } else {
                break;
            }
        }
    }
}
    */
