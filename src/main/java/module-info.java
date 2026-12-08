module com.example.mytunesportfolio3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires jaudiotagger;


    opens com.example.mytunesportfolio3 to javafx.fxml;
    exports com.example.mytunesportfolio3;
    exports com.example.mytunesportfolio3.GUI;
    opens com.example.mytunesportfolio3.GUI to javafx.fxml;
    exports com.example.mytunesportfolio3.Logik;
    opens com.example.mytunesportfolio3.Logik to javafx.fxml;
}