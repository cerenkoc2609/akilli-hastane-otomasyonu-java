package model;

import yardimci.Dogrulama;

import java.util.ArrayList;

// Ortak Kısım
// Çocuk, yetişkin ve yaşlı hastaların ortak üst sınıfı
public abstract class Hasta extends Kisi {
    // Kabul edilen yaş aralığı
    public static final int YAS_MIN = 0;
    public static final int YAS_MAX = 120;

    // Hamileliğin eklenebileceği yaş aralığı
    public static final int HAMILELIK_YAS_MIN = 12;
    public static final int HAMILELIK_YAS_MAX = 55;

    private int yas;
    private String cinsiyet;
    private String sikayet;
    private VitalBulgular vitaller;
    private ArrayList<String> alerjiler = new ArrayList<>();
    private ArrayList<String> kronikDurumlar = new ArrayList<>();
    private Recete recete = new Recete();

    private String durum = HastaDurumu.SIRADA;
    private TriyajSonucu triyajSonucu;
    private Poliklinik poliklinik;
    private Doktor doktor;

    protected Hasta(int id, String ad, String soyad, String tcKimlikNo, int yas, String cinsiyet,
                    String sikayet, VitalBulgular vitaller) {
        super(id, ad, soyad, tcKimlikNo);
        setYas(yas);
        setCinsiyet(cinsiyet);
        setSikayet(sikayet);
        setVitaller(vitaller);
    }

    public abstract int yasRiskPuani();

    @Override
    public String ozetBilgi() {
        return yas + " yaş, " + cinsiyet + " - " + sikayet;
    }

    // Durum değişiklikleri

    public void muayeneyeAl() {
        if (!durum.equals(HastaDurumu.SIRADA)) {
            throw new IllegalStateException("Sadece sırada bekleyen hasta muayeneye alınabilir! (Şu anki durum: " + durum + ")");
        }
        durum = HastaDurumu.MUAYENEDE;
    }

    public void muayeneyiTamamla() {
        if (!durum.equals(HastaDurumu.MUAYENEDE)) {
            throw new IllegalStateException("Sadece muayenedeki hastanın muayenesi tamamlanabilir! (Şu anki durum: " + durum + ")");
        }
        durum = HastaDurumu.TAMAMLANDI;
    }

    public void doktorAta(Poliklinik poliklinik, Doktor doktor) {
        this.poliklinik = poliklinik;
        this.doktor = doktor;
    }

    // Alerji ve kronik durumlar

    public void alerjiEkle(String alerji) {
        if (!alerjiler.contains(alerji)) {
            alerjiler.add(alerji);
        }
    }

    public void kronikDurumEkle(String kronikDurum) {
        // Hamilelik sadece 12 ile 55 yaş arasındaki kadın hastalara eklenebilir
        if (kronikDurum.equals(RiskEtiketi.HAMILELIK)) {
            if (cinsiyet.equals(Cinsiyet.ERKEK)) {
                throw new IllegalArgumentException("Erkek hastaya hamilelik eklenemez!");
            }
            if (!Dogrulama.araliktaMi(yas, HAMILELIK_YAS_MIN, HAMILELIK_YAS_MAX)) {
                throw new IllegalArgumentException("Hamilelik sadece " + HAMILELIK_YAS_MIN + " ile " + HAMILELIK_YAS_MAX
                        + " yaş arasındaki hastalara eklenebilir!");
            }
        }
        if (!kronikDurumlar.contains(kronikDurum)) {
            kronikDurumlar.add(kronikDurum);
        }
    }

    public boolean alerjisiVarMi(String alerji) {
        return alerjiler.contains(alerji);
    }

    public boolean kronikDurumuVarMi(String kronikDurum) {
        return kronikDurumlar.contains(kronikDurum);
    }

    public int kronikDurumSayisi() {
        return kronikDurumlar.size();
    }

    public String alerjiMetni() {
        return listeyiYaziyaCevir(alerjiler);
    }

    public String kronikDurumMetni() {
        return listeyiYaziyaCevir(kronikDurumlar);
    }

    private String listeyiYaziyaCevir(ArrayList<String> liste) {
        if (liste.isEmpty()) {
            return "Yok";
        }
        String sonuc = "";
        for (int i = 0; i < liste.size(); i++) {
            sonuc += liste.get(i);
            if (i < liste.size() - 1) {
                sonuc += ", ";
            }
        }
        return sonuc;
    }

    // Getter - setter

    public int getYas() {
        return yas;
    }

    public void setYas(int yas) {
        if (!Dogrulama.araliktaMi(yas, YAS_MIN, YAS_MAX)) {
            throw new IllegalArgumentException("Yaş " + YAS_MIN + " ile " + YAS_MAX + " arasında olmalıdır!");
        }
        this.yas = yas;
    }

    public String getCinsiyet() {
        return cinsiyet;
    }

    public void setCinsiyet(String cinsiyet) {
        if (!Cinsiyet.gecerliMi(cinsiyet)) {
            throw new IllegalArgumentException("Cinsiyet Kadın veya Erkek olmalıdır!");
        }
        this.cinsiyet = cinsiyet;
    }

    public String getSikayet() {
        return sikayet;
    }

    public void setSikayet(String sikayet) {
        if (Dogrulama.bosMu(sikayet)) {
            throw new IllegalArgumentException("Şikayet boş bırakılamaz!");
        }
        if (sikayet.trim().length() > 60) {
            throw new IllegalArgumentException("Şikayet en fazla 60 karakter olabilir!");
        }
        this.sikayet = sikayet.trim();
    }

    public VitalBulgular getVitaller() {
        return vitaller;
    }

    public void setVitaller(VitalBulgular vitaller) {
        if (vitaller == null) {
            throw new IllegalArgumentException("Vital bulgular boş olamaz!");
        }
        this.vitaller = vitaller;
    }

    public TriyajSonucu getTriyajSonucu() {
        return triyajSonucu;
    }

    public void setTriyajSonucu(TriyajSonucu triyajSonucu) {
        this.triyajSonucu = triyajSonucu;
    }

    public String getTriyajSeviyesi() {
        if (triyajSonucu == null) {
            return "-";
        }
        return triyajSonucu.getSeviye();
    }

    public int getTriyajPuani() {
        if (triyajSonucu == null) {
            return 0;
        }
        return triyajSonucu.getPuan();
    }

    public String getDurum() {
        return durum;
    }

    public Recete getRecete() {
        return recete;
    }

    public Poliklinik getPoliklinik() {
        return poliklinik;
    }

    public Doktor getDoktor() {
        return doktor;
    }
}
