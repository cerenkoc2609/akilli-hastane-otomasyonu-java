package model;

// Ortak Kısım
// Hemşire sınıfı
public class Hemsire extends Personel {
    private String vardiya;

    public Hemsire(int id, String ad, String soyad, String tcKimlikNo, String birim, String vardiya) {
        super(id, ad, soyad, tcKimlikNo, birim);
        setVardiya(vardiya);
    }

    @Override
    public String getRolAdi() {
        return "Hemşire";
    }

    @Override
    public String gorevTanimi() {
        return "Triyaj ve vital bulgu takibi";
    }

    @Override
    public String ozetBilgi() {
        return "Vardiya: " + vardiya;
    }

    public String getVardiya() {
        return vardiya;
    }

    public void setVardiya(String vardiya) {
        if (vardiya == null) {
            throw new IllegalArgumentException("Vardiya boş bırakılamaz!");
        }
        switch (vardiya) {
            case "Gündüz":
            case "Gece":
            case "Nöbet":
                this.vardiya = vardiya;
                break;
            default:
                throw new IllegalArgumentException("Geçersiz vardiya! (Gündüz, Gece veya Nöbet olmalıdır)");
        }
    }
}
