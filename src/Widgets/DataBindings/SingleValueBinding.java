package Widgets.DataBindings;

import VData.VData;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Label;

public class SingleValueBinding extends AbstractBinding<Label> {

    private final ChangeListener<Object> dataListener = (obs, oldVal, newVal) ->
        runFX(() -> target.setText(String.valueOf(newVal)));

    public SingleValueBinding(Label label) {
        super(label);
    }

    @Override
    protected void onBind(VData newData) {
        newData.valuePropertyForListeners().addListener(dataListener);
        target.setText(String.valueOf(newData.getValue()));
    }

    @Override
    protected void onUnbind(VData oldData) {
        oldData.valuePropertyForListeners().removeListener(dataListener);
    }

    @Override
    protected void onValueChanged(Object newValue) {
        target.setText(String.valueOf(newValue));
    }
}
