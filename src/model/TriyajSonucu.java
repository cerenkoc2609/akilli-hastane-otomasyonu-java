package model;

import java.util.ArrayList;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Triyaj sonucu: puan, alan ve gerekçeler
public class TriyajSonucu {
    private int puan;
    private String seviye;
    private ArrayList<String> gerekceler;
    private boolean kritikBulguVar;

    public TriyajSonucu(int puan, String seviye, ArrayList<String> gerekceler, boolean kritikBulguVar) {
        this.puan = puan;
        this.seviye = seviye;
        this.gerekceler = gerekceler;
        this.kritikBulguVar = kritikBulguVar;
    }

    public int getPuan() {
        return puan;
    }

    public String getSeviye() {
        return seviye;
    }

    public ArrayList<String> getGerekceler() {
        return gerekceler;
    }

    public boolean isKritikBulguVar() {
        return kritikBulguVar;
    }
}
