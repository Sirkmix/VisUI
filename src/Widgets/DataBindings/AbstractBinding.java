package Widgets.DataBindings;

import VData.VData;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public abstract class AbstractBinding<T> {
    protected final ObjectProperty<VData> vdataProperty = new SimpleObjectProperty<>();
    protected final T target;

    public AbstractBinding(T target) {
        this.target = target;
        vdataProperty.addListener((obs, oldVal, newVal) -> {
            if (oldVal != null) onUnbind(oldVal);
            if (newVal != null) onBind(newVal);
        });
    }

    protected abstract void onBind(VData newData);
    protected abstract void onUnbind(VData oldData);

    /** Appelé lorsque la VData change */
    protected abstract void onValueChanged(Object newValue);

    public void setVData(VData vdata) {
        vdataProperty.set(vdata);
    }

    public VData getVData() {
        return vdataProperty.get();
    }

    public ObjectProperty<VData> vdataProperty() {
        return vdataProperty;
    }

    /** Pour exécuter du code FX-safe */
    protected void runFX(Runnable r) {
        if (Platform.isFxApplicationThread()) r.run();
        else Platform.runLater(r);
    }
}
