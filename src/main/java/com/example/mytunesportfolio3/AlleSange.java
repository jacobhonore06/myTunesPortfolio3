package com.example.mytunesportfolio3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.Optional;


/*
Denne klasse indeholder et dialogvindue, hvor alle sange bliver vist, og der er en søgefunktion.
Vi laver koden til dette dialogvindue i denne klasse, for at have et bedre overblik i controlleren.
 */

public class AlleSange {

    public ObservableList<Sang> sangeListe = FXCollections.observableArrayList();
    private ArrayList<MediaPlayer> players = new ArrayList<>();
    private ObservableList<Playlist> playlister;
    private myTunesController controller;

    public AlleSange(myTunesController controller) {
        this.controller = controller;
    }

    public void setPlaylister(ObservableList<Playlist> playlister) {
        this.playlister = playlister;
    }

    public void indlaesMappe(String mappeSti) {

        File mappe = new File(mappeSti);
        File[] filer = mappe.listFiles(
                (m, navn) -> navn.toLowerCase().endsWith(".mp3")
                        || navn.toLowerCase().endsWith(".wav"));

        if (filer == null) {
            System.out.println("Mappen findes ikke: " + mappeSti);
            return;
        }

        for (File fil : filer) {
            String titel = fil.getName().replaceFirst("\\.[^.]+$", "");
            Sang sang = new Sang(titel, "Ukendt", 0, "Ukendt", "Ukendt");
            sang.setFil(fil.toURI().toString());
            sangeListe.add(sang);


            MediaPlayer mp = new MediaPlayer(new Media(sang.getFil()));
            players.add(mp);
            mp.setOnReady(() -> {
                sang.setSongDuration((int) mp.getMedia().getDuration().toSeconds());
                //sangeListe.set(sangeListe.indexOf(sang), sang);
                int i = sangeListe.indexOf(sang);
                if (i >= 0) {
                    sangeListe.set(i, sang);
                }

            });
        }
    }

    public void opretDialog() {
        Dialog<ButtonType> dialogVindue = new Dialog<>();
        dialogVindue.setTitle("Alle sange");
        dialogVindue.setHeaderText("Alle sange");
        dialogVindue.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField alleSangeSøg = new TextField();
        Button søgKnap = new Button("Søg");
        Button newSong = new Button("New");
        Button editSong = new Button("add to playlist");
        Button deleteSang = new Button("Delete");

        TableView<Sang> alleSange = new TableView<>();
        TableColumn<Sang, String> TitleColumn = new TableColumn<>("Title");
        TableColumn<Sang, String> ArtistColumn = new TableColumn<>("Artist");
        TableColumn<Sang, String> DurationColumn = new TableColumn<>("Duration");
        //TableColumn<Sang, String> GenreColumn = new TableColumn<>("Genre");
        //TableColumn<Sang, String> AlbumColumn = new TableColumn<>("Album");

        //Tilføjet for at dialogvindue ser pænere ud --> udfylder bedre
        alleSange.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        alleSange.setPrefWidth(350);

        TitleColumn.setCellValueFactory(new PropertyValueFactory<>("songTitle"));
        ArtistColumn.setCellValueFactory(new PropertyValueFactory<>("songArtist"));
        DurationColumn.setCellValueFactory(new PropertyValueFactory<>("songDuration"));
        //GenreColumn.setCellValueFactory(new PropertyValueFactory<>("songGenre"));
        //AlbumColumn.setCellValueFactory(new PropertyValueFactory<>("songAlbum"));

        alleSange.getColumns().addAll(TitleColumn, ArtistColumn, DurationColumn/*, GenreColumn, AlbumColumn*/);

        alleSange.setItems(sangeListe);

        alleSange.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        deleteSang.setOnAction(event -> {
            Alert alert = new Alert(Alert.AlertType.WARNING,
                    "You cant undo this decision, do you understand that?!?",
                    ButtonType.YES, ButtonType.CANCEL);
            event.consume();

            Optional<ButtonType> svar = alert.showAndWait();

            if (svar.isPresent() && svar.get() == ButtonType.YES) {
                try {
                    sangeListe.remove(alleSange.getSelectionModel().getSelectedIndex());

                } catch (IndexOutOfBoundsException e) {
                    System.out.println("listen er tom");
                }
            }
        });


        newSong.setOnAction(event -> {
            newSongDialog();
        });

        editSong.setOnAction(event -> {
            ArrayList<Sang> valgteSange = new ArrayList<>(alleSange.getSelectionModel().getSelectedItems());
            if (valgteSange.isEmpty()) return;
            addSongDialog(valgteSange);
        });

        søgKnap.setOnAction(event -> {
            String search = alleSangeSøg.getText().trim().toLowerCase();
            if (search.isEmpty()) {
                alleSange.setItems(sangeListe);
                return;
            }
            ObservableList<Sang> finde = FXCollections.observableArrayList();
            for (Sang s : sangeListe) {
                String titel = s.getSongTitle().toLowerCase();
                if (titel.startsWith(search) || titel.contains(" " + search)) {
                    finde.add(s);
                }
            }
            alleSange.setItems(finde);
        });

        HBox hBox = new HBox(10, alleSangeSøg, søgKnap);
        hBox.setAlignment(Pos.CENTER_RIGHT);

        HBox hBoxKnapper = new HBox(50, newSong, editSong, deleteSang);
        hBoxKnapper.setAlignment(Pos.CENTER);

        dialogVindue.getDialogPane().setContent(new VBox(10, hBox, alleSange, hBoxKnapper));
        dialogVindue.show();
    }

    public void addSongDialog(ArrayList<Sang> sange) {
        Dialog<ButtonType> editSongDialog = new Dialog<>();
        editSongDialog.setTitle("Add song");
        editSongDialog.setHeaderText("Add song");
        editSongDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Playlist> valg = new ComboBox<>(playlister);
        valg.setPromptText("Vælg playliste");
        editSongDialog.getDialogPane().setContent(new VBox(10, valg));

        Optional<ButtonType> svar = editSongDialog.showAndWait();
        if (svar.isPresent() && svar.get() == ButtonType.OK) {
            Playlist p = valg.getValue();
            if (p != null) {
                for (Sang s : sange) {
                    Sang kopi = new Sang(s.getSongTitle(), s.getSongArtist(), s.getDurationSeconds(), s.getSongGenre(), s.getSongAlbum());
                    kopi.setFil(s.getFil());
                    p.tilføjSongs(kopi);
                }
                controller.updateSongNumber(p.getSangeListe());
                controller.playlists.refresh();

            }
        }
    }

    private File valgt;

    public void newSongDialog() {
        Dialog<ButtonType> newSongDialog = new Dialog<>();
        newSongDialog.setTitle("New song");
        newSongDialog.setHeaderText("New song");
        newSongDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Label labelSong = new Label("Sang: ");
        TextField song = new TextField();
        HBox h1 = new HBox(5, labelSong, song);

        Label labelArtist = new Label("Artist: ");
        TextField artist = new TextField();
        HBox h2 = new HBox(5, labelArtist, artist);

        Label labelCategory = new Label("Category: ");
        ComboBox<String> categoryBoks = new ComboBox<>();
        categoryBoks.getItems().addAll("Pop", "Klassik", "Techno", "Rock");
        categoryBoks.setPromptText("Vælg genre");
        HBox h3 = new HBox(5, labelCategory, categoryBoks);

        Label labelTid = new Label("Tid: ");
        Label tidInfo = new Label("bliver taget automatisk");
        HBox h4 = new HBox(5, labelTid, tidInfo);

        Label labelFile = new Label("File: ");
        TextField fileName = new TextField();
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sounds", "*.mp3", "*.wav"));
        //File startmappe = new File("/Users/jacobhonore/Library/CloudStorage/OneDrive-SyddanskErhvervsakademi 2/SCO1/Java/JavaFX/musik");
        File startmappe = new File("C:\\Desktop\\Proggramering\\musik");
        if (startmappe.exists()) {
            fileChooser.setInitialDirectory(startmappe);
        }
        Button addSong = new Button("Add songs");
        addSong.setOnAction(event1 -> {
            File fil = fileChooser.showOpenDialog(addSong.getScene().getWindow());
            if (fil != null) {
                valgt = fil;
                addSong.setText(fil.getName());
                fileName.setText(fil.getName());
                song.setText(fil.getName().replaceFirst("\\.[^.]+$", ""));
                artist.setText("");

                for (Sang s : sangeListe) { //løber sangeliste igennem
                    if (fil.toURI().toString().equals(s.getFil())) { //hvis filens uri matcher filen så sætter den artist selv
                        artist.setText(s.getSongArtist());
                    }
                }

            }
        });
        HBox h5 = new HBox(5, labelFile, fileName, addSong);

        newSongDialog.getDialogPane().setContent(new VBox(10, h1, h2, h3, h4, h5));

        Optional<ButtonType> knap = newSongDialog.showAndWait();

        if (knap.isPresent() && knap.get() == ButtonType.OK) {
            try {
                String titel = song.getText();
                String kunstner = artist.getText();
                String kategorie = categoryBoks.getValue();
                String filen = fileName.getText();

                if (titel.isEmpty() || kunstner.isEmpty() || kategorie == null || filen.isEmpty()) {
                    System.out.println("Du skal udfylde alt");
                    return;
                }

                Sang s = new Sang(song.getText(), artist.getText(), 0, categoryBoks.getValue(), fileName.getText());
                s.setFil(valgt.toURI().toString()); //Gemmer filens placering
                sangeListe.add(s);

                MediaPlayer mp = new MediaPlayer(new Media(s.getFil()));
                players.add(mp);
                mp.setOnReady(() -> {
                    s.setSongDuration((int) mp.getMedia().getDuration().toSeconds());
                    int i = sangeListe.indexOf(s);
                    if (i >= 0) {
                        sangeListe.set(i, s);
                    }
                });

            } catch (NumberFormatException e) {
                System.out.println("der gik noget galt");
            }
        }
    }
}
