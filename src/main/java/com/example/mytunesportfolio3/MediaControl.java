package com.example.mytunesportfolio3;

import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.MapChangeListener;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import javafx.scene.media.MediaPlayer.Status;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MediaControl {

    private MediaPlayer mp;
    private final boolean repeat = false;
    private boolean stopRequested = false;
    private boolean atEndOfMedia = false;
    private Duration duration;

    private Button playButton;
    private Slider timeSlider;
    private ProgressBar pb;
    private Label playTime;
    private Slider volumeSlider;
    public Label songLabel;

    private ImageView coverView;

    private List<File> songs = new ArrayList<>();
    private int songIndex = 0;

    public void setInfoControls(ImageView coverView) {
        this.coverView = coverView;
    }

    private Button volumeButton;

    public void setVolumeButton (Button volumeButton) {
        this.volumeButton = volumeButton;
    }

    public MediaControl(Button playButton, Slider timeSlider, ProgressBar pb, Label playTime, Slider volumeSlider, Label songLabel) {
        this.playButton = playButton;
        this.timeSlider = timeSlider;
        this.pb = pb;
        this.playTime = playTime;
        this.volumeSlider = volumeSlider;
        this.songLabel = songLabel;

        playButton.setText(">");

        timeSlider.valueProperty().addListener(new InvalidationListener() {
            public void invalidated(Observable ov) {
                if (duration == null || mp == null) return;

                if (timeSlider.isValueChanging()) {
                    mp.seek(duration.multiply(timeSlider.getValue() / 100.0));
                }
            }
        });

        timeSlider.valueProperty().addListener(new ChangeListener<Number>() {
            public void changed(ObservableValue<? extends Number> ov,
                                Number old_val, Number new_val) {
                pb.setProgress(new_val.doubleValue() / 100);
            }
        });

        volumeSlider.valueProperty().addListener(new InvalidationListener() {
            public void invalidated(Observable ov) {
                if (volumeSlider.isValueChanging() && mp != null) {
                    mp.setVolume(volumeSlider.getValue() / 100.0);
                }
            }
        });

        volumeSlider.valueProperty().addListener((obs, gammel, ny)-> {
            if (mp == null) {
                ImageView fullVolume = new ImageView(new Image(getClass().getResourceAsStream("/volume-up-line.png")));
                fullVolume.setFitWidth(16);
                fullVolume.setFitHeight(16);
                volumeButton.setGraphic(fullVolume);
            }
            if (volumeSlider.getValue() >50) {
                ImageView fullVolume = new ImageView(new Image(getClass().getResourceAsStream("/volume-up-line.png")));
                fullVolume.setFitWidth(16);
                fullVolume.setFitHeight(16);
                volumeButton.setGraphic(fullVolume);
            } else if (volumeSlider.getValue() < 50 && volumeSlider.getValue() >0) {
                ImageView mediumVolume = new ImageView(new Image(getClass().getResourceAsStream("/volume-down-line.png")));
                mediumVolume.setFitWidth(16);
                mediumVolume.setFitHeight(16);
                volumeButton.setGraphic(mediumVolume);
            } else if (volumeSlider.getValue() == 0) {
                ImageView muteVolume = new ImageView(new Image(getClass().getResourceAsStream("/volume-mute-line.png")));
                muteVolume.setFitWidth(16);
                muteVolume.setFitHeight(16);
                volumeButton.setGraphic(muteVolume);
            }
        });
    }

    private void setupPlayer(final MediaPlayer mp) {
        if (this.mp != null) {      // ryd op efter forrige sang
            this.mp.stop();
            this.mp.dispose();
        }
        this.mp = mp;
        duration = Duration.UNKNOWN;
        stopRequested = false;
        atEndOfMedia = false;

        mp.setVolume(volumeSlider.getValue() / 100.0);   // behold lydstyrken

        mp.currentTimeProperty().addListener(new InvalidationListener() {
            public void invalidated(Observable ov) {
                updateValues();
            }
        });

        mp.setOnPlaying(new Runnable() {
            public void run() {
                if (stopRequested) {
                    mp.pause();
                    stopRequested = false;
                } else {
                    playButton.setText("||");
                }
            }
        });

        mp.setOnPaused(new Runnable() {
            public void run() {
                playButton.setText(">");
            }
        });

        mp.setOnReady(new Runnable() {
            public void run() {
                duration = mp.getMedia().getDuration();
                updateValues();
            }
        });

        mp.setCycleCount(repeat ? MediaPlayer.INDEFINITE : 1);
        mp.setOnEndOfMedia(new Runnable() {
            public void run() {
                next();
            }
        });
    }

    private String loadSong() {
        try {
            Media media = new Media(songs.get(songIndex).toURI().toString());
            readMetadata(media);
            setupPlayer(new MediaPlayer(media));
            String name = songs.get(songIndex).getName().replaceFirst("\\.[^.]+$", "");
            songLabel.setText(name);
            return name;
        } catch (MediaException ME) {
            Alert mediaAlert = new Alert(Alert.AlertType.ERROR,
                    "Kunne ikke afspille sangen. Filen er muligvis flyttet, slettet eller dens format understøttes ikke.",
                    ButtonType.OK);
            mediaAlert.showAndWait();
            return "";
        }
    }

    private void readMetadata(Media media) {
        if (coverView != null) coverView.setImage(null);

        media.getMetadata().addListener((MapChangeListener<String, Object>) change -> {
            if (change.wasAdded()) {
                showMetadata(change.getKey(), change.getValueAdded());
            }
        });
        media.getMetadata().forEach(this::showMetadata);
    }

    private void showMetadata(String key, Object value) {
        Platform.runLater(() -> {
            if (key.equals("image") && coverView != null) coverView.setImage((Image) value);
        });
    }

    public void setSongs(List<File> songs) {
        this.songs = songs;
    }

    public String playPause() {
        if (mp == null) {
            loadSong();
            mp.play();
            return songs.get(songIndex).getName().replaceFirst("\\.[^.]+$", "");
        }

        Status status = mp.getStatus();

        if (status == Status.UNKNOWN || status == Status.HALTED) {
            return songs.get(songIndex).getName().replaceFirst("\\.[^.]+$", "");
        }

        if (status == Status.PAUSED
                || status == Status.READY
                || status == Status.STOPPED) {
            if (atEndOfMedia) {
                mp.seek(mp.getStartTime());
                atEndOfMedia = false;
            }
            mp.play();
        } else {
            mp.pause();
        }
        return songs.get(songIndex).getName().replaceFirst("\\.[^.]+$", "");
    }

    public String next() {
        songIndex++;
        if (songIndex >= songs.size()) songIndex = 0;
        String name = loadSong();
        mp.setAutoPlay(true);
        return name;
    }

    public String back() {
        songIndex--;
        if (songIndex < 0) songIndex = songs.size() - 1;
        String name = loadSong();
        mp.setAutoPlay(true);
        return name;
    }

    public String playFrom (List<File> filer, int index) {
        this.songs = filer;
        this.songIndex = index;
        String name = loadSong();
        mp.setAutoPlay(true);
        return name;
    }

    protected void updateValues() {
        if (playTime != null && timeSlider != null && volumeSlider != null) {
            Platform.runLater(new Runnable() {
                public void run() {
                    Duration currentTime = mp.getCurrentTime();
                    playTime.setText(formatTime(currentTime, duration));
                    timeSlider.setDisable(duration.isUnknown());
                    if (!timeSlider.isDisabled()
                            && duration.greaterThan(Duration.ZERO)
                            && !timeSlider.isValueChanging()) {
                        timeSlider.setValue(currentTime.divide(duration).toMillis()
                                * 100.0);
                    }
                    if (!volumeSlider.isValueChanging()) {
                        volumeSlider.setValue((int) Math.round(mp.getVolume()
                                * 100));
                    }

                }
            });
        }
    }

    private static String formatTime(Duration elapsed, Duration duration) { int intElapsed = (int) Math.floor(elapsed.toSeconds());
        int elapsedHours = intElapsed / (60 * 60);
        if (elapsedHours > 0) {
            intElapsed -= elapsedHours * 60 * 60;
        }
        int elapsedMinutes = intElapsed / 60;
        int elapsedSeconds = intElapsed - elapsedHours * 60 * 60
                - elapsedMinutes * 60;

        if (duration.greaterThan(Duration.ZERO)) {
            int intDuration = (int) Math.floor(duration.toSeconds());
            int durationHours = intDuration / (60 * 60);
            if (durationHours > 0) {
                intDuration -= durationHours * 60 * 60;
            }
            int durationMinutes = intDuration / 60;
            int durationSeconds = intDuration - durationHours * 60 * 60
                    - durationMinutes * 60;
            if (durationHours > 0) {
                return String.format("%d:%02d:%02d/%d:%02d:%02d",
                        elapsedHours, elapsedMinutes, elapsedSeconds,
                        durationHours, durationMinutes, durationSeconds);
            } else {
                return String.format("%02d:%02d/%02d:%02d",
                        elapsedMinutes, elapsedSeconds, durationMinutes,
                        durationSeconds);
            }
        } else {
            if (elapsedHours > 0) {
                return String.format("%d:%02d:%02d", elapsedHours,
                        elapsedMinutes, elapsedSeconds);
            } else {
                return String.format("%02d:%02d", elapsedMinutes,
                        elapsedSeconds);
            }
        }
    }
}