package Widgets.DTO;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;


import Widgets.Widget;

public class WidgetDTOFactory {
    
    // list of widget type
    private static final Map<String, Function<WidgetDTOInterface, Widget>> registry = new HashMap<>();

    public static void register(String type, Function<WidgetDTOInterface, Widget> constructor) {
        registry.put(type, constructor);
    }

    public static Widget createFromDTO(WidgetDTOInterface dto) {
        Function<WidgetDTOInterface, Widget> constructor = registry.get(dto.getType());
        if (constructor == null) {
            throw new IllegalArgumentException("Unknown type: " + dto.getType());
        }
        return constructor.apply(dto);
    }

    public static void afficherRegistry() {
        System.out.println("Contenu de registry :");
        for (Map.Entry<String, Function<WidgetDTOInterface, Widget>> entry : registry.entrySet()) {
            System.out.println("Type : " + entry.getKey() + " → Constructeur : " + entry.getValue());
        }
    }

}
