package org.example.demo1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.persistencia.JpaUtil;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1020, 680);
        stage.setTitle("Pet Shop - Gestão de Tutores, Pets e Atendimentos");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.close();
    }
}