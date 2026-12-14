package model;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Yaşlı hasta (65 yaş ve üstü), her zaman +1 risk puanı
public class YasliHasta extends Hasta {
    public YasliHasta(int id, String ad, String soyad, String tcKimlikNo, int yas, String cinsiyet,
                      String sikayet, VitalBulgular vitaller) {
        super(id, ad, soyad, tcKimlikNo, yas, cinsiyet, sikayet, vitaller);
    }

    @Override
    public String getRolAdi() {
        return "Yaşlı Hasta";
    }

    @Override
    public int yasRiskPuani() {
        return 1;
    }

    @Override
    public void setYas(int yas) {
        if (yas < 65) {
            throw new IllegalArgumentException("Yaşlı hastanın yaşı 65 veya üzeri olmalıdır!");
        }
        super.setYas(yas);
    }
}
