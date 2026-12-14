package servis;

import istisna.IlacEtkilesimException;
import istisna.KapasiteAsimiException;
import model.Cinsiyet;
import model.CocukHasta;
import model.Doktor;
import model.Hasta;
import model.HastaDurumu;
import model.Hemsire;
import model.Personel;
import model.Poliklinik;
import model.RiskEtiketi;
import model.TriyajSeviyesi;
import model.VitalBulgular;
import model.YasliHasta;
import model.YetiskinHasta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Random;

// Ortak Kısım
// Hasta, doktor ve poliklinik işlemlerinin yönetimi
public class HastaneYoneticisi {
    private ArrayList<Hasta> hastalar = new ArrayList<>();
    private ArrayList<Personel> personeller = new ArrayList<>();
    private ArrayList<Doktor> doktorlar = new ArrayList<>();
    private ArrayList<Poliklinik> poliklinikler = new ArrayList<>();

    private TriyajMotoru triyajMotoru = new TriyajMotoru();
    private ReceteKontrolServisi receteServisi = new ReceteKontrolServisi();
    private Random rastgele = new Random();

    private int hastaNoSayaci = 1001;
    private int personelNoSayaci = 1;

    private ArrayList<String> islemGecmisi = new ArrayList<>();
    private static final int GECMIS_SINIRI = 200;

    public HastaneYoneticisi() {
        ornekVerileriYukle();

        islemGecmisi.clear();
        islemKaydet("Sistem başlatıldı. Örnek veriler yüklendi: " + hastalar.size() + " hasta, "
                + personeller.size() + " personel.");
    }

    // ---------------- Hasta kabul ----------------

    public int siradakiHastaNo() {
        return hastaNoSayaci;
    }

    public Hasta hastaOlustur(String ad, String soyad, String tc, int yas, String cinsiyet, String sikayet,
                              VitalBulgular vitaller) {
        int no = siradakiHastaNo();
        if (yas < 18) {
            return new CocukHasta(no, ad, soyad, tc, yas, cinsiyet, sikayet, vitaller);
        } else if (yas >= 65) {
            return new YasliHasta(no, ad, soyad, tc, yas, cinsiyet, sikayet, vitaller);
        } else {
            return new YetiskinHasta(no, ad, soyad, tc, yas, cinsiyet, sikayet, vitaller);
        }
    }

    public void hastaKaydet(Hasta hasta, Poliklinik poliklinik) throws KapasiteAsimiException {
        if (poliklinik == null) {
            throw new IllegalArgumentException("Lütfen bir poliklinik seçiniz!");
        }
        if (aktifKayitVarMi(hasta.getTcKimlikNo())) {
            throw new IllegalArgumentException("Bu T.C. Kimlik No ile sırada veya muayenede olan bir hasta zaten var!");
        }

        Doktor doktor = poliklinik.enUygunDoktoruBul();
        doktor.hastaKabulEt();
        hasta.doktorAta(poliklinik, doktor);
        hasta.setTriyajSonucu(triyajMotoru.degerlendir(hasta));

        hastalar.add(hasta);
        hastaNoSayaci++;
        islemKaydet("Hasta kaydedildi: " + hasta.getAdSoyad() + " (" + hasta.getRolAdi() + ") -> "
                + hasta.getTriyajSeviyesi() + ", " + doktor.getUnvanliAd());
    }

    private boolean aktifKayitVarMi(String tcKimlikNo) {
        boolean bulundu = false;
        for (Hasta h : hastalar) {
            if (h.getTcKimlikNo().equals(tcKimlikNo) && !h.getDurum().equals(HastaDurumu.TAMAMLANDI)) {
                bulundu = true;
                break;
            }
        }
        return bulundu;
    }

    // ---------------- Muayene işlemleri ----------------

    public Hasta siradakiHastayiCagir() {
        ArrayList<Hasta> sira = siraliHastalar();
        int i = 0;

        while (i < sira.size() && !sira.get(i).getDurum().equals(HastaDurumu.SIRADA)) {
            i++;
        }

        if (i == sira.size()) {
            return null;
        }
        Hasta siradaki = sira.get(i);
        siradaki.muayeneyeAl();
        islemKaydet("Muayeneye çağrıldı: " + siradaki.getAdSoyad() + " (" + siradaki.getTriyajSeviyesi() + ")");
        return siradaki;
    }

    public void muayeneyiTamamla(Hasta hasta) {
        hasta.muayeneyiTamamla();
        hasta.getDoktor().hastaTaburcuEt();
        islemKaydet("Muayene tamamlandı: " + hasta.getAdSoyad() + " (" + hasta.getRecete().ilacSayisi()
                + " ilaç reçete edildi)");
    }

    public boolean hastaSil(int hastaNo) {
        Hasta hasta = noIleBul(hastaNo);
        if (hasta == null) {
            return false;
        }
        if (!hasta.getDurum().equals(HastaDurumu.TAMAMLANDI)) {
            hasta.getDoktor().hastaTaburcuEt();
        }
        hastalar.remove(hasta);
        islemKaydet("Kayıt silindi: " + hasta.getAdSoyad() + " (No " + hasta.getId() + ")");
        return true;
    }

    // ---------------- Saatlik vital ölçümü ----------------

    // Timer her çalıştığında 1 saat geçmiş sayılır, sıradaki hastaların değerleri biraz değişir
    public ArrayList<String> saatlikOlcumYap() {
        ArrayList<String> bildirimler = new ArrayList<>();

        for (Hasta h : hastalar) {
            if (!h.getDurum().equals(HastaDurumu.SIRADA)) {
                continue;
            }
            VitalBulgular eski = h.getVitaller();

            double yeniAtes = eski.getAtes() + (rastgele.nextInt(5) - 2) / 10.0;
            int yeniNabiz = eski.getNabiz() + rastgele.nextInt(11) - 5;
            int yeniSpo2 = eski.getOksijenSaturasyonu() + rastgele.nextInt(3) - 1;

            // Değerler gerçekçi sınırların dışına çıkmasın
            if (yeniAtes < 34.5) {
                yeniAtes = 34.5;
            }
            if (yeniAtes > 41.5) {
                yeniAtes = 41.5;
            }
            if (yeniNabiz < 40) {
                yeniNabiz = 40;
            }
            if (yeniNabiz > 170) {
                yeniNabiz = 170;
            }
            if (yeniSpo2 < 82) {
                yeniSpo2 = 82;
            }
            if (yeniSpo2 > 100) {
                yeniSpo2 = 100;
            }

            h.setVitaller(new VitalBulgular(yeniAtes, yeniNabiz, yeniSpo2, eski.getAgriSiddeti()));

            String eskiSeviye = h.getTriyajSeviyesi();
            h.setTriyajSonucu(triyajMotoru.degerlendir(h));
            String yeniSeviye = h.getTriyajSeviyesi();

            if (!eskiSeviye.equals(yeniSeviye)) {
                String bildirim;
                if (TriyajSeviyesi.oncelik(yeniSeviye) < TriyajSeviyesi.oncelik(eskiSeviye)) {
                    bildirim = h.getAdSoyad() + ": " + eskiSeviye + " -> " + yeniSeviye + " (aciliyet arttı)";
                } else {
                    bildirim = h.getAdSoyad() + ": " + eskiSeviye + " -> " + yeniSeviye + " (aciliyet azaldı)";
                }
                bildirimler.add(bildirim);
                islemKaydet("Triyaj değişti (saatlik ölçüm): " + bildirim);
            }
        }
        return bildirimler;
    }

    // ---------------- Sorgular ----------------

    public Hasta noIleBul(int hastaNo) {
        for (Hasta h : hastalar) {
            if (h.getId() == hastaNo) {
                return h;
            }
        }
        return null;
    }

    public ArrayList<Hasta> siraliHastalar() {
        ArrayList<Hasta> kopya = new ArrayList<>(hastalar);
        Collections.sort(kopya, new HastaOncelikKarsilastirici());
        return kopya;
    }

    public ArrayList<Personel> getPersoneller() {
        return new ArrayList<>(personeller);
    }

    public ArrayList<Doktor> getDoktorlar() {
        return new ArrayList<>(doktorlar);
    }

    public ArrayList<Poliklinik> getPoliklinikler() {
        return new ArrayList<>(poliklinikler);
    }

    public ReceteKontrolServisi getReceteServisi() {
        return receteServisi;
    }

    public int toplamHastaSayisi() {
        return hastalar.size();
    }

    public int durumaGoreSay(String durum) {
        int sayac = 0;
        for (Hasta h : hastalar) {
            if (h.getDurum().equals(durum)) {
                sayac++;
            }
        }
        return sayac;
    }

    public int durumaGoreSay(String durum, String triyajSeviyesi) {
        int sayac = 0;
        for (Hasta h : hastalar) {
            if (h.getDurum().equals(durum) && h.getTriyajSeviyesi().equals(triyajSeviyesi)) {
                sayac++;
            }
        }
        return sayac;
    }

    public int kirmiziAlanBekleyenSayisi() {
        return durumaGoreSay(HastaDurumu.SIRADA, TriyajSeviyesi.KIRMIZI);
    }

    // Genel doluluk: bütün doktorlardaki hasta sayısı / toplam kapasite
    public int genelDolulukYuzdesi() {
        int toplamHasta = 0;
        int toplamKapasite = 0;
        for (Doktor d : doktorlar) {
            toplamHasta += d.getAktifHastaSayisi();
            toplamKapasite += d.getMaxKapasite();
        }
        if (toplamKapasite == 0) {
            return 0;
        }
        return (int) Math.round(toplamHasta * 100.0 / toplamKapasite);
    }

    public boolean bosKapasiteVarMi() {
        for (Poliklinik p : poliklinikler) {
            if (!p.doluMu()) {
                return true;
            }
        }
        return false;
    }

    // ---------------- İşlem geçmişi ----------------

    public void islemKaydet(String islem) {
        String saat = new SimpleDateFormat("HH:mm:ss").format(new Date());
        islemGecmisi.add("[" + saat + "]  " + islem);

        if (islemGecmisi.size() > GECMIS_SINIRI) {
            islemGecmisi.remove(0);
        }
    }

    public ArrayList<String> getIslemGecmisi() {
        return new ArrayList<>(islemGecmisi);
    }

    // ---------------- Örnek veriler ----------------

    private void ornekVerileriYukle() {
        // Poliklinikler
        Poliklinik acilDahiliye = new Poliklinik("Acil Dahiliye");
        Poliklinik kardiyoloji = new Poliklinik("Kardiyoloji");
        Poliklinik gogus = new Poliklinik("Göğüs Hastalıkları");
        Poliklinik ortopedi = new Poliklinik("Ortopedi");
        poliklinikler.add(acilDahiliye);
        poliklinikler.add(kardiyoloji);
        poliklinikler.add(gogus);
        poliklinikler.add(ortopedi);

        // Doktorlar
        doktorEkle(acilDahiliye, new Doktor(personelNoSayaci++, "Uzm. Dr.", "Elif", "Aydın", "25881399814", "Acil Dahiliye", 7));
        doktorEkle(acilDahiliye, new Doktor(personelNoSayaci++, "Dr.", "Murat", "Kaya", "79879730998", "Acil Dahiliye", 7));
        doktorEkle(kardiyoloji, new Doktor(personelNoSayaci++, "Doç. Dr.", "Selin", "Arslan", "21417075344", "Kardiyoloji", 7));
        doktorEkle(gogus, new Doktor(personelNoSayaci++, "Uzm. Dr.", "Kerem", "Öztürk", "74556815180", "Göğüs Hastalıkları", 7));
        doktorEkle(ortopedi, new Doktor(personelNoSayaci++, "Op. Dr.", "Burak", "Demir", "98447294052", "Ortopedi", 7));

        // Hemşireler
        personeller.add(new Hemsire(personelNoSayaci++, "Zehra", "Çelik", "65761698750", "Triyaj", "Gündüz"));
        personeller.add(new Hemsire(personelNoSayaci++, "Emre", "Yıldız", "26897684628", "Acil Gözlem", "Gece"));

        // Hastalar
        String[] yok = {};
        try {
            Hasta gizem = ornekHastaEkle("Gizem", "Ekinci", "72836016104", 30, Cinsiyet.KADIN, "Diz ağrısı",
                    36.6, 80, 99, 4, yok, yok, ortopedi);
            ornekHastaEkle("Emre", "Aksoy", "89819331956", 41, Cinsiyet.ERKEK, "Tansiyon yüksekliği",
                    36.7, 88, 98, 2, yok, new String[]{RiskEtiketi.HIPERTANSIYON}, kardiyoloji);
            Hasta ahmet = ornekHastaEkle("Ahmet", "Yılmaz", "88809320840", 67, Cinsiyet.ERKEK, "Göğüs ağrısı",
                    37.2, 118, 93, 8, yok, new String[]{RiskEtiketi.HIPERTANSIYON, RiskEtiketi.DIYABET}, kardiyoloji);
            ornekHastaEkle("Mustafa", "Polat", "76344002994", 58, Cinsiyet.ERKEK, "Öksürük ve ateş",
                    38.7, 102, 93, 3, new String[]{RiskEtiketi.SULFONAMID}, yok, gogus);
            Hasta ayse = ornekHastaEkle("Ayşe", "Tekin", "29672731760", 34, Cinsiyet.KADIN, "Nefes darlığı",
                    37.8, 104, 89, 4, new String[]{RiskEtiketi.PENISILIN}, new String[]{RiskEtiketi.ASTIM}, gogus);
            ornekHastaEkle("Mehmet", "Kara", "88753477874", 45, Cinsiyet.ERKEK, "Yüksek ateş ve halsizlik",
                    39.0, 104, 96, 4, yok, yok, acilDahiliye);
            ornekHastaEkle("Fatma", "Güneş", "61362701028", 55, Cinsiyet.KADIN, "Göğüste baskı hissi",
                    36.9, 96, 95, 5, yok, new String[]{RiskEtiketi.DIYABET}, kardiyoloji);
            ornekHastaEkle("Can", "Arslan", "51622948614", 22, Cinsiyet.ERKEK, "Bilek burkulması",
                    36.5, 84, 99, 6, yok, yok, ortopedi);
            ornekHastaEkle("Hasan", "Uçar", "88486488734", 72, Cinsiyet.ERKEK, "Çarpıntı",
                    36.8, 136, 95, 3, yok, new String[]{RiskEtiketi.BOBREK, RiskEtiketi.HIPERTANSIYON}, kardiyoloji);
            ornekHastaEkle("Zeynep", "Şahin", "86804571762", 28, Cinsiyet.KADIN, "Karın ağrısı",
                    37.6, 98, 98, 7, yok, new String[]{RiskEtiketi.HAMILELIK}, acilDahiliye);
            ornekHastaEkle("Elif", "Koç", "18452059958", 63, Cinsiyet.KADIN, "Baş dönmesi",
                    36.6, 48, 97, 2, yok, yok, acilDahiliye);
            ornekHastaEkle("Derya", "Kurt", "94726714730", 47, Cinsiyet.KADIN, "Şiddetli baş ağrısı",
                    37.0, 92, 98, 9, new String[]{RiskEtiketi.NSAII}, yok, acilDahiliye);
            ornekHastaEkle("Kemal", "Şimşek", "82837929884", 69, Cinsiyet.ERKEK, "Bel ağrısı",
                    36.9, 90, 96, 2, yok, new String[]{RiskEtiketi.BOBREK, RiskEtiketi.HIPERTANSIYON}, ortopedi);

            gizem.muayeneyeAl();
            receteServisi.ilacEkle(gizem, receteServisi.adIleBul("Parasetamol"));
            muayeneyiTamamla(gizem);

            ahmet.muayeneyeAl();
            receteServisi.ilacEkle(ahmet, receteServisi.adIleBul("Varfarin"));
            ayse.muayeneyeAl();
            receteServisi.ilacEkle(ayse, receteServisi.adIleBul("Salbutamol"));

        } catch (KapasiteAsimiException e) {
            System.out.println("Örnek veri hatası: " + e.getMessage());
        } catch (IlacEtkilesimException e) {
            System.out.println("Örnek veri hatası: " + e.getMessage());
        }
    }

    private void doktorEkle(Poliklinik poliklinik, Doktor doktor) {
        poliklinik.doktorEkle(doktor);
        doktorlar.add(doktor);
        personeller.add(doktor);
    }

    private Hasta ornekHastaEkle(String ad, String soyad, String tc, int yas, String cinsiyet, String sikayet,
                                 double ates, int nabiz, int spo2, int agri,
                                 String[] alerjiler, String[] kronikDurumlar, Poliklinik poliklinik)
            throws KapasiteAsimiException {
        VitalBulgular vitaller = new VitalBulgular(ates, nabiz, spo2, agri);
        Hasta hasta = hastaOlustur(ad, soyad, tc, yas, cinsiyet, sikayet, vitaller);
        for (String alerji : alerjiler) {
            hasta.alerjiEkle(alerji);
        }
        for (String kronik : kronikDurumlar) {
            hasta.kronikDurumEkle(kronik);
        }
        hastaKaydet(hasta, poliklinik);
        return hasta;
    }
}
