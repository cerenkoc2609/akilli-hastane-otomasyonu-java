package model;

// Modül 2 - Poliklinik ve Doktor Yük Dengeleme
// Doktor ve poliklinik için kapasite arayüzü
public interface Kapasiteli {
    int UYARI_YUZDESI = 85;

    int getMaxKapasite();

    int getAktifHastaSayisi();

    int dolulukYuzdesi();

    boolean doluMu();

    boolean yogunMu();
}
