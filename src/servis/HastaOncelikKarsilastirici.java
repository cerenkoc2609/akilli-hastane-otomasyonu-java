package servis;

import model.Hasta;
import model.HastaDurumu;
import model.TriyajSeviyesi;

import java.util.Comparator;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Hastaları öncelik sırasına göre sıralayan Comparator
public class HastaOncelikKarsilastirici implements Comparator<Hasta> {
    @Override
    public int compare(Hasta a, Hasta b) {
        // 1) Durum
        int durumA = HastaDurumu.gosterimSirasi(a.getDurum());
        int durumB = HastaDurumu.gosterimSirasi(b.getDurum());
        if (durumA != durumB) {
            return durumA - durumB;
        }

        // 2) Triyaj alanı
        int oncelikA = TriyajSeviyesi.oncelik(a.getTriyajSeviyesi());
        int oncelikB = TriyajSeviyesi.oncelik(b.getTriyajSeviyesi());
        if (oncelikA != oncelikB) {
            return oncelikA - oncelikB;
        }

        // 3) Puanı yüksek olan önce
        if (a.getTriyajPuani() != b.getTriyajPuani()) {
            return b.getTriyajPuani() - a.getTriyajPuani();
        }

        // 4) Önce gelen önce
        return a.getId() - b.getId();
    }
}
