package model;

import yardimci.Dogrulama;

import java.util.ArrayList;

// Modül 1 - Reçete & İlaç Etkileşim
// İlaç bilgileri, riskli durumları ve etkileştiği ilaçlar
public class Ilac {
    private String ad;
    private String grup;
    private ArrayList<String> riskliDurumlar = new ArrayList<>();
    private ArrayList<String> etkilesenIlaclar = new ArrayList<>();

    public Ilac(String ad, String grup, String[] riskliDurumlar, String[] etkilesenIlaclar) {
        if (Dogrulama.bosMu(ad)) {
            throw new IllegalArgumentException("İlaç adı boş bırakılamaz!");
        }
        this.ad = ad;
        this.grup = grup;
        for (String durum : riskliDurumlar) {
            this.riskliDurumlar.add(durum);
        }
        for (String ilacAdi : etkilesenIlaclar) {
            this.etkilesenIlaclar.add(ilacAdi);
        }
    }

    public boolean etkilesimVarMi(Ilac digerIlac) {
        return etkilesenIlaclar.contains(digerIlac.getAd()) || digerIlac.etkilesenIlaclar.contains(ad);
    }

    public String getAd() {
        return ad;
    }

    public String getGrup() {
        return grup;
    }

    public ArrayList<String> getRiskliDurumlar() {
        return new ArrayList<>(riskliDurumlar);
    }

    @Override
    public String toString() {
        return ad + " (" + grup + ")";
    }
}
