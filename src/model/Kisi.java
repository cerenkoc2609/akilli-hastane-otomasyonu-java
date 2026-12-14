package model;

import yardimci.Dogrulama;

// Ortak Kısım
// Hasta ve personelin ortak üst sınıfı
public abstract class Kisi {
    private int id;
    private String ad;
    private String soyad;
    private String tcKimlikNo;

    protected Kisi(int id, String ad, String soyad, String tcKimlikNo) {
        if (id <= 0) {
            throw new IllegalArgumentException("Kayıt numarası 0'dan büyük olmalıdır!");
        }
        this.id = id;
        setAd(ad);
        setSoyad(soyad);
        setTcKimlikNo(tcKimlikNo);
    }

    // Soyut metotlar

    public abstract String getRolAdi();

    public abstract String ozetBilgi();

    // Getter - setter

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        if (Dogrulama.bosMu(ad)) {
            throw new IllegalArgumentException("Ad boş bırakılamaz!");
        }
        if (!Dogrulama.sadeceHarfMi(ad)) {
            throw new IllegalArgumentException("Ad sadece harflerden oluşmalıdır!");
        }
        if (ad.trim().length() > 30) {
            throw new IllegalArgumentException("Ad en fazla 30 karakter olabilir!");
        }
        this.ad = ad.trim();
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        if (Dogrulama.bosMu(soyad)) {
            throw new IllegalArgumentException("Soyad boş bırakılamaz!");
        }
        if (!Dogrulama.sadeceHarfMi(soyad)) {
            throw new IllegalArgumentException("Soyad sadece harflerden oluşmalıdır!");
        }
        if (soyad.trim().length() > 30) {
            throw new IllegalArgumentException("Soyad en fazla 30 karakter olabilir!");
        }
        this.soyad = soyad.trim();
    }

    public String getTcKimlikNo() {
        return tcKimlikNo;
    }

    public void setTcKimlikNo(String tcKimlikNo) {
        if (!Dogrulama.tcGecerliMi(tcKimlikNo)) {
            throw new IllegalArgumentException("Geçersiz T.C. Kimlik No! 11 haneli olmalı, sadece rakam içermeli ve 0 ile başlamamalıdır.");
        }
        this.tcKimlikNo = tcKimlikNo.trim();
    }

    public String getMaskeliTc() {
        return tcKimlikNo.substring(0, 3) + "*****" + tcKimlikNo.substring(8);
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    @Override
    public String toString() {
        return getAdSoyad();
    }
}
