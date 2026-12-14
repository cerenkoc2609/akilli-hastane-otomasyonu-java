package model;

import yardimci.Dogrulama;

// Ortak Kısım
// Doktor ve hemşirenin ortak üst sınıfı
public abstract class Personel extends Kisi {
    private String birim;

    protected Personel(int id, String ad, String soyad, String tcKimlikNo, String birim) {
        super(id, ad, soyad, tcKimlikNo);
        setBirim(birim);
    }

    public abstract String gorevTanimi();

    public String getBirim() {
        return birim;
    }

    public void setBirim(String birim) {
        if (Dogrulama.bosMu(birim)) {
            throw new IllegalArgumentException("Birim boş bırakılamaz!");
        }
        this.birim = birim.trim();
    }
}
