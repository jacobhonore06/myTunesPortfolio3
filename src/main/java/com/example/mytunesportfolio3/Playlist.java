package com.example.mytunesportfolio3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.Serializable;
import java.util.ArrayList;

/*
Denne klasse indeholder information omkring hvad en playlist skal indeholde herunder getters/setters til at få
og give informationer, duration og andet til playlisten.
 */

public class Playlist implements Serializable {
    private static final long serialVersionUID = 2L;

    private String name;
    private int songs;
    private int time;
    private ArrayList<Sang> sange = new ArrayList<>();
    private transient ObservableList<Sang> sangeListe;

    public ObservableList<Sang> getSangeListe() {
        if (sangeListe == null) {
            sangeListe = FXCollections.observableList(sange);
        }
        return sangeListe;
    }

    public Playlist (String name1, int songs1, int time1) {
        this.name = name1;
        this.songs = songs1;
        this.time = time1;
    }

    public ArrayList<Sang> getSange () {
        return sange;
    }
    public void tilføjSongs(Sang s) {
        getSangeListe().add(s);
    }
    public void tilføjSange(Sang sang) {sange.add(sang);}

    public String getName () {
        return name;
    }
    public void setName (String n) {
        this.name = n;
    }

    public String getSongs () {
        return String.valueOf(sange.size());
    }
    public void setSongs (int s) {
        this.songs = s;
    }

    public String getTime () {
        int total = 0;
        for (Sang s : sange) {
            total += s.getDurationSeconds();
        }
        int timer    = total / 3600;
        int minutter = (total % 3600) / 60;
        int sekunder = total % 60;
        return String.format("%d:%02d:%02d", timer, minutter, sekunder);
    }
    public void setTime (int t) {
        this.time = t;
    }

    @Override
    public String toString() {
        return getName();
    }
}