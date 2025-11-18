package Panel.side_bar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import Model.Model;
import Widgets.ChartWidget;

public class SideBar extends VBox {

    private boolean expanded = true;
    public static final double EXPANDED_WIDTH = 200;
    public static final double COLLAPSED_WIDTH = 80;
    public static final int MAIN_VBOX_PADDING = 5;


    // Le contenu réel de la sidebar (ce qui pourra défiler)
    private VBox contentBox;
    private List<SideBarItem> items = new ArrayList<>();

    private ImageView expandedArrowIcon;
    private HBox expandedArrowHBox;
    private Pane arrowPane;
    private Region spacer;

    public SideBar() {

        // --- Contenu interne de la sidebar ---
        contentBox = new VBox();
        contentBox.setPadding(new Insets(15,5,5,5));
        contentBox.setSpacing(10);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.getStyleClass().add("sideBarVBox");

        // visui icon
        try {
            Image iconImage = new Image(new FileInputStream("src/assets/images/VisUI_logo.png"));
            ImageView visuiIcon = new ImageView(iconImage);
            visuiIcon.setFitWidth(50);
            visuiIcon.setFitHeight(50);
            contentBox.getChildren().add(visuiIcon);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }


        // --- Flèche (réutilise ton image pour l’instant) ---
        expandedArrowIcon = new ImageView(new Image( getClass().getResourceAsStream("/assets/images/up_arrow.png") ));
        expandedArrowIcon.setFitWidth(20);
        expandedArrowIcon.setFitHeight(20);
        expandedArrowIcon.setRotate(-90);

        spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        arrowPane = new Pane();
        arrowPane.setMinHeight(20);
        arrowPane.getChildren().add(expandedArrowIcon);
        arrowPane.getStyleClass().add("overablePane");
        arrowPane.setOnMouseClicked(event -> {
            toggle();
        });
        expandedArrowHBox = new HBox(spacer, arrowPane);
        expandedArrowHBox.getStyleClass().add("transparentBox");

        contentBox.getChildren().add(expandedArrowHBox);




        SideBarItem i1 = new SideBarItem(this,"Dashboard", "src/assets/images/dashboard_icon.png");
        SideBarSubItem i11 = new SideBarSubItem("Load");
        SideBarSubItem i12 = new SideBarSubItem("Save");
        i1.addSubItem(i11);
        i1.addSubItem(i12);

        SideBarItem i2 = new SideBarItem(this,"Add widget", "src/assets/images/dashboard_icon.png");
        SideBarSubItem i21 = new SideBarSubItem("Line chart");
        i21.setOnMouseClicked(event -> {
            Model.getVisUIController().setMode(Model.Mode.Add);

            Model.changeWidgetType(ChartWidget.class);

            event.consume();
        });
        SideBarSubItem i22 = new SideBarSubItem("Bar chart");
        i2.addSubItem(i21);
        i2.addSubItem(i22);

        SideBarItem i3 = new SideBarItem(this,"Config widget", "src/assets/images/dashboard_icon.png");
        SideBarSubItem i31 = new SideBarSubItem("Move and resize");
        SideBarSubItem i32 = new SideBarSubItem("Configure");
        SideBarSubItem i33 = new SideBarSubItem("Delete");
        i3.addSubItem(i31);
        i3.addSubItem(i32);
        i3.addSubItem(i33);

        SideBarItem i4 = new SideBarItem(this,"Settings", "src/assets/images/dashboard_icon.png");

        addItem(i1);
        addItem(i2);
        addItem(i3);
        addItem(i4);



        // --- ScrollPane autour du contenu ---
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true); // le contenu s’étire horizontalement
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // pas de barre horizontale
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED); // barre verticale seulement si besoin
        scrollPane.setPannable(true); // autorise le scroll à la souris

        // Ajout du scrollPane à la sidebar
        this.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);

        updateWidth();
    }

    public void addItem(SideBarItem item) {
        items.add(item);
        contentBox.getChildren().add(item);
    }

    public void toggle() {
        expanded = !expanded;

        for( SideBarItem item : items ){
            item.setCollapsedMode(!expanded);
        }


        updateWidth();
    }

    private void updateWidth() {
        this.setPadding(new Insets(MAIN_VBOX_PADDING));

        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setBrightness(-0.4);  // 1 - white ; -1 = black
        expandedArrowIcon.setEffect(colorAdjust);

        for( SideBarItem item : items ){
            item.applyEffect(colorAdjust);
        }


        expandedArrowHBox.getChildren().clear();
        if (expanded) {
            setPrefWidth(EXPANDED_WIDTH);
            setMinWidth(EXPANDED_WIDTH);
            setMaxWidth(EXPANDED_WIDTH);

            expandedArrowHBox.setAlignment(Pos.CENTER_RIGHT);
            expandedArrowHBox.getChildren().addAll(spacer, arrowPane);
        } else {
            setPrefWidth(COLLAPSED_WIDTH);
            setMinWidth(COLLAPSED_WIDTH);
            setMaxWidth(COLLAPSED_WIDTH);

            expandedArrowHBox.setAlignment(Pos.CENTER);
            expandedArrowHBox.getChildren().add(arrowPane);
        }

        int rotation = expanded ? -90 : 90;
        expandedArrowIcon.setRotate(rotation);
    }

    public boolean isExpanded() {
        return expanded;
    }
}
