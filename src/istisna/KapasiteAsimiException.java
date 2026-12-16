package istisna;

// Modül 2 - Poliklinik ve Doktor Yük Dengeleme
// Poliklinikteki bütün doktorlar doluyken verilen hata
public class KapasiteAsimiException extends Exception {
    public KapasiteAsimiException(String birimAdi, int aktifHastaSayisi, int maxKapasite) {
        super(birimAdi + " kapasitesi dolu! (" + aktifHastaSayisi + "/" + maxKapasite + ") Yeni hasta kabul edilemez.");
    }
}
