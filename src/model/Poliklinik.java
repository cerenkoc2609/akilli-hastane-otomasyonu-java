package model;

import istisna.KapasiteAsimiException;

import java.util.ArrayList;

// Modül 2 - Poliklinik ve Doktor Yük Dengeleme
// Poliklinik ve doktorlar arası yük dengeleme
public class Poliklinik implements Kapasiteli {
    private String ad;
    private ArrayList<Doktor> doktorlar = new ArrayList<>();

    public Poliklinik(String ad) {
        this.ad = ad;
    }

    public void doktorEkle(Doktor doktor) {
        doktorlar.add(doktor);
    }

    // Yük dengeleme: en az dolu doktoru bulur
    public Doktor enUygunDoktoruBul() throws KapasiteAsimiException {
        Doktor enUygun = null;
        for (Doktor doktor : doktorlar) {
            if (doktor.doluMu()) {
                continue;
            }
            if (enUygun == null || doktor.dolulukYuzdesi() < enUygun.dolulukYuzdesi()) {
                enUygun = doktor;
            }
        }
        if (enUygun == null) {
            throw new KapasiteAsimiException(ad + " polikliniği", getAktifHastaSayisi(), getMaxKapasite());
        }
        return enUygun;
    }

    // Kapasiteli arayüzü

    @Override
    public int getMaxKapasite() {
        int toplam = 0;
        for (Doktor doktor : doktorlar) {
            toplam += doktor.getMaxKapasite();
        }
        return toplam;
    }

    @Override
    public int getAktifHastaSayisi() {
        int toplam = 0;
        for (Doktor doktor : doktorlar) {
            toplam += doktor.getAktifHastaSayisi();
        }
        return toplam;
    }

    @Override
    public int dolulukYuzdesi() {
        if (getMaxKapasite() == 0) {
            return 100;
        }
        return (int) Math.round(getAktifHastaSayisi() * 100.0 / getMaxKapasite());
    }

    @Override
    public boolean doluMu() {
        return getAktifHastaSayisi() >= getMaxKapasite();
    }

    @Override
    public boolean yogunMu() {
        return dolulukYuzdesi() >= UYARI_YUZDESI;
    }

    public String getAd() {
        return ad;
    }

    public ArrayList<Doktor> getDoktorlar() {
        return new ArrayList<>(doktorlar);
    }

    @Override
    public String toString() {
        return ad;
    }
}
