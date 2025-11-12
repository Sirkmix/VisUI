package Panel.side_bar;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class SideBarItem extends VBox {

    public static final int VBOX_PADDING = 10;

    private String title;
    private String iconPath;

    private ImageView icon;
    private Label label;
    private HBox headerBox; // icône + label
    private Separator subItemSeparator;
    private HBox subItemsHBox; // separator + sub items
    private VBox subItemsVBox; // sous-items
    private ImageView arrowIcon;

    private List<SideBarSubItem> subItems = new ArrayList<>();

    private boolean expanded = false;

    public SideBarItem(String title , String iconPath ){
        this.title = title;
        this.iconPath = iconPath;

        icon = new ImageView();
        try {
            icon.setImage(new Image(new FileInputStream(iconPath)));
            icon.setFitWidth(24);
            icon.setFitHeight(24);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }

        // --- Label du texte ---
        label = new Label(title);
        label.setPadding(new Insets(0, 0, 0, 10));

        // --- Flèche (réutilise ton image pour l’instant) ---
        arrowIcon = new ImageView(new Image( getClass().getResourceAsStream("/assets/images/up_arrow.png") ));
        arrowIcon.setFitWidth(20);
        arrowIcon.setFitHeight(20);
        arrowIcon.setRotate(180);
        arrowIcon.setVisible(false); // cachée tant qu’il n’y a pas de subitems

        // --- Espaceur flexible entre texte et flèche ---
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // --- Header (icône + label + flèche) ---
        headerBox = new HBox(icon, label, spacer, arrowIcon);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(5));
        headerBox.setSpacing(5);
        headerBox.setCursor(Cursor.HAND);
        headerBox.getStyleClass().add("sidebar-item-header");

        // --- Sous-items ---
        subItemsHBox = new HBox();

        subItemsVBox = new VBox();
        subItemsVBox.setSpacing(2);
        subItemsVBox.setVisible(false);
        subItemsVBox.setManaged(false);

        HBox.setHgrow(subItemsVBox, Priority.ALWAYS);
        subItemsVBox.setMaxWidth(Double.MAX_VALUE);

        subItemsHBox.getChildren().add(subItemsVBox);

        getChildren().addAll(headerBox, subItemsHBox);

        // --- Interaction : clic sur le header ---
        headerBox.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> toggleSubItems());
    }

    public void addSubItem(SideBarSubItem subItem) {
        subItems.add(subItem);
    
        // Si c’est le premier subitem, ajouter le separator
        if (subItems.size() == 1) {
            subItemSeparator = new Separator(Orientation.VERTICAL);
            subItemSeparator.setPadding(new Insets(0, 10, 0, 10));
            subItemSeparator.setVisible(false); // caché au départ
            subItemSeparator.setManaged(false);
            subItemsHBox.getChildren().add(0, subItemSeparator);
        }
    
        subItemsVBox.getChildren().add(subItem);
    
        if (!arrowIcon.isVisible()) {
            arrowIcon.setVisible(true);
        }
    }

    private void toggleSubItems() {
        if (subItems.isEmpty()) return;
    
        expanded = !expanded;
        subItemsVBox.setVisible(expanded);
        subItemsVBox.setManaged(expanded);
    
        if (subItemSeparator != null) {
            subItemSeparator.setVisible(expanded);
            subItemSeparator.setManaged(expanded);
        }
    
        arrowIcon.setRotate(expanded ? 0 : 180);
    }

    // appelé depuis SideBar quand elle est réduite/étendue
    public void setCollapsedMode(boolean collapsed) {
        label.setVisible(!collapsed);
        label.setManaged(!collapsed);

        boolean subVisible = !collapsed && expanded;
        subItemsVBox.setVisible(subVisible);
        subItemsVBox.setManaged(subVisible);

        if (subItemSeparator != null) {
            subItemSeparator.setVisible(subVisible);
            subItemSeparator.setManaged(subVisible);
        }

        arrowIcon.setVisible(!collapsed && !subItems.isEmpty());
    }
    
}
