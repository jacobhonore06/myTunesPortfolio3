package com.example.mytunesportfolio3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.util.Optional;


public class myTunesController {

    AlleSange alleSange;

    public ObservableList<Playlist> observablePlaylist = FXCollections.observableArrayList();


    @FXML //Lav som ny klasse + dialog
    void alleSange(ActionEvent event) {
        alleSange.opretDialog();
    }


    @FXML
    private Label playingSong;

    @FXML
    private ImageView songCover;

    @FXML //Lav i controller?
    void nextSong(ActionEvent event) {

    }

    private MediaPlayer mediaPlayer;
    @FXML //Lav i controller?
    void playSong(ActionEvent event) {
        try {
            Media lyd = new Media(String.valueOf(getClass().getResource("sample-3s.mp3")));
            mediaPlayer = new MediaPlayer(lyd);
            mediaPlayer.seek(mediaPlayer.getStartTime());
            mediaPlayer.play();
            //welcomeText.setText("Afspiller nu :" + mediaPlayer.getMedia().getSource().toString());

            

        } catch (Exception e) {
            System.out.println("Fejl: " + e.getMessage());
        }
    }

    @FXML //Lav i controller?
    void songBack(ActionEvent event) {

    }

    @FXML
    private Slider volumeSlider;


    @FXML
    public TableView<Playlist> playlists;

    @FXML
    private TableColumn<Playlist, String> nameKolonne;

    @FXML
    private TableColumn<Playlist, String> songsKolonne;

    @FXML
    private TableColumn<Playlist, String> timeKolonne;

    @FXML //Lav i controller
    void deletePlaylist(ActionEvent event) {
        delete();
    }
    public void delete() {
        Dialog<ButtonType> deletePlaylistDialog = new Dialog<>();
        deletePlaylistDialog.setTitle("Are you sure, you want to delete?");
        deletePlaylistDialog.setHeaderText("Delete?");
        deletePlaylistDialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL);

        Button deletePlaylisten = new Button("Delete playlist");
        deletePlaylisten.setOnAction(event -> {
            try {
                observablePlaylist.remove(playlists.getSelectionModel().getSelectedIndex());
            }
            catch (IndexOutOfBoundsException e) {
                System.out.println("listen er tom");
            }
            deletePlaylistDialog.close();
        });

        deletePlaylistDialog.getDialogPane().setContent(new VBox(10, deletePlaylisten));
        deletePlaylistDialog.showAndWait();
    }

    @FXML //Lav som ny klasse (PlaylistKnap) m. newPlaylist + dialog
    void editPlaylist(ActionEvent event) {
        Playlist valgt = playlists.getSelectionModel().getSelectedItem();
        if (valgt == null) return;

        PlaylistKnap playlistKnap = new PlaylistKnap(observablePlaylist, valgt);
        playlistKnap.editPlaylist();
    }

    @FXML //Lav i samme klasse som editPlaylist + dialog
    void newPlaylist(ActionEvent event) {
        PlaylistKnap playlistKnap = new PlaylistKnap(observablePlaylist);
        playlistKnap.newPlaylist();

    }


    @FXML
    private TextField filterSearch;

    @FXML //Lav i controller
    void searchIcon (ActionEvent event){
        String search = filterSearch.getText().trim().toLowerCase();
        if (search.isEmpty()) {
            playlists.setItems(observablePlaylist);
            return;
        }

        ObservableList<Playlist> finde = FXCollections.observableArrayList();
        for (Playlist p : observablePlaylist) {
            if (p.getName().toLowerCase().contains(search)) {
                finde.add(p);
            }
        }
        playlists.setItems(finde);
    }


    @FXML
    private TableView<Sang> songsOnPlaylist;

    @FXML
    private TableColumn<Sang, Number> numberKolonne;

    @FXML
    private TableColumn<Sang, String> songKolonne;

    @FXML //lav i controller
    void songDown(ActionEvent event) {

    }

    @FXML //lav i controller
    void songUp(ActionEvent event) {

    }

    @FXML
    void deleteSong(ActionEvent event) {
        Playlist valgtPlaylist = playlists.getSelectionModel().getSelectedItem();
        Sang valgtSang = songsOnPlaylist.getSelectionModel().getSelectedItem();

        if (valgtPlaylist == null || valgtSang == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.WARNING,
                "You cant undo this decision, do you understand that?!?",
                ButtonType.YES, ButtonType.CANCEL);

        Optional<ButtonType> svar = alert.showAndWait();

        if (svar.isPresent() && svar.get() == ButtonType.YES) {
            valgtPlaylist.getSangeListe().remove(valgtSang);
            updateSongNumber(valgtPlaylist.getSangeListe());
        }
    }

    public void updateSongNumber (ObservableList<Sang> sange) {
        for (int i = 0; i < sange.size(); i++) {
            sange.get(i).setNumber(i + 1);
        }
        songsOnPlaylist.refresh();
        playlists.refresh();
    }

    public void initialize () {
        nameKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("name"));
        songsKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("songs"));
        timeKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("time"));
        //numberKolonne.setCellValueFactory(new PropertyValueFactory<Sang, String>("number"));
        songKolonne.setCellValueFactory(new PropertyValueFactory<>("songTitle"));

        numberKolonne.setCellValueFactory(new PropertyValueFactory<>("number"));


        Playlist p1 = new Playlist("Erik", 1, 30);
        p1.tilføjSange(new Sang("Erik", "Erik", 30, "self made", "SEA"));

        observablePlaylist.add(p1);
        playlists.setItems(observablePlaylist);

        playlists.getSelectionModel().selectedItemProperty().addListener((obs, gammel, ny) -> {
            if (ny != null) {
                songsOnPlaylist.setItems(ny.getSangeListe());
                updateSongNumber(ny.getSangeListe());
            }
        });

        alleSange = new AlleSange(this);
        alleSange.setPlaylister(observablePlaylist);
        //alleSange.indlaesMappe("C:\\Desktop\\Proggramering\\musik");
        alleSange.indlaesMappe("/Users/jacobhonore/Library/CloudStorage/OneDrive-SyddanskErhvervsakademi 2/SCO1/Java/JavaFX/musik");

        volumeSlider.setMin(0);
        volumeSlider.setMax(100);
        volumeSlider.setValue(100);

        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newValue.doubleValue() / 100);
            }
        });
        
    }
}