package model;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Triyaj alanları ve öncelikleri
public class TriyajSeviyesi {
    public static final String KIRMIZI = "Kırmızı Alan";
    public static final String SARI = "Sarı Alan";
    public static final String YESIL = "Yeşil Alan";

    public static int oncelik(String seviye) {
        switch (seviye) {
            case KIRMIZI:
                return 1;
            case SARI:
                return 2;
            case YESIL:
                return 3;
            default:
                return 4;
        }
    }

    public static String hedefSure(String seviye) {
        switch (seviye) {
            case KIRMIZI:
                return "Hemen müdahale";
            case SARI:
                return "En geç 30 dk";
            case YESIL:
                return "En geç 120 dk";
            default:
                return "-";
        }
    }
}
