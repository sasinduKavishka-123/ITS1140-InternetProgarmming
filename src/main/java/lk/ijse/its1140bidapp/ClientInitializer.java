package lk.ijse.its1140bidapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientInitializer extends Application {

    final int NUM_CLIENTS = 2;

    @Override
    public void start(Stage stage) throws Exception {

        for(int i=0; i<NUM_CLIENTS; i++){
            Stage s = new Stage();
            s.setScene(new Scene(FXMLLoader.load(getClass().getResource("client.fxml"))));
            s.show();
        }
    }
}
