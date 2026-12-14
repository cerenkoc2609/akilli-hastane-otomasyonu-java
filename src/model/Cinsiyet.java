package model;

// Ortak Kısım
// Cinsiyet seçenekleri
public class Cinsiyet {
    public static final String KADIN = "Kadın";
    public static final String ERKEK = "Erkek";

    public static boolean gecerliMi(String cinsiyet) {
        return KADIN.equals(cinsiyet) || ERKEK.equals(cinsiyet);
    }
}
