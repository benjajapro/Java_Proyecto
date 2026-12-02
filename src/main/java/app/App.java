package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    public App() {
    }

    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/main-view.fxml"));
        Scene scene = new Scene((Parent)loader.load());
        stage.setScene(scene);
        stage.setTitle("Foto Lumen");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}