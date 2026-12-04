package com.example.mytunesportfolio3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.*;
import java.util.ArrayList;
import java.util.Optional;


public class myTunesController {

    private AlleSange alleSange;
    private MediaControl mediaControl;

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
        playingSong.setText(mediaControl.next());
    }

    @FXML //Lav i controller?
    void playSong(ActionEvent event) {
        playingSong.setText(mediaControl.playPause());
    }

    @FXML //Lav i controller?
    void songBack(ActionEvent event) {
        playingSong.setText(mediaControl.back());
    }

    @FXML
    private Slider volumeSlider;

    @FXML
    private Button muteButton;
    

    @FXML
    private ProgressBar pb;

    @FXML
    private Button playButton;

    @FXML
    private Label playTime;

    @FXML
    private Slider timeSlider;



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
                songsOnPlaylist.setItems(FXCollections.observableArrayList());
            }
            catch (IndexOutOfBoundsException e) {
                Alert deleteAlert = new Alert(Alert.AlertType.ERROR, "Listen er tom!", ButtonType.OK);
                deleteAlert.showAndWait();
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

    @FXML
    private Button searchButton;


    @FXML //Lav i controller
    void searchIcon (ActionEvent event){
        String search = filterSearch.getText().trim().toLowerCase();
        if (search.isEmpty()) {
            playlists.setItems(observablePlaylist);
            return;
        }

        ObservableList<Playlist> finde = FXCollections.observableArrayList();
        for (Playlist p : observablePlaylist) {
            String title = p.getName().toLowerCase();
            if (title.startsWith(search) || title.contains(" " + search)) {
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
        moveSong(1);
    }

    @FXML //lav i controller
    void songUp(ActionEvent event) {
        moveSong(-1);
    }

    public void moveSong (int offset) {
        Playlist valgtPlaylist = playlists.getSelectionModel().getSelectedItem();
        int i = songsOnPlaylist.getSelectionModel().getSelectedIndex();
        if (valgtPlaylist == null || i < 0) {
            return;
        }

        ObservableList<Sang> sange = valgtPlaylist.getSangeListe();
        int j = i + offset;
        if (j < 0 || j>=sange.size()) {
            return;
        }

        Sang valgt = sange.remove(i);
        sange.add(j, valgt);

        updateSongNumber(sange);
        songsOnPlaylist.requestFocus();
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
        ImageView searchIkon = new ImageView(new Image(getClass().getResourceAsStream("/search-line.png")));
        searchIkon.setFitWidth(16);
        searchIkon.setFitHeight(16);
        searchButton.setGraphic(searchIkon);

        nameKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("name"));
        songsKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("songs"));
        timeKolonne.setCellValueFactory(new PropertyValueFactory<Playlist, String>("time"));
        //numberKolonne.setCellValueFactory(new PropertyValueFactory<Sang, String>("number"));
        songKolonne.setCellValueFactory(new PropertyValueFactory<>("songTitle"));

        numberKolonne.setCellValueFactory(new PropertyValueFactory<>("number"));

        playlists.setItems(observablePlaylist);

        playlists.getSelectionModel().selectedItemProperty().addListener((obs, gammel, ny) -> {
            if (ny != null) {
                songsOnPlaylist.setItems(ny.getSangeListe());
                updateSongNumber(ny.getSangeListe());
            } else {
                songsOnPlaylist.setItems(FXCollections.observableArrayList());  // tom tabel
            }
        });

        alleSange = new AlleSange(this);
        alleSange.setPlaylister(observablePlaylist);

        volumeSlider.setValue(100);
        mediaControl = new MediaControl(playButton, timeSlider, pb, playTime, volumeSlider, playingSong);
        mediaControl.setInfoControls(songCover);
        mediaControl.songLabel = playingSong;

        mediaControl.setVolumeButton(muteButton);

        //nyt dobbeltklik på sang i playlist
        songsOnPlaylist.setOnMouseClicked(e -> {
            if (e.getClickCount() != 2) return; //Gør at det skal være dobbeltklik = den reagere ikke på enkelt klik
            Sang valgtSang = songsOnPlaylist.getSelectionModel().getSelectedItem();
            if (valgtSang == null) return; //Er der ikke valgt en sang, så stopper vi

            try {
            ArrayList<File> sangeKø = new ArrayList<>();
            int start = 0; //startplacering i den kø der er skabt ved hjælp af arraylist

            //Løber igennem alle sange på playlisten
            for (Sang s : songsOnPlaylist.getItems()) {
                if (s == valgtSang)
                    start = sangeKø.size(); //Den sang vi dobbeltklikkede på -> husker hvilken plads den får i listen + size er pladsen den får lige inden vi tilføjer den

                sangeKø.add(new File(java.net.URI.create(s.getFil())));
            }
                playingSong.setText(mediaControl.playFrom(sangeKø, start));
            } catch (IllegalArgumentException IAE){
                Alert alert = new Alert(Alert.AlertType.ERROR,
                        "Sangen kunne ikke afspilles. Filen er muligvis blevet flyttet eller slettet",
                        ButtonType.OK);
            }
        });

        playlists.setOnMouseClicked(e -> {
            if (e.getClickCount() != 2) return; //Gør at det skal være dobbeltklik = den reagere ikke på enkelt klik

            Playlist valgtPlaylist = playlists.getSelectionModel().getSelectedItem();

            if (valgtPlaylist == null) return; //Er der ikke valgt en sang, så stopper vi

            ArrayList<File> sangeKø = new ArrayList<>();

            //Løber igennem alle sange på playlisten
            for (Sang s : valgtPlaylist.getSangeListe()) {
                sangeKø.add(new File(java.net.URI.create(s.getFil())));
            }
            if (sangeKø.isEmpty()) return;
            playingSong.setText(mediaControl.playFrom(sangeKø, 0));
        });

        File fil = new File("mytunesfil.txt");
        if (fil.exists()) {
            try {
                læsObjekter();
            } catch (Exception e) {
                Alert fileAlert = new Alert(Alert.AlertType.ERROR, "mytunesfil.txt not found!", ButtonType.OK);
                fileAlert.showAndWait();
            }
        }
    }

    public void skrivObjekter() throws IOException {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream("mytunesfil.txt");
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
            objectOutputStream.writeInt(observablePlaylist.size());
            objectOutputStream.writeInt(alleSange.sangeListe.size());

            for (Playlist k : observablePlaylist) {
                objectOutputStream.writeObject(k);
            }

            for (Sang s : alleSange.sangeListe) {
                objectOutputStream.writeObject(s);
            }

            System.out.println("Der er udskrevet " + observablePlaylist.size() + " poster.\n");
            objectOutputStream.flush();
            objectOutputStream.close();
        } catch (IOException IOE) {
            Alert gemAlert = new Alert(Alert.AlertType.ERROR, "Dine playlister kunne ikke gemmes!", ButtonType.OK);
            gemAlert.showAndWait();
        }
    }

    public void læsObjekter() throws IOException, ClassNotFoundException {
        FileInputStream fileInputStream = new FileInputStream("mytunesfil.txt");
        ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
        System.out.println("Playlister læses ind:");
        int antal = objectInputStream.readInt();
        int antalSange = objectInputStream.readInt();

        observablePlaylist.clear();
        alleSange.sangeListe.clear();

        for (int i = 0; i < antal; ++i) {
            Playlist k = (Playlist) objectInputStream.readObject();
            observablePlaylist.add(k);
            System.out.println(k);
        }

        for (int i = 0; i < antalSange; ++i) {
            Sang s = (Sang) objectInputStream.readObject();
            alleSange.sangeListe.add(s);
            System.out.println(s.getSongTitle());
        }

        System.out.println("Der er indlæst " + antal + " poster.\n");
        objectInputStream.close();
    }
}