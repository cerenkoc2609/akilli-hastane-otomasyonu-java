package yardimci;

// Ortak Kısım
// Ad, T.C. No ve değer aralığı kontrolleri
public class Dogrulama {
    public static boolean bosMu(String metin) {
        return metin == null || metin.trim().isEmpty();
    }

    public static boolean sadeceHarfMi(String metin) {
        if (bosMu(metin)) {
            return false;
        }
        for (char karakter : metin.trim().toCharArray()) {
            if (!Character.isLetter(karakter) && karakter != ' ') {
                return false;
            }
        }
        return true;
    }

    public static boolean araliktaMi(double deger, double min, double max) {
        return deger >= min && deger <= max;
    }

    public static boolean araliktaMi(int deger, int min, int max) {
        return deger >= min && deger <= max;
    }

    // T.C. Kimlik No: 11 hane, sadece rakam, 0 ile başlayamaz
    public static boolean tcGecerliMi(String tc) {
        if (tc == null) {
            return false;
        }
        tc = tc.trim();
        if (tc.length() != 11) {
            return false;
        }
        for (int i = 0; i < tc.length(); i++) {
            if (!Character.isDigit(tc.charAt(i))) {
                return false;
            }
        }
        if (tc.charAt(0) == '0') {
            return false;
        }
        return true;
    }
}
