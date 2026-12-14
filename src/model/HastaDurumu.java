package model;

// Ortak Kısım
// Hasta durumları: Sırada, Muayenede, Tamamlandı
public class HastaDurumu {
    public static final String SIRADA = "Sırada";
    public static final String MUAYENEDE = "Muayenede";
    public static final String TAMAMLANDI = "Tamamlandı";

    public static int gosterimSirasi(String durum) {
        switch (durum) {
            case SIRADA:
                return 1;
            case MUAYENEDE:
                return 2;
            case TAMAMLANDI:
                return 3;
            default:
                return 4;
        }
    }
}
