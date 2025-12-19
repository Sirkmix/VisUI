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
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

public class SideBarItem extends VBox {

    public static final int VBOX_PADDING = 10;

    public static final int ICON_SIZE = 26;

    private SideBar parentSidebar;

    private String title;
    private String iconPath;

    private ImageView icon;
    private Label label;
    private HBox headerBox; // icône + label
    private Separator subItemSeparator;
    private HBox subItemsHBox; // separator + sub items
    private VBox subItemsVBox; // sous-items
    private ImageView arrowIcon;
    private Region spacer;

    private Popup menuPopup;

    private List<SideBarSubItem> subItems = new ArrayList<>();

    private boolean expanded = false;

    public SideBarItem( SideBar parentSidebar , String title , String iconPath ){
        this.parentSidebar = parentSidebar;
        this.title = title;
        this.iconPath = iconPath;

        icon = new ImageView();
        try {
            icon.setImage(new Image(new FileInputStream(iconPath)));
            icon.setFitWidth(ICON_SIZE);
            icon.setFitHeight(ICON_SIZE);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }

        // --- Label du texte ---
        label = new Label(title);
        label.setPadding(new Insets(0, 0, 0, 10));
        label.getStyleClass().add("sideBarItemLabel");

        // --- Flèche (réutilise ton image pour l’instant) ---
        arrowIcon = new ImageView(new Image( getClass().getResourceAsStream("/assets/images/up_arrow.png") ));
        arrowIcon.setFitWidth(20);
        arrowIcon.setFitHeight(20);
        arrowIcon.setRotate(180);
        arrowIcon.setVisible(false); // cachée tant qu’il n’y a pas de subitems

        // --- Espaceur flexible entre texte et flèche ---
        spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // --- Header (icône + label + flèche) ---
        headerBox = new HBox(icon, label, spacer, arrowIcon);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(5));
        headerBox.setSpacing(5);
        headerBox.setCursor(Cursor.HAND);
        headerBox.getStyleClass().add("overableHBox");

        // --- Sous-items ---
        subItemsHBox = new HBox();
        subItemsHBox.getStyleClass().add("transparentBox");

        subItemsVBox = new VBox();
        subItemsVBox.setSpacing(2);
        subItemsVBox.setVisible(false);
        subItemsVBox.setManaged(false);
        subItemsVBox.getStyleClass().add("transparentBox");

        HBox.setHgrow(subItemsVBox, Priority.ALWAYS);
        subItemsVBox.setMaxWidth(Double.MAX_VALUE);

        subItemsHBox.getChildren().add(subItemsVBox);

        getChildren().addAll(headerBox, subItemsHBox);

        // --- Interaction : clic sur le header ---
        headerBox.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (parentSidebar.isExpanded()) {
                toggleSubItems();
            } else {
                showPopup();
            }
        });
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

    private void showPopup(){
        // if no sub item, nothing to show
        if (subItems.isEmpty()) return;

        // if already open, close it
        if (menuPopup != null && menuPopup.isShowing()) {
            menuPopup.hide();
            return;
        }

        // create popup
        VBox popupContent = new VBox();
        popupContent.getStyleClass().add("popupVBox");
        popupContent.setPadding(new Insets(10));
        for (SideBarSubItem s : subItems) {
            HBox item = new HBox(new Label(s.getTitle()));
            item.getStyleClass().add("overableHBox");
            item.setPadding(new Insets(8));
            item.setOnMouseClicked(ev -> {
                System.out.println("Clicked: " + s.getTitle());
                menuPopup.hide();
            });
            popupContent.getChildren().add(item);
        }

        menuPopup = new Popup();
        menuPopup.getContent().add(popupContent);
        menuPopup.setAutoHide(true);

        // popup position
        double x = this.localToScreen(this.getWidth(), 0).getX();
        double y = this.localToScreen(0, 0).getY();
    
        menuPopup.show(this.getScene().getWindow(), x, y);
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

        if( collapsed ){
            headerBox.setAlignment(Pos.CENTER);
            headerBox.getChildren().clear();
            headerBox.getChildren().addAll(icon);

        }else{
            headerBox.setAlignment(Pos.CENTER);
            headerBox.getChildren().clear();
            headerBox.getChildren().addAll(icon, label, spacer, arrowIcon);
        }

        arrowIcon.setVisible(!collapsed && !subItems.isEmpty());
    }

    public void applyEffect( ColorAdjust ca){
        arrowIcon.setEffect(ca);
        icon.setEffect(ca);
    }
    
}
