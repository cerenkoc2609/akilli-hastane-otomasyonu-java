package test;

import istisna.IlacEtkilesimException;
import istisna.KapasiteAsimiException;
import model.Cinsiyet;
import model.CocukHasta;
import model.Doktor;
import model.Hasta;
import model.HastaDurumu;
import model.Poliklinik;
import model.RiskEtiketi;
import model.TriyajSeviyesi;
import model.TriyajSonucu;
import model.VitalBulgular;
import model.YasliHasta;
import model.YetiskinHasta;
import servis.HastaOncelikKarsilastirici;
import servis.HastaneYoneticisi;
import servis.KullaniciKontrol;
import servis.ReceteKontrolServisi;
import servis.TriyajMotoru;
import tasarim.DolulukCubugu;
import tasarim.Tema;
import yardimci.Dogrulama;
import yardimci.IstatistikHesaplayici;

import java.util.ArrayList;

// Birim Testleri
// Hatalı veri girişi ve kural testleri
public class SistemTestleri {
    private static int basarili = 0;
    private static int basarisiz = 0;

    // Örnek T.C. numaraları (gerçek değil)
    private static final String TC1 = "15500875416";
    private static final String TC2 = "85177992266";
    private static final String TC3 = "93695793180";
    private static final String TC4 = "96032080738";
    private static final String TC5 = "47028382206";

    public static void main(String[] args) {
        System.out.println("AKILLI HASTANE - BİRİM TESTLERİ (kasıtlı hatalı veri girişi)");

        try {
            veriDogrulamaTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            hastaTuruTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            triyajTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            siralamaTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            receteTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            kapasiteTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            hastaneYoneticisiTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            saatlikOlcumTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            istatistikTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }
        try {
            girisVeGecmisTestleri();
        } catch (Exception e) {
            beklenmeyenHata(e);
        }

        System.out.println();
        System.out.println("SONUÇ: " + basarili + " başarılı, " + basarisiz + " başarısız"
                + " (toplam " + (basarili + basarisiz) + " test)");
    }

    // 1) Veri doğrulama

    private static void veriDogrulamaTestleri() {
        baslik("1) Veri doğrulama ve kapsülleme");

        try {
            new YetiskinHasta(1, "", "Test", TC1, 30, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "Boş ad reddedilmeli", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Boş ad reddedilmeli", e.getMessage());
        }

        try {
            new YetiskinHasta(1, "Ali3", "Test", TC1, 30, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "Adda rakam reddedilmeli (Ali3)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Adda rakam reddedilmeli (Ali3)", e.getMessage());
        }

        try {
            new YetiskinHasta(1, "Ali", "Test", "01234567890", 30, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "0 ile başlayan T.C. ile hasta oluşturulamamalı (01234567890)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "0 ile başlayan T.C. ile hasta oluşturulamamalı (01234567890)", e.getMessage());
        }

        sonuc(!Dogrulama.tcGecerliMi("155008754160"), "12 haneli T.C. reddedilmeli", "tcGecerliMi = false");
        sonuc(!Dogrulama.tcGecerliMi(""), "Boş T.C. reddedilmeli", "tcGecerliMi = false");
        sonuc(!Dogrulama.tcGecerliMi("1550087541"), "10 haneli T.C. reddedilmeli", "tcGecerliMi = false");
        sonuc(!Dogrulama.tcGecerliMi("1550087541A"), "Harf içeren T.C. reddedilmeli", "tcGecerliMi = false");
        sonuc(!Dogrulama.tcGecerliMi("05500875416"), "0 ile başlayan T.C. reddedilmeli", "tcGecerliMi = false");
        sonuc(Dogrulama.tcGecerliMi(TC1), "Geçerli T.C. kabul edilmeli", TC1);

        try {
            new CocukHasta(1, "Ali", "Test", TC1, -5, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "Negatif yaş reddedilmeli (-5)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Negatif yaş reddedilmeli (-5)", e.getMessage());
        }

        try {
            new YasliHasta(1, "Ali", "Test", TC1, 121, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "121 yaş reddedilmeli", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "121 yaş reddedilmeli", e.getMessage());
        }

        try {
            new YetiskinHasta(1, "Ali", "Test", TC1, 30, "Bilinmiyor", "Baş ağrısı", normalVital());
            sonuc(false, "Geçersiz cinsiyet reddedilmeli", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Geçersiz cinsiyet reddedilmeli", e.getMessage());
        }

        Hasta erkekHasta = new YetiskinHasta(1, "Ali", "Test", TC1, 30, Cinsiyet.ERKEK, "Karın ağrısı", normalVital());
        try {
            erkekHasta.kronikDurumEkle(RiskEtiketi.HAMILELIK);
            sonuc(false, "Erkek hastaya hamilelik eklenememeli", "Hamilelik eklendi!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Erkek hastaya hamilelik eklenememeli", e.getMessage());
        }

        boolean sinirlarKabul = hamilelikEklenebilirMi(12) && hamilelikEklenebilirMi(55);
        boolean disariRed = !hamilelikEklenebilirMi(11) && !hamilelikEklenebilirMi(56);
        sonuc(sinirlarKabul && disariRed, "Hamilelik yaş sınırı: 12 ve 55 kabul, 11 ve 56 red",
                "11: " + hamilelikEklenebilirMi(11) + ", 12: " + hamilelikEklenebilirMi(12)
                        + ", 55: " + hamilelikEklenebilirMi(55) + ", 56: " + hamilelikEklenebilirMi(56));

        try {
            new VitalBulgular(50.0, 80, 98, 0);
            sonuc(false, "İmkansız ateş reddedilmeli (50 °C)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "İmkansız ateş reddedilmeli (50 °C)", e.getMessage());
        }

        try {
            new VitalBulgular(36.5, 80, 120, 0);
            sonuc(false, "SpO2 %100'ü aşamaz (120)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "SpO2 %100'ü aşamaz (120)", e.getMessage());
        }

        try {
            new VitalBulgular(36.5, 80, 98, 15);
            sonuc(false, "Ağrı 0-10 dışında olamaz (15)", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Ağrı 0-10 dışında olamaz (15)", e.getMessage());
        }

        boolean yirmiKabul;
        try {
            new VitalBulgular(36.5, 20, 98, 0);
            yirmiKabul = true;
        } catch (IllegalArgumentException e) {
            yirmiKabul = false;
        }
        boolean ondokuzRed;
        try {
            new VitalBulgular(36.5, 19, 98, 0);
            ondokuzRed = false;
        } catch (IllegalArgumentException e) {
            ondokuzRed = true;
        }
        sonuc(yirmiKabul && ondokuzRed, "Nabız sınır değeri: 20 kabul, 19 red", "alt sınır doğru");

        try {
            new YetiskinHasta(1, "Ali", "Abcdefghijabcdefghijabcdefghijk", TC1, 30, Cinsiyet.ERKEK, "Baş ağrısı", normalVital());
            sonuc(false, "31 karakterlik soyad reddedilmeli", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "31 karakterlik soyad reddedilmeli", e.getMessage());
        }

        Hasta gecerli = new YetiskinHasta(1, "Ayşe", "Test", TC1, 30, Cinsiyet.KADIN, "Baş ağrısı", normalVital());
        sonuc(gecerli.getMaskeliTc().equals("155*****416"), "T.C. ekranda gizlenmeli", gecerli.getMaskeliTc());
    }

    // 1b) Hasta türleri

    private static void hastaTuruTestleri() {
        baslik("1b) Hasta türleri: Çocuk / Yetişkin / Yaşlı (kalıtım ve çok biçimlilik)");
        HastaneYoneticisi yonetici = new HastaneYoneticisi();

        Hasta h17 = yonetici.hastaOlustur("Test", "Bir", TC1, 17, Cinsiyet.KADIN, "Test", normalVital());
        Hasta h18 = yonetici.hastaOlustur("Test", "Iki", TC2, 18, Cinsiyet.KADIN, "Test", normalVital());
        Hasta h64 = yonetici.hastaOlustur("Test", "Uc", TC3, 64, Cinsiyet.KADIN, "Test", normalVital());
        Hasta h65 = yonetici.hastaOlustur("Test", "Dort", TC4, 65, Cinsiyet.KADIN, "Test", normalVital());
        sonuc(h17 instanceof CocukHasta && h18 instanceof YetiskinHasta
                        && h64 instanceof YetiskinHasta && h65 instanceof YasliHasta,
                "Yaşa göre doğru hasta türü oluşturulmalı (17 / 18 / 64 / 65)",
                h17.getRolAdi() + ", " + h18.getRolAdi() + ", " + h64.getRolAdi() + ", " + h65.getRolAdi());

        try {
            h17.setYas(18);
            sonuc(false, "Çocuk hastanın yaşı 18 yapılamamalı", "Yaş değiştirildi!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Çocuk hastanın yaşı 18 yapılamamalı", e.getMessage());
        }

        try {
            new YasliHasta(1, "Test", "Hasta", TC5, 50, Cinsiyet.ERKEK, "Test", normalVital());
            sonuc(false, "50 yaşında yaşlı hasta oluşturulamamalı", "Hata oluşmadı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "50 yaşında yaşlı hasta oluşturulamamalı", e.getMessage());
        }

        Hasta bebek = hastaOlustur(1, TC1, 3, normalVital());
        Hasta cocuk = hastaOlustur(2, TC2, 10, normalVital());
        Hasta yetiskin = hastaOlustur(3, TC3, 40, normalVital());
        Hasta yasli = hastaOlustur(4, TC4, 80, normalVital());
        sonuc(bebek.yasRiskPuani() == 1 && cocuk.yasRiskPuani() == 0
                        && yetiskin.yasRiskPuani() == 0 && yasli.yasRiskPuani() == 1,
                "Yaş risk puanı: 3 yaş +1, 10 yaş 0, 40 yaş 0, 80 yaş +1",
                bebek.yasRiskPuani() + ", " + cocuk.yasRiskPuani() + ", " + yetiskin.yasRiskPuani() + ", "
                        + yasli.yasRiskPuani());
    }

    // 2) Akıllı triyaj

    private static void triyajTestleri() {
        baslik("2) Akıllı triyaj (Modül 3)");
        TriyajMotoru motor = new TriyajMotoru();

        TriyajSonucu s = motor.degerlendir(hastaOlustur(1, TC1, 30, new VitalBulgular(36.6, 78, 98, 1)));
        sonuc(s.getSeviye().equals(TriyajSeviyesi.YESIL) && s.getPuan() == 0,
                "Normal vitaller -> Yeşil Alan, puan 0", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(2, TC2, 30, new VitalBulgular(36.6, 78, 89, 0)));
        sonuc(s.getSeviye().equals(TriyajSeviyesi.KIRMIZI) && s.isKritikBulguVar(),
                "SpO2 %89 -> kritik bulgu, Kırmızı Alan", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(3, TC3, 30, new VitalBulgular(36.6, 78, 90, 0)));
        sonuc(!s.isKritikBulguVar() && s.getSeviye().equals(TriyajSeviyesi.YESIL),
                "SpO2 %90 -> kritik değil (sınır değer)", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(4, TC4, 30, new VitalBulgular(37.5, 78, 98, 5)));
        sonuc(s.getPuan() == 3 && s.getSeviye().equals(TriyajSeviyesi.SARI),
                "Puan tam 3 -> Sarı Alan (sınır değer)", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(5, TC5, 30, new VitalBulgular(36.6, 78, 98, 5)));
        sonuc(s.getPuan() == 2 && s.getSeviye().equals(TriyajSeviyesi.YESIL),
                "Puan 2 -> Yeşil Alan", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(6, TC1, 30, new VitalBulgular(40.0, 131, 98, 3)));
        sonuc(s.getPuan() == 7 && !s.isKritikBulguVar() && s.getSeviye().equals(TriyajSeviyesi.KIRMIZI),
                "Puan tam 7 -> Kırmızı Alan (sınır değer)", s.getSeviye() + ", puan " + s.getPuan());

        s = motor.degerlendir(hastaOlustur(7, TC2, 30, new VitalBulgular(36.6, 151, 98, 0)));
        sonuc(s.isKritikBulguVar() && s.getSeviye().equals(TriyajSeviyesi.KIRMIZI),
                "Nabız 151 -> kritik bulgu, Kırmızı Alan", s.getSeviye() + ", puan " + s.getPuan());

        Hasta yasli = hastaOlustur(8, TC3, 70, new VitalBulgular(36.6, 78, 98, 0));
        yasli.kronikDurumEkle(RiskEtiketi.DIYABET);
        yasli.kronikDurumEkle(RiskEtiketi.HIPERTANSIYON);
        s = motor.degerlendir(yasli);
        sonuc(s.getPuan() == 2, "70 yaş + 2 kronik durum -> +2 puan", "puan " + s.getPuan());
    }

    // 3) Dinamik sıra

    private static void siralamaTestleri() {
        baslik("3) Öncelik sıralaması (Comparator)");
        TriyajMotoru motor = new TriyajMotoru();
        HastaOncelikKarsilastirici karsilastirici = new HastaOncelikKarsilastirici();

        Hasta kirmizi = hastaOlustur(10, TC1, 30, new VitalBulgular(36.6, 78, 88, 0));
        Hasta sari = hastaOlustur(11, TC2, 30, new VitalBulgular(38.6, 105, 98, 0));
        Hasta sari2 = hastaOlustur(12, TC3, 30, new VitalBulgular(38.6, 105, 98, 3));
        Hasta sariAyniPuan = hastaOlustur(13, TC4, 30, new VitalBulgular(38.6, 105, 98, 3));
        kirmizi.setTriyajSonucu(motor.degerlendir(kirmizi));
        sari.setTriyajSonucu(motor.degerlendir(sari));
        sari2.setTriyajSonucu(motor.degerlendir(sari2));
        sariAyniPuan.setTriyajSonucu(motor.degerlendir(sariAyniPuan));

        sonuc(karsilastirici.compare(kirmizi, sari) < 0, "Kırmızı Alan, Sarı Alandan önce gelmeli", "compare < 0");
        sonuc(karsilastirici.compare(sari2, sari) < 0, "Aynı alanda puanı yüksek olan önce gelmeli",
                "puan " + sari2.getTriyajPuani() + " > " + sari.getTriyajPuani());
        sonuc(karsilastirici.compare(sari2, sariAyniPuan) < 0, "Puan eşitse önce gelen (no küçük) önce olmalı",
                "no 12 < no 13");

        kirmizi.muayeneyeAl();
        sonuc(karsilastirici.compare(sari, kirmizi) < 0, "Sıradaki hasta, muayenedeki hastadan önce listelenmeli",
                "Sarı (sırada) önce, Kırmızı (muayenede) sonra");
    }

    // 4) Reçete ve ilaç güvenliği

    private static void receteTestleri() {
        baslik("4) Reçete ve ilaç güvenliği (Modül 1)");
        ReceteKontrolServisi servis = new ReceteKontrolServisi();

        Hasta hasta = hastaOlustur(20, TC1, 35, normalVital());
        hasta.alerjiEkle(RiskEtiketi.PENISILIN);
        hasta.kronikDurumEkle(RiskEtiketi.ASTIM);

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Parasetamol"));
            sonuc(false, "Muayenede olmayan hastaya reçete yazılamamalı", "Hata oluşmadı!");
        } catch (IllegalStateException e) {
            sonuc(true, "Muayenede olmayan hastaya reçete yazılamamalı", e.getMessage());
        } catch (IlacEtkilesimException e) {
            sonuc(false, "Muayenede olmayan hastaya reçete yazılamamalı", "Yanlış hata türü: " + e.getMessage());
        }

        hasta.muayeneyeAl();

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Amoksisilin"));
            sonuc(false, "Penisilin alerjisi + Amoksisilin engellenmeli", "İlaç eklendi!");
        } catch (IlacEtkilesimException e) {
            sonuc(true, "Penisilin alerjisi + Amoksisilin engellenmeli", e.getNedenler().get(0));
        }

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Propranolol"));
            sonuc(false, "Astım + Propranolol engellenmeli", "İlaç eklendi!");
        } catch (IlacEtkilesimException e) {
            sonuc(true, "Astım + Propranolol engellenmeli", e.getNedenler().get(0));
        }

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Parasetamol"));
            sonuc(hasta.getRecete().ilacVarMi("Parasetamol"), "Güvenli ilaç (Parasetamol) eklenebilmeli", "eklendi");
        } catch (IlacEtkilesimException e) {
            sonuc(false, "Güvenli ilaç (Parasetamol) eklenebilmeli", e.getMessage());
        }

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Parasetamol"));
            sonuc(false, "Aynı ilaç ikinci kez eklenememeli", "İlaç tekrar eklendi!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Aynı ilaç ikinci kez eklenememeli", e.getMessage());
        } catch (IlacEtkilesimException e) {
            sonuc(false, "Aynı ilaç ikinci kez eklenememeli", "Yanlış hata türü: " + e.getMessage());
        }

        try {
            servis.ilacEkle(hasta, servis.adIleBul("Varfarin"));
            servis.ilacEkle(hasta, servis.adIleBul("İbuprofen"));
            sonuc(false, "Varfarin + İbuprofen etkileşimi engellenmeli", "İlaç eklendi!");
        } catch (IlacEtkilesimException e) {
            sonuc(e.getNedenler().size() == 1 && e.getNedenler().get(0).contains("Varfarin"),
                    "Varfarin + İbuprofen etkileşimi engellenmeli", e.getNedenler().get(0));
        }

        sonuc(hasta.getRecete().ilacSayisi() == 2, "Reçetede sadece güvenli 2 ilaç olmalı",
                hasta.getRecete().ilacSayisi() + " ilaç");
        sonuc(hasta.getRecete().getEngellenenDenemeler().size() == 3, "Engellenen 3 deneme kayda geçmeli",
                hasta.getRecete().getEngellenenDenemeler().size() + " kayıt");
    }

    // 5) Kapasite ve yük dengeleme

    private static void kapasiteTestleri() throws KapasiteAsimiException {
        baslik("5) Kapasite ve yük dengeleme (Modül 2)");

        Doktor kucukDoktor = new Doktor(1, "Dr.", "Test", "Doktor", TC1, "Test", 2);
        kucukDoktor.hastaKabulEt();
        kucukDoktor.hastaKabulEt();
        try {
            kucukDoktor.hastaKabulEt();
            sonuc(false, "Kapasite (2/2) doluyken 3. hasta reddedilmeli", "Hasta kabul edildi!");
        } catch (KapasiteAsimiException e) {
            sonuc(true, "Kapasite (2/2) doluyken 3. hasta reddedilmeli", e.getMessage());
        }

        try {
            kucukDoktor.setMaxKapasite(1);
            sonuc(false, "Kapasite, aktif hasta sayısının altına düşürülememeli", "Kapasite düşürüldü!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Kapasite, aktif hasta sayısının altına düşürülememeli", e.getMessage());
        }

        Doktor yedili = new Doktor(2, "Dr.", "Yedi", "Kapasite", TC2, "Test", 7);
        for (int i = 0; i < 6; i++) {
            yedili.hastaKabulEt();
        }
        sonuc(yedili.yogunMu(), "6/7 doluluk -> %85 uyarı eşiği aşılmalı", "%" + yedili.dolulukYuzdesi());

        Doktor altili = new Doktor(3, "Dr.", "Alti", "Kapasite", TC3, "Test", 6);
        for (int i = 0; i < 5; i++) {
            altili.hastaKabulEt();
        }
        sonuc(!altili.yogunMu(), "5/6 doluluk (%83) -> henüz uyarı verilmemeli", "%" + altili.dolulukYuzdesi());

        Poliklinik poliklinik = new Poliklinik("Test Polikliniği");
        Doktor d1 = new Doktor(4, "Dr.", "Bir", "Doktor", TC4, "Test", 5);
        Doktor d2 = new Doktor(5, "Dr.", "Iki", "Doktor", TC5, "Test", 5);
        poliklinik.doktorEkle(d1);
        poliklinik.doktorEkle(d2);
        d1.hastaKabulEt();
        d1.hastaKabulEt();
        sonuc(poliklinik.enUygunDoktoruBul() == d2, "Yük dengeleme: hasta az dolu doktora gitmeli",
                "seçilen: " + poliklinik.enUygunDoktoruBul().getAdSoyad());

        Poliklinik doluPoliklinik = new Poliklinik("Dolu Poliklinik");
        doluPoliklinik.doktorEkle(kucukDoktor);
        try {
            doluPoliklinik.enUygunDoktoruBul();
            sonuc(false, "Tüm doktorları dolu poliklinik hasta kabul etmemeli", "Doktor bulundu!");
        } catch (KapasiteAsimiException e) {
            sonuc(true, "Tüm doktorları dolu poliklinik hasta kabul etmemeli", e.getMessage());
        }

        Doktor bosDoktor = new Doktor(6, "Dr.", "Bos", "Doktor", TC1, "Test", 3);
        try {
            bosDoktor.hastaTaburcuEt();
            sonuc(false, "Hastası olmayan doktordan taburcu yapılamamalı", "Sayı eksiye düştü!");
        } catch (IllegalStateException e) {
            sonuc(true, "Hastası olmayan doktordan taburcu yapılamamalı", e.getMessage());
        }
    }

    // 6) Hastane yöneticisi

    private static void hastaneYoneticisiTestleri() throws Exception {
        baslik("6) Hastane yöneticisi (modüller birlikte)");
        HastaneYoneticisi yonetici = new HastaneYoneticisi();
        Poliklinik kardiyoloji = yonetici.getPoliklinikler().get(1);

        ArrayList<Hasta> sirali = yonetici.siraliHastalar();
        Hasta ilk = sirali.get(0);
        sonuc(ilk.getTriyajSeviyesi().equals(TriyajSeviyesi.KIRMIZI) && ilk.getDurum().equals(HastaDurumu.SIRADA),
                "Sıranın başında bekleyen Kırmızı Alan hastası olmalı", ilk.getAdSoyad() + " - " + ilk.getTriyajSeviyesi());

        int noOnce = yonetici.siradakiHastaNo();
        int sayiOnce = yonetici.toplamHastaSayisi();
        try {
            Hasta tekrar = yonetici.hastaOlustur("Ahmet", "Yılmaz", "88809320840", 67, Cinsiyet.ERKEK, "Tekrar", normalVital());
            yonetici.hastaKaydet(tekrar, kardiyoloji);
            sonuc(false, "Aynı T.C. ile ikinci aktif kayıt reddedilmeli", "Kayıt yapıldı!");
        } catch (IllegalArgumentException e) {
            sonuc(true, "Aynı T.C. ile ikinci aktif kayıt reddedilmeli", e.getMessage());
        }
        sonuc(yonetici.siradakiHastaNo() == noOnce && yonetici.toplamHastaSayisi() == sayiOnce,
                "Başarısız kayıtta hasta no ve hasta sayısı değişmemeli", "no " + noOnce + ", " + sayiOnce + " hasta");

        // Kardiyoloji 4/7: 2 hasta eklenince yoğun (6/7), 1 hasta daha eklenince dolu (7/7)
        String[] yeniTcler = {TC1, TC2, TC4};
        boolean yogunOldu = false;
        try {
            for (int i = 0; i < yeniTcler.length; i++) {
                Hasta yeni = yonetici.hastaOlustur("Ali", "Veli", yeniTcler[i], 50, Cinsiyet.ERKEK, "Kontrol",
                        normalVital());
                yonetici.hastaKaydet(yeni, kardiyoloji);
                if (i == 1 && kardiyoloji.yogunMu() && !kardiyoloji.doluMu()) {
                    yogunOldu = true;
                }
            }
            sonuc(yogunOldu && kardiyoloji.doluMu(), "Kardiyoloji önce yoğun (6/7), sonra dolu (7/7) olmalı",
                    kardiyoloji.getAktifHastaSayisi() + "/" + kardiyoloji.getMaxKapasite());
        } catch (KapasiteAsimiException e) {
            sonuc(false, "Kardiyoloji önce yoğun (6/7), sonra dolu (7/7) olmalı", e.getMessage());
        }

        try {
            Hasta sekizinci = yonetici.hastaOlustur("Veli", "Ali", TC5, 50, Cinsiyet.ERKEK, "Kontrol", normalVital());
            yonetici.hastaKaydet(sekizinci, kardiyoloji);
            sonuc(false, "Dolu Kardiyolojiye 8. hasta reddedilmeli", "Kayıt yapıldı!");
        } catch (KapasiteAsimiException e) {
            sonuc(true, "Dolu Kardiyolojiye 8. hasta reddedilmeli", e.getMessage());
        }

        Hasta cagrilan = yonetici.siradakiHastayiCagir();
        Doktor doktor = cagrilan.getDoktor();
        int aktifOnce = doktor.getAktifHastaSayisi();
        yonetici.muayeneyiTamamla(cagrilan);
        sonuc(doktor.getAktifHastaSayisi() == aktifOnce - 1, "Muayene tamamlanınca doktorun yeri boşalmalı",
                cagrilan.getAdSoyad() + ": " + aktifOnce + " -> " + doktor.getAktifHastaSayisi());

        try {
            cagrilan.muayeneyeAl();
            sonuc(false, "Muayenesi biten hasta tekrar muayeneye alınamamalı", "Muayeneye alındı!");
        } catch (IllegalStateException e) {
            sonuc(true, "Muayenesi biten hasta tekrar muayeneye alınamamalı", e.getMessage());
        }

        Hasta silinecek = yonetici.siraliHastalar().get(0);
        Doktor silinenDoktoru = silinecek.getDoktor();
        int aktif = silinenDoktoru.getAktifHastaSayisi();
        yonetici.hastaSil(silinecek.getId());
        sonuc(silinenDoktoru.getAktifHastaSayisi() == aktif - 1 && yonetici.noIleBul(silinecek.getId()) == null,
                "Hasta silinince listeden çıkmalı ve doktorun yeri boşalmalı", silinecek.getAdSoyad());

        int bekleyenSayisi = yonetici.durumaGoreSay(HastaDurumu.SIRADA);
        int cagrilanSayisi = 0;
        while (yonetici.siradakiHastayiCagir() != null) {
            cagrilanSayisi++;
        }
        sonuc(cagrilanSayisi == bekleyenSayisi && yonetici.durumaGoreSay(HastaDurumu.SIRADA) == 0,
                "Sırada kimse kalmayınca 'sıradaki hastayı çağır' null dönmeli",
                cagrilanSayisi + " hasta çağrıldı, sırada kalan: " + yonetici.durumaGoreSay(HastaDurumu.SIRADA));
    }

    // 6b) Saatlik ölçüm

    private static void saatlikOlcumTestleri() throws Exception {
        baslik("6b) Saatlik ölçüm (Canlı İzleme)");
        HastaneYoneticisi yonetici = new HastaneYoneticisi();

        // 500 saatlik ölçümden sonra bütün değerler gerçekçi aralıkta olmalı
        for (int i = 0; i < 500; i++) {
            yonetici.saatlikOlcumYap();
        }
        boolean aralikta = true;
        for (Hasta h : yonetici.siraliHastalar()) {
            VitalBulgular v = h.getVitaller();
            if (!Dogrulama.araliktaMi(v.getAtes(), VitalBulgular.IZLEME_ATES_MIN, VitalBulgular.IZLEME_ATES_MAX)) {
                aralikta = false;
            }
            if (!Dogrulama.araliktaMi(v.getNabiz(), VitalBulgular.IZLEME_NABIZ_MIN, VitalBulgular.IZLEME_NABIZ_MAX)) {
                aralikta = false;
            }
            if (!Dogrulama.araliktaMi(v.getOksijenSaturasyonu(), VitalBulgular.IZLEME_SPO2_MIN,
                    VitalBulgular.IZLEME_SPO2_MAX)) {
                aralikta = false;
            }
        }
        sonuc(aralikta, "500 saatlik ölçümde değerler gerçekçi aralıkta kalmalı",
                "ateş 34.5 - 41.5 °C, nabız 40 - 170, SpO2 %82 - 100");

        // Kayıtta aralık dışında girilen değerler ölçümde birden sınıra atlamamalı
        Poliklinik acilDahiliye = yonetici.getPoliklinikler().get(0);
        Hasta kritik = yonetici.hastaOlustur("Kritik", "Hasta", TC1, 40, Cinsiyet.ERKEK, "Bayılma",
                new VitalBulgular(32.0, 30, 65, 0));
        yonetici.hastaKaydet(kritik, acilDahiliye);
        for (int i = 0; i < 50; i++) {
            yonetici.saatlikOlcumYap();
        }
        VitalBulgular v = kritik.getVitaller();
        boolean ayniKaldi = v.getAtes() == 32.0 && v.getNabiz() == 30 && v.getOksijenSaturasyonu() == 65;
        sonuc(ayniKaldi && kritik.getTriyajSeviyesi().equals(TriyajSeviyesi.KIRMIZI),
                "Kritik değerli hasta ölçümle sınıra atlamamalı, Kırmızı Alanda kalmalı",
                "ateş " + v.getAtes() + " °C, nabız " + v.getNabiz() + ", SpO2 %" + v.getOksijenSaturasyonu()
                        + " -> " + kritik.getTriyajSeviyesi());
    }

    // 7) İstatistik hesapları

    private static void istatistikTestleri() {
        baslik("7) İstatistik hesapları (diziler, ortalama, medyan, en büyük / en küçük)");

        int[] ikiSayi = {7, 8};
        double ortalama = IstatistikHesaplayici.ortalama(ikiSayi);
        sonuc(ortalama == 7.5, "int dizinin ortalaması ondalıklı çıkmalı ((double) dönüşümü)",
                "{7, 8} -> " + ortalama);

        double[] atesler = {36.5, 38.5};
        sonuc(IstatistikHesaplayici.ortalama(atesler) == 37.5, "double dizinin ortalaması (aşırı yüklenmiş metot)",
                "{36.5, 38.5} -> " + IstatistikHesaplayici.ortalama(atesler));

        sonuc(IstatistikHesaplayici.ortalama(new int[0]) == 0, "Boş dizide sıfıra bölme hatası olmamalı",
                "boş dizi -> " + IstatistikHesaplayici.ortalama(new int[0]));

        int[] tekSayida = {7, 1, 3};
        sonuc(IstatistikHesaplayici.medyan(tekSayida) == 3, "Tek elemanlı dizide medyan ortadaki sayı olmalı",
                "{7, 1, 3} -> sıralı {1, 3, 7} -> " + IstatistikHesaplayici.medyan(tekSayida));

        int[] ciftSayida = {5, 1, 3, 2};
        double medyan = IstatistikHesaplayici.medyan(ciftSayida);
        sonuc(medyan == 2.5, "Çift elemanlı dizide medyan ortadaki iki sayının ortalaması olmalı",
                "{5, 1, 3, 2} -> sıralı {1, 2, 3, 5} -> " + medyan);
        sonuc(ciftSayida[0] == 5 && ciftSayida[3] == 2, "Medyan hesabı asıl diziyi bozmamalı (kopya sıralanır)",
                "dizinin ilk elemanı hala " + ciftSayida[0]);

        double[] hastaAtesleri = {36.5, 39.2, 38.0};
        sonuc(IstatistikHesaplayici.enBuyugunIndeksi(hastaAtesleri) == 1, "En yüksek ateşin sırası bulunmalı",
                "{36.5, 39.2, 38.0} -> " + IstatistikHesaplayici.enBuyugunIndeksi(hastaAtesleri) + ". sıra");

        int[] nabizlar = {80, 136, 118};
        sonuc(IstatistikHesaplayici.enBuyugunIndeksi(nabizlar) == 1, "En yüksek nabzın sırası bulunmalı (int[] sürümü)",
                "{80, 136, 118} -> " + IstatistikHesaplayici.enBuyugunIndeksi(nabizlar) + ". sıra");

        int[] spo2Degerleri = {98, 89, 95, 89};
        sonuc(IstatistikHesaplayici.enKucugunIndeksi(spo2Degerleri) == 1,
                "En düşük SpO2'nin sırası bulunmalı (eşitlikte ilk bulunan)",
                "{98, 89, 95, 89} -> " + IstatistikHesaplayici.enKucugunIndeksi(spo2Degerleri) + ". sıra");

        sonuc(IstatistikHesaplayici.enBuyugunIndeksi(new int[0]) == -1
                        && IstatistikHesaplayici.enKucugunIndeksi(new int[0]) == -1,
                "Boş dizide en büyük / en küçük aranınca -1 dönmeli", "boş dizi -> -1");

        double yuzde = IstatistikHesaplayici.yuzdeHesapla(1, 3);
        sonuc(IstatistikHesaplayici.yuzdeHesapla(3, 12) == 25.0 && yuzde > 33.3 && yuzde < 33.4
                        && IstatistikHesaplayici.yuzdeHesapla(5, 0) == 0,
                "Yüzde hesabı doğru olmalı, toplam 0 ise hata vermemeli",
                "3/12 -> %25.0,  1/3 -> %" + String.format("%.2f", yuzde) + ",  5/0 -> %0");
    }

    // 8) Giriş ve işlem geçmişi

    private static void girisVeGecmisTestleri() throws Exception {
        baslik("8) Personel girişi, işlem geçmişi ve aşırı yüklenmiş metotlar");

        String rol = KullaniciKontrol.girisYap("admin", "admin123");
        sonuc(KullaniciKontrol.YONETICI.equals(rol), "admin / admin123 -> Yönetici olarak giriş", "rol: " + rol);
        rol = KullaniciKontrol.girisYap("doktor", "doktor123");
        sonuc(KullaniciKontrol.DOKTOR.equals(rol), "doktor / doktor123 -> Doktor olarak giriş", "rol: " + rol);
        rol = KullaniciKontrol.girisYap("hemsire", "hemsire123");
        sonuc(KullaniciKontrol.HEMSIRE.equals(rol), "hemsire / hemsire123 -> Hemşire olarak giriş", "rol: " + rol);
        rol = KullaniciKontrol.girisYap("DOKTOR", "doktor123");
        sonuc(KullaniciKontrol.DOKTOR.equals(rol), "Kullanıcı adında büyük / küçük harf fark etmemeli",
                "DOKTOR / doktor123 -> rol: " + rol);
        sonuc(KullaniciKontrol.girisYap("doktor", "DOKTOR123") == null,
                "Şifrede büyük / küçük harf fark etmeli", "doktor / DOKTOR123 -> reddedildi");
        sonuc(KullaniciKontrol.girisYap("doktor", "admin123") == null,
                "Başka hesabın şifresiyle giriş yapılamamalı", "doktor / admin123 -> reddedildi");
        sonuc(KullaniciKontrol.girisYap("admin", "1234") == null,
                "Yanlış şifre ile giriş yapılamamalı", "admin / 1234 -> reddedildi");
        sonuc(KullaniciKontrol.girisYap("", "admin123") == null && KullaniciKontrol.girisYap(null, null) == null,
                "Boş kullanıcı adı / şifre ile giriş yapılamamalı", "boş -> reddedildi");
        sonuc(KullaniciKontrol.muayeneYetkisiVarMi(KullaniciKontrol.DOKTOR)
                        && !KullaniciKontrol.muayeneYetkisiVarMi(KullaniciKontrol.HEMSIRE),
                "Doktor reçete yazabilmeli, hemşire yazamamalı", "doktor: var, hemşire: yok");
        sonuc(KullaniciKontrol.yoneticiMi(KullaniciKontrol.YONETICI)
                        && !KullaniciKontrol.yoneticiMi(KullaniciKontrol.DOKTOR)
                        && !KullaniciKontrol.yoneticiMi(KullaniciKontrol.HEMSIRE),
                "Hasta silme ve personel listesi sadece yöneticide olmalı", "yönetici: var, diğerleri: yok");

        sonuc(Dogrulama.araliktaMi(250, VitalBulgular.NABIZ_MIN, VitalBulgular.NABIZ_MAX)
                        && !Dogrulama.araliktaMi(251, VitalBulgular.NABIZ_MIN, VitalBulgular.NABIZ_MAX),
                "araliktaMi(int) sınır değerleri: 250 kabul, 251 red", "aşırı yüklenmiş int sürümü");

        HastaneYoneticisi yonetici = new HastaneYoneticisi();
        int siradaToplam = yonetici.durumaGoreSay(HastaDurumu.SIRADA);
        int kirmizi = yonetici.durumaGoreSay(HastaDurumu.SIRADA, TriyajSeviyesi.KIRMIZI);
        int sari = yonetici.durumaGoreSay(HastaDurumu.SIRADA, TriyajSeviyesi.SARI);
        int yesil = yonetici.durumaGoreSay(HastaDurumu.SIRADA, TriyajSeviyesi.YESIL);
        sonuc(kirmizi + sari + yesil == siradaToplam && kirmizi == yonetici.kirmiziAlanBekleyenSayisi(),
                "durumaGoreSay(durum, alan): üç alanın toplamı sıradaki hasta sayısına eşit olmalı",
                kirmizi + " + " + sari + " + " + yesil + " = " + siradaToplam);

        ArrayList<String> ilkGecmis = yonetici.getIslemGecmisi();
        sonuc(ilkGecmis.size() == 1 && ilkGecmis.get(0).contains("Sistem başlatıldı"),
                "Açılışta işlem geçmişinde tek bir başlangıç satırı olmalı", ilkGecmis.get(0));

        Poliklinik ortopedi = yonetici.getPoliklinikler().get(3);
        Hasta yeni = yonetici.hastaOlustur("Deniz", "Acar", TC3, 30, Cinsiyet.KADIN, "Kol ağrısı", normalVital());
        yonetici.hastaKaydet(yeni, ortopedi);
        ArrayList<String> gecmis = yonetici.getIslemGecmisi();
        String sonSatir = gecmis.get(gecmis.size() - 1);
        sonuc(gecmis.size() == 2 && sonSatir.contains("Deniz Acar") && sonSatir.charAt(0) == '['
                        && sonSatir.charAt(9) == ']',
                "Hasta kaydı işlem geçmişine saatiyle yazılmalı", sonSatir);

        try {
            Hasta ayni = yonetici.hastaOlustur("Deniz", "Acar", TC3, 30, Cinsiyet.KADIN, "Tekrar", normalVital());
            yonetici.hastaKaydet(ayni, ortopedi);
        } catch (IllegalArgumentException e) {
            // aynı T.C. ile ikinci kayıt, hata bekleniyor
        }
        sonuc(yonetici.getIslemGecmisi().size() == 2, "Reddedilen kayıt işlem geçmişine yazılmamalı",
                yonetici.getIslemGecmisi().size() + " satır");

        DolulukCubugu cubuk = new DolulukCubugu();
        cubuk.guncelle(150, Tema.KIRMIZI);
        int fazla = cubuk.getValue();
        cubuk.guncelle(-10, Tema.YESIL);
        int eksi = cubuk.getValue();
        sonuc(fazla == 100 && eksi == 0, "Doluluk çubuğu (JProgressBar) 0-100 dışına çıkmamalı",
                "150 -> " + fazla + ",  -10 -> " + eksi);
    }

    // Yardımcı metotlar

    private static VitalBulgular normalVital() {
        return new VitalBulgular(36.6, 78, 98, 1);
    }

    private static Hasta hastaOlustur(int no, String tc, int yas, VitalBulgular vitaller) {
        if (yas < 18) {
            return new CocukHasta(no, "Test", "Hasta", tc, yas, Cinsiyet.ERKEK, "Test şikayeti", vitaller);
        } else if (yas >= 65) {
            return new YasliHasta(no, "Test", "Hasta", tc, yas, Cinsiyet.ERKEK, "Test şikayeti", vitaller);
        }
        return new YetiskinHasta(no, "Test", "Hasta", tc, yas, Cinsiyet.ERKEK, "Test şikayeti", vitaller);
    }

    // Verilen yaştaki kadın hastaya hamilelik eklenebiliyorsa true döner
    private static boolean hamilelikEklenebilirMi(int yas) {
        Hasta hasta;
        if (yas < 18) {
            hasta = new CocukHasta(1, "Ayşe", "Test", TC1, yas, Cinsiyet.KADIN, "Test şikayeti", normalVital());
        } else {
            hasta = new YetiskinHasta(1, "Ayşe", "Test", TC1, yas, Cinsiyet.KADIN, "Test şikayeti", normalVital());
        }
        try {
            hasta.kronikDurumEkle(RiskEtiketi.HAMILELIK);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void beklenmeyenHata(Exception e) {
        basarisiz++;
        System.out.println("  [KALDI] Beklenmeyen hata, grup yarıda kaldı: " + e);
    }

    private static void baslik(String metin) {
        System.out.println();
        System.out.println(metin);
    }

    private static void sonuc(boolean gecti, String testAdi, String aciklama) {
        if (gecti) {
            basarili++;
            System.out.println("  [GEÇTİ] " + testAdi);
        } else {
            basarisiz++;
            System.out.println("  [KALDI] " + testAdi);
        }
        System.out.println("          -> " + aciklama);
    }
}
