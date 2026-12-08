package com.example.mytunesportfolio3;

import com.example.mytunesportfolio3.GUI.myTunesController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    FXMLLoader fxmlLoader;
    @Override
    public void start(Stage stage) throws IOException {
        fxmlLoader = new FXMLLoader(Main.class.getResource("myTunes.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {launch();}

    @Override
    public void stop() throws IOException {
        myTunesController mtc  =fxmlLoader.getController();
        mtc.skrivObjekter();
        System.out.println("Tak for i dag");
    }
}