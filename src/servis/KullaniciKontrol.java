package servis;

import yardimci.Dogrulama;

// Ortak Kısım
// Personel girişi ve rol yetkileri
public class KullaniciKontrol {
    public static final String YONETICI = "Yönetici";
    public static final String DOKTOR = "Doktor";
    public static final String HEMSIRE = "Hemşire";

    // Hesaplar: aynı sıradaki kullanıcı adı, şifre ve rol bir hesaptır
    private static final String[] KULLANICI_ADLARI = {"admin", "doktor", "hemsire"};
    private static final String[] SIFRELER = {"admin123", "doktor123", "hemsire123"};
    private static final String[] ROLLER = {YONETICI, DOKTOR, HEMSIRE};

    public static final int DENEME_HAKKI = 3;

    // Giriş doğruysa kullanıcının rolünü, yanlışsa null döndürür
    // Kullanıcı adında büyük küçük harf fark etmez, şifrede eder
    public static String girisYap(String kullaniciAdi, String sifre) {
        if (Dogrulama.bosMu(kullaniciAdi) || Dogrulama.bosMu(sifre)) {
            return null;
        }
        for (int i = 0; i < KULLANICI_ADLARI.length; i++) {
            if (kullaniciAdi.trim().equalsIgnoreCase(KULLANICI_ADLARI[i]) && sifre.equals(SIFRELER[i])) {
                return ROLLER[i];
            }
        }
        return null;
    }

    // ---------------- Rol yetkileri ----------------

    // Hastayı çağırma, muayeneyi bitirme ve reçete yazma: yönetici ve doktor
    public static boolean muayeneYetkisiVarMi(String rol) {
        return rol.equals(YONETICI) || rol.equals(DOKTOR);
    }

    // Hasta silme, işlem geçmişi ve personel listesi: sadece yönetici
    public static boolean yoneticiMi(String rol) {
        return rol.equals(YONETICI);
    }
}
