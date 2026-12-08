package smoke;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import tornadofx.View;

public class SmokeApp extends Application {
    public static class SmokeView extends View {
        @Override
        public Parent getRoot() {
            return new VBox(new Label("TornadoFX module smoke"));
        }
    }

    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(new SmokeView().getRoot(), 240, 80));
        stage.setTitle("TornadoFX module smoke");
        stage.show();
        System.out.println("module smoke started");

        PauseTransition exit = new PauseTransition(Duration.millis(150));
        exit.setOnFinished(event -> {
            stage.close();
            Platform.exit();
        });
        exit.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
