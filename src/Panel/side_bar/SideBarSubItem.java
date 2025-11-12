package Panel.side_bar;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class SideBarSubItem extends HBox {
    private String title;
    private Label label;
    
    public SideBarSubItem( String title ){
        this.title = title;

        this.label = new Label(title);

        this.label.setTextFill(Color.LIGHTGRAY);
        this.label.setFont(new Font(14));

        setPadding(new Insets(5, 10, 5, 30)); // indenté
        getChildren().add(label);
        getStyleClass().add("sidebar-subitem");

        setOnMouseEntered(e -> setStyle("-fx-background-color: #333333;"));
        setOnMouseExited(e -> setStyle("-fx-background-color: transparent;"));

    }

}
