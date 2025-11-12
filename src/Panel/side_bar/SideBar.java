package Panel.side_bar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public class SideBar extends VBox {

    private boolean expanded = true;
    public static final double EXPANDED_WIDTH = 200;
    public static final double COLLAPSED_WIDTH = 50;
    public static final int MAIN_VBOX_PADDING = 5;

    // Le contenu réel de la sidebar (ce qui pourra défiler)
    private VBox contentBox;
    private List<SideBarItem> items = new ArrayList<>();

    public SideBar() {

        // Style principal
        this.getStylesheets().add(getClass().getResource("SideBar.css").toExternalForm());
        this.getStyleClass().add("sidebarMainVBox");

        updateWidth();

        // --- Contenu interne de la sidebar ---
        contentBox = new VBox();
        contentBox.getStyleClass().add("sidebarVBox");
        contentBox.setPadding(new Insets(10));
        contentBox.setSpacing(10);
        contentBox.setAlignment(Pos.TOP_CENTER);

        // Exemple de contenu (ton icône)
        try {
            Image iconImage = new Image(new FileInputStream("src/assets/images/default_widget_icon.png"));
            ImageView visuiIcon = new ImageView(iconImage);
            contentBox.getChildren().add(visuiIcon);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }

        SideBarItem i1 = new SideBarItem("oui1", "src/assets/images/default_widget_icon.png");
        SideBarItem i2 = new SideBarItem("oui2", "src/assets/images/default_widget_icon.png");
        SideBarItem i3 = new SideBarItem("oui3", "src/assets/images/default_widget_icon.png");
        SideBarSubItem i31 = new SideBarSubItem("oui31");
        SideBarSubItem i32 = new SideBarSubItem("oui32");
        SideBarSubItem i33 = new SideBarSubItem("oui33");
        i3.addSubItem(i31);
        i3.addSubItem(i32);
        i3.addSubItem(i33);

        SideBarItem i4 = new SideBarItem("oui4", "src/assets/images/default_widget_icon.png");
        SideBarItem i5 = new SideBarItem("oui5", "src/assets/images/default_widget_icon.png");

        addItem(i1);
        addItem(i2);
        addItem(i3);
        addItem(i4);
        addItem(i5);




        // --- ScrollPane autour du contenu ---
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true); // le contenu s’étire horizontalement
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // pas de barre horizontale
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED); // barre verticale seulement si besoin
        scrollPane.setPannable(true); // autorise le scroll à la souris

        // Ajout du scrollPane à la sidebar
        this.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);
    }

    public void addItem(SideBarItem item) {
        items.add(item);
        contentBox.getChildren().add(item);
    }

    public void toggle() {
        expanded = !expanded;
        updateWidth();
    }

    private void updateWidth() {
        this.setPadding(new Insets(MAIN_VBOX_PADDING));
        if (expanded) {
            setPrefWidth(EXPANDED_WIDTH);
            setMinWidth(EXPANDED_WIDTH);
            setMaxWidth(EXPANDED_WIDTH);
        } else {
            setPrefWidth(COLLAPSED_WIDTH);
            setMinWidth(COLLAPSED_WIDTH);
            setMaxWidth(COLLAPSED_WIDTH);
        }
    }

    public boolean isExpanded() {
        return expanded;
    }
}
