package model;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Çocuk hasta (0-17 yaş), 5 yaş altına +1 risk puanı
public class CocukHasta extends Hasta {
    public CocukHasta(int id, String ad, String soyad, String tcKimlikNo, int yas, String cinsiyet,
                      String sikayet, VitalBulgular vitaller) {
        super(id, ad, soyad, tcKimlikNo, yas, cinsiyet, sikayet, vitaller);
    }

    @Override
    public String getRolAdi() {
        return "Çocuk Hasta";
    }

    @Override
    public int yasRiskPuani() {
        if (getYas() < 5) {
            return 1;
        }
        return 0;
    }

    @Override
    public void setYas(int yas) {
        if (yas >= 18) {
            throw new IllegalArgumentException("Çocuk hastanın yaşı 18'den küçük olmalıdır!");
        }
        super.setYas(yas);
    }
}
