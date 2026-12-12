package ist.analyzr;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class AppMain extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ist/analyzr/analyzr-view.fxml"));
        Parent root = loader.load();

        primaryStage.setTitle("ANALYZR");
        primaryStage.setScene(new Scene(root, 920, 540));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
