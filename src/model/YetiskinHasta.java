package model;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Yetişkin hasta (18-64 yaş)
public class YetiskinHasta extends Hasta {
    public YetiskinHasta(int id, String ad, String soyad, String tcKimlikNo, int yas, String cinsiyet,
                         String sikayet, VitalBulgular vitaller) {
        super(id, ad, soyad, tcKimlikNo, yas, cinsiyet, sikayet, vitaller);
    }

    @Override
    public String getRolAdi() {
        return "Yetişkin Hasta";
    }

    @Override
    public int yasRiskPuani() {
        return 0;
    }

    @Override
    public void setYas(int yas) {
        if (yas < 18 || yas > 64) {
            throw new IllegalArgumentException("Yetişkin hastanın yaşı 18 ile 64 arasında olmalıdır!");
        }
        super.setYas(yas);
    }
}
