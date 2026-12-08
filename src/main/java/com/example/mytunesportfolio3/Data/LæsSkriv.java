package com.example.mytunesportfolio3.Data;

import com.example.mytunesportfolio3.Logik.Playlist;
import com.example.mytunesportfolio3.Logik.Sang;

import java.io.*;
import java.util.List;

/*
    Her læser og skriver vi hvores Serializable
 */

public class LæsSkriv {

    public void skrivObjekter(List<Playlist> playlister, List<Sang> sange) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream("mytunesfil.txt");
        ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
        objectOutputStream.writeInt(playlister.size());
        objectOutputStream.writeInt(sange.size());

        for (Playlist k : playlister) {
            objectOutputStream.writeObject(k);
        }
        for (Sang s : sange) {
            objectOutputStream.writeObject(s);
        }
        objectOutputStream.flush();
        objectOutputStream.close();
    }

    public void læsObjekter(List<Playlist> playlister, List<Sang> sange) throws IOException, ClassNotFoundException {
        FileInputStream fileInputStream = new FileInputStream("mytunesfil.txt");
        ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
        int antal = objectInputStream.readInt();
        int antalSange = objectInputStream.readInt();

        playlister.clear();
        sange.clear();

        for (int i = 0; i < antal; ++i) {
            playlister.add((Playlist) objectInputStream.readObject());
        }
        for (int i = 0; i < antalSange; ++i) {
            sange.add((Sang) objectInputStream.readObject());
        }
        objectInputStream.close();
    }
}