package model;

import istisna.KapasiteAsimiException;
import yardimci.Dogrulama;

// Modül 2 - Poliklinik ve Doktor Yük Dengeleme
// Doktorun kapasitesi ve hasta kabul / taburcu işlemleri
public class Doktor extends Personel implements Kapasiteli {
    private String unvan;
    private int maxKapasite;
    private int aktifHastaSayisi = 0;

    public Doktor(int id, String unvan, String ad, String soyad, String tcKimlikNo, String birim, int maxKapasite) {
        super(id, ad, soyad, tcKimlikNo, birim);
        setUnvan(unvan);
        setMaxKapasite(maxKapasite);
    }

    // Çok biçimlilik

    @Override
    public String getRolAdi() {
        return "Doktor";
    }

    @Override
    public String gorevTanimi() {
        return "Muayene, tanı ve reçete";
    }

    @Override
    public String ozetBilgi() {
        return "Kapasite: " + aktifHastaSayisi + "/" + maxKapasite + " (%" + dolulukYuzdesi() + ")";
    }

    // Kapasite işlemleri

    public void hastaKabulEt() throws KapasiteAsimiException {
        if (doluMu()) {
            throw new KapasiteAsimiException(getUnvanliAd(), aktifHastaSayisi, maxKapasite);
        }
        aktifHastaSayisi++;
    }

    public void hastaTaburcuEt() {
        if (aktifHastaSayisi == 0) {
            throw new IllegalStateException(getUnvanliAd() + " üzerinde aktif hasta yok!");
        }
        aktifHastaSayisi--;
    }

    // Kapasiteli arayüzü

    @Override
    public int getMaxKapasite() {
        return maxKapasite;
    }

    @Override
    public int getAktifHastaSayisi() {
        return aktifHastaSayisi;
    }

    @Override
    public int dolulukYuzdesi() {
        return (int) Math.round(aktifHastaSayisi * 100.0 / maxKapasite);
    }

    @Override
    public boolean doluMu() {
        return aktifHastaSayisi >= maxKapasite;
    }

    @Override
    public boolean yogunMu() {
        return dolulukYuzdesi() >= UYARI_YUZDESI;
    }

    // Getter - setter

    public void setMaxKapasite(int maxKapasite) {
        if (maxKapasite < 1 || maxKapasite > 20) {
            throw new IllegalArgumentException("Doktor kapasitesi 1 ile 20 arasında olmalıdır!");
        }
        if (maxKapasite < aktifHastaSayisi) {
            throw new IllegalArgumentException("Kapasite, şu anki hasta sayısının (" + aktifHastaSayisi + ") altına düşürülemez!");
        }
        this.maxKapasite = maxKapasite;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        if (Dogrulama.bosMu(unvan)) {
            throw new IllegalArgumentException("Unvan boş bırakılamaz!");
        }
        this.unvan = unvan.trim();
    }

    public String getUnvanliAd() {
        return unvan + " " + getAdSoyad();
    }

    public String getKisaAd() {
        return "Dr. " + getAd().charAt(0) + ". " + getSoyad();
    }

    @Override
    public String toString() {
        return getUnvanliAd();
    }
}
