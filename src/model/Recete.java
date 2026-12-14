package model;

import java.util.ArrayList;

// Modül 1 - Reçete & İlaç Etkileşim
// Hastanın reçetesi ve engellenen ilaç denemeleri
public class Recete {
    private ArrayList<Ilac> ilaclar = new ArrayList<>();
    private ArrayList<String> engellenenDenemeler = new ArrayList<>();

    public void ilacEkle(Ilac ilac) {
        if (ilacVarMi(ilac.getAd())) {
            throw new IllegalArgumentException(ilac.getAd() + " zaten reçetede var!");
        }
        ilaclar.add(ilac);
    }

    public void ilacCikar(int sira) {
        ilaclar.remove(sira);
    }

    public boolean ilacVarMi(String ilacAdi) {
        for (Ilac ilac : ilaclar) {
            if (ilac.getAd().equals(ilacAdi)) {
                return true;
            }
        }
        return false;
    }

    public void engellenenEkle(String aciklama) {
        engellenenDenemeler.add(aciklama);
    }

    public ArrayList<Ilac> getIlaclar() {
        return new ArrayList<>(ilaclar);
    }

    public ArrayList<String> getEngellenenDenemeler() {
        return new ArrayList<>(engellenenDenemeler);
    }

    public int ilacSayisi() {
        return ilaclar.size();
    }
}
