
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import Model.Model;
import VisUIController.VisUIController;

 
public class App extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("VisUIController/Main.fxml"));

        VisUIController controllerInstance = new VisUIController();
        fxmlLoader.setController(controllerInstance);
        Scene scene = new Scene(fxmlLoader.load(), 1600, 900);

        scene.getStylesheets().add(getClass().getResource("assets/styles/base.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("assets/styles/theme-dark.css").toExternalForm());

        scene.getRoot().getStyleClass().add("dark-theme");


        stage.setTitle("VisUI");
        stage.setScene(scene);
        stage.show(); 


        // timer for animation of widgets
        Model.getInstance().startTimer();
    }
 
} 


/*
// ui
https://github.com/AnkeshGG/VitalsSystemMonitor/tree/master
https://www.youtube.com/watch?v=0fUbJDvkzBY&list=PLyt2v1LVXYS3d_9Lm8cxXOY8D71GUn9Gm


TO DO LIST

dans chart mettre sous classe lineChart et areaChart
selection de langues (francais et anglais) avec un fichier de localisation
homogénéité du code
système analyse de trame
mettre des commentaire (en anglais)
dossier collection dans model pour y mettre des classes xList pour les liste importante (ex : https://github.com/Gabriela-Pinheiro/OOP_ProjectPart1/tree/main/src)

 */


// https://www.youtube.com/watch?v=flbLsG9KYCg