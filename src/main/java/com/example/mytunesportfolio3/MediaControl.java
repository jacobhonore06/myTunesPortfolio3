package com.example.mytunesportfolio3;

import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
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

    private List<File> songs = new ArrayList<>();
    private int songIndex = 0;

    public MediaControl(Button playButton,/* Slider timeSlider, ProgressBar pb, Label playTime,*/ Slider volumeSlider) {
        this.playButton = playButton;
        this.timeSlider = timeSlider;
        this.pb = pb;
        this.playTime = playTime;
        this.volumeSlider = volumeSlider;

        timeSlider.valueProperty().addListener(new InvalidationListener() {
            public void invalidated(Observable ov) {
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
                if (volumeSlider.isValueChanging()) {
                    mp.setVolume(volumeSlider.getValue() / 100.0);
                }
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
                if (!repeat) {
                    playButton.setText(">");
                    stopRequested = true;
                    atEndOfMedia = true;
                }
            }
        });
    }

    private String loadSong() {
        Media media = new Media(songs.get(songIndex).toURI().toString());
        setupPlayer(new MediaPlayer(media));
        return songs.get(songIndex).getName();
    }

    public void setSongs(List<File> songs) {
        this.songs = songs;
    }

    public String playPause() {
        if (mp == null) loadSong();

        Status status = mp.getStatus();

        if (status == Status.UNKNOWN || status == Status.HALTED) {
            return songs.get(songIndex).getName();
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
        return songs.get(songIndex).getName();
    }

    public String next() {
        songIndex++;
        if (songIndex >= songs.size()) songIndex = 0;
        String name = loadSong();
        mp.play();
        return name;
    }

    public String back() {
        songIndex--;
        if (songIndex < 0) songIndex = songs.size() - 1;
        String name = loadSong();
        mp.play();
        return name;
    }

    protected void updateValues() { ... }
    private static String formatTime(Duration elapsed, Duration duration) { ... }
}