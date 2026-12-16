package arayuz;

import model.Doktor;
import model.Hasta;
import model.HastaDurumu;
import model.Kapasiteli;
import model.TriyajSeviyesi;
import model.VitalBulgular;
import servis.HastaneYoneticisi;
import servis.KullaniciKontrol;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.MetinKutusuTasarimi;
import tasarim.TabloTasarimi;
import tasarim.Tema;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

// Ortak Kısım
// Ana pencere: üst menü, hasta tablosu, doktor doluluk paneli ve istatistik kartları
public class AnaPencere extends JFrame {
    private static final int SUTUN_SIRA = 0;
    private static final int SUTUN_NO = 1;
    private static final int SUTUN_HASTA = 2;
    private static final int SUTUN_POLIKLINIK = 3;
    private static final int SUTUN_ATES = 4;
    private static final int SUTUN_NABIZ = 5;
    private static final int SUTUN_SPO2 = 6;
    private static final int SUTUN_AGRI = 7;
    private static final int SUTUN_PUAN = 8;
    private static final int SUTUN_TRIYAJ = 9;
    private static final int SUTUN_DURUM = 10;

    private HastaneYoneticisi yonetici;
    private String kullaniciAdi;
    private String rol;

    private JLabel lblKpiBekleyen, lblKpiKirmizi, lblKpiMuayenede, lblKpiDoluluk;
    private JLabel lblDurumCubugu;
    private JLabel lblKritikUyari;
    private MetinKutusuTasarimi txtArama;
    private JComboBox<String> cmbFiltre;
    private TabloTasarimi tablo;
    private DefaultTableModel tabloModeli;
    private DoktorDolulukPaneli dolulukPaneli;

    private ButonTasarimi btnYeniHasta, btnCagir, btnTamamla, btnRecete, btnDetay, btnVitalIzleme, btnSil;
    private Timer vitalZamanlayici;

    public AnaPencere(HastaneYoneticisi yonetici, String kullaniciAdi, String rol) {
        this.yonetici = yonetici;
        this.kullaniciAdi = kullaniciAdi;
        this.rol = rol;

        setTitle("Akıllı Hastane");
        setSize(1340, 760);
        setMinimumSize(new Dimension(1280, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ArkaPlanTasarimi arkaPlan = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        arkaPlan.setLayout(new BorderLayout());
        setContentPane(arkaPlan);
        add(ustMenuOlustur(), BorderLayout.NORTH);
        add(anaIcerikOlustur(), BorderLayout.CENTER);

        // Canlı izleme açıkken her 3 saniye bir saat sayılır ve ölçümler yenilenir
        vitalZamanlayici = new Timer(3000, e -> vitalIzlemeAdimi());

        yonetici.islemKaydet("Oturum açıldı: " + kullaniciAdi + " (" + rol + ")");
        verileriYenile();
        durumGuncelle("Hoş geldiniz, " + kullaniciAdi + " (" + rol + ").", Tema.METIN_IKINCIL);
    }

    // Üst menü: logo, diğer ekranlar, kullanıcı bilgisi ve hasta işlemleri

    private JPanel ustMenuOlustur() {
        // Yetkisi olmayan butonlar menüye eklenmez
        boolean muayeneYetkisi = KullaniciKontrol.muayeneYetkisiVarMi(rol);
        boolean yoneticiYetkisi = KullaniciKontrol.yoneticiMi(rol);

        // Üst satırın solu: program adı
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        logo.setBorder(new EmptyBorder(4, 0, 0, 0));
        logo.add(ArayuzYardimcisi.etiketOlustur("AKILLI HASTANE", Tema.BASLIK_BUYUK, Tema.TURKUAZ));
        logo.add(ArayuzYardimcisi.etiketOlustur("Triyaj ve Hasta Güvenliği Sistemi", Tema.NORMAL,
                Tema.METIN_IKINCIL));

        // Üst satırın sağı: diğer ekranlar, kullanıcı ve çıkış
        JPanel sagTaraf = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sagTaraf.setOpaque(false);
        ButonTasarimi btnIstatistik = yaziMenuButonu("İstatistikler");
        btnIstatistik.addActionListener(e -> new IstatistikDiyalog(this, yonetici).setVisible(true));
        sagTaraf.add(btnIstatistik);
        if (yoneticiYetkisi) {
            ButonTasarimi btnGecmis = yaziMenuButonu("İşlem Geçmişi");
            btnGecmis.addActionListener(e -> new IslemGecmisiDiyalog(this, yonetici).setVisible(true));
            sagTaraf.add(btnGecmis);
            ButonTasarimi btnPersonel = yaziMenuButonu("Personel Listesi");
            btnPersonel.addActionListener(e -> new PersonelDiyalog(this, yonetici).setVisible(true));
            sagTaraf.add(btnPersonel);
        }
        sagTaraf.add(ayiriciCizgi());

        // Giriş yapan kullanıcının adı ve rolü alt alta yazılır
        JPanel kullanici = new JPanel(new GridLayout(2, 1));
        kullanici.setOpaque(false);
        kullanici.setBorder(new EmptyBorder(0, 6, 0, 6));
        kullanici.add(ArayuzYardimcisi.etiketOlustur(kullaniciAdi, Tema.KALIN, Tema.METIN_ANA));
        kullanici.add(ArayuzYardimcisi.etiketOlustur(rol, Tema.KUCUK, Tema.METIN_IKINCIL));
        sagTaraf.add(kullanici);
        ButonTasarimi btnCikis = ikincilMenuButonu("Çıkış Yap");
        btnCikis.addActionListener(e -> oturumuKapat());
        sagTaraf.add(btnCikis);

        JPanel ustSatir = new JPanel(new BorderLayout());
        ustSatir.setOpaque(false);
        ustSatir.setBorder(new EmptyBorder(10, 12, 10, 14));
        ustSatir.add(logo, BorderLayout.WEST);
        ustSatir.add(sagTaraf, BorderLayout.EAST);

        // Alt satır: hasta işlemleri solda, canlı izleme sağda
        btnYeniHasta = menuButonu("+  Yeni Hasta Kaydı", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnYeniHasta.addActionListener(e -> yeniHastaKaydi());
        btnCagir = menuButonu("Sıradaki Hastayı Çağır", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnCagir.addActionListener(e -> siradakiHastayiCagir());
        btnTamamla = ikincilMenuButonu("Muayeneyi Bitir");
        btnTamamla.addActionListener(e -> muayeneyiTamamla());
        btnRecete = ikincilMenuButonu("Reçete Yaz");
        btnRecete.addActionListener(e -> receteYaz());
        btnDetay = ikincilMenuButonu("Hasta Detayı");
        btnDetay.addActionListener(e -> detayGoster());
        btnSil = menuButonu("Hastayı Sil", Tema.KIRMIZI_ACIK, Tema.KIRMIZI_ACIK_HOVER);
        btnSil.setForeground(Tema.KIRMIZI);
        btnSil.addActionListener(e -> seciliHastayiSil());
        btnVitalIzleme = ikincilMenuButonu("Canlı İzleme: Kapalı");
        btnVitalIzleme.addActionListener(e -> vitalIzlemeAcKapat());

        JPanel islemler = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        islemler.setOpaque(false);
        islemler.add(btnYeniHasta);
        if (muayeneYetkisi) {
            islemler.add(btnCagir);
        }
        islemler.add(ayiriciCizgi());
        if (muayeneYetkisi) {
            islemler.add(btnTamamla);
            islemler.add(btnRecete);
        }
        islemler.add(btnDetay);
        if (yoneticiYetkisi) {
            islemler.add(ayiriciCizgi());
            islemler.add(btnSil);
        }

        JPanel izleme = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        izleme.setOpaque(false);
        izleme.add(btnVitalIzleme);

        JPanel altSatir = new JPanel(new BorderLayout());
        altSatir.setOpaque(false);
        altSatir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.KART_KENARLIK),
                new EmptyBorder(10, 12, 10, 12)));
        altSatir.add(islemler, BorderLayout.WEST);
        altSatir.add(izleme, BorderLayout.EAST);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Tema.MENU_ARKA_PLAN);
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.KART_KENARLIK));
        menu.add(ustSatir, BorderLayout.NORTH);
        menu.add(altSatir, BorderLayout.SOUTH);
        return menu;
    }

    // Butonun genişliği yazısına göre, yüksekliği hepsinde aynı
    private ButonTasarimi menuButonu(String metin, Color normal, Color hover) {
        ButonTasarimi buton = new ButonTasarimi(metin, normal, hover);
        buton.setPreferredSize(new Dimension(buton.getPreferredSize().width + 10, 36));
        return buton;
    }

    // Açık renkli buton, yazısı koyu turkuaz
    private ButonTasarimi ikincilMenuButonu(String metin) {
        ButonTasarimi buton = menuButonu(metin, Tema.TURKUAZ_ACIK, Tema.TURKUAZ_ACIK_HOVER);
        buton.setForeground(Tema.TURKUAZ_KOYU);
        return buton;
    }

    // Zemini menüyle aynı buton, fare üzerine gelince açık renk olur
    private ButonTasarimi yaziMenuButonu(String metin) {
        ButonTasarimi buton = menuButonu(metin, Tema.MENU_ARKA_PLAN, Tema.TURKUAZ_ACIK);
        buton.setForeground(Tema.METIN_ANA);
        return buton;
    }

    // Buton gruplarını ayıran ince dikey çizgi
    private JPanel ayiriciCizgi() {
        JPanel cizgi = new JPanel();
        cizgi.setBackground(Tema.KART_KENARLIK);
        cizgi.setPreferredSize(new Dimension(1, 24));
        return cizgi;
    }

    // Ana içerik

    private JPanel anaIcerikOlustur() {
        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setOpaque(false);
        icerik.setBorder(new EmptyBorder(16, 20, 12, 20));

        // Ortada hasta tablosu, sağında doktor doluluk paneli
        dolulukPaneli = new DoktorDolulukPaneli(yonetici.getDoktorlar());
        JPanel orta = new JPanel(new BorderLayout(14, 0));
        orta.setOpaque(false);
        orta.add(tabloKartiOlustur(), BorderLayout.CENTER);
        orta.add(dolulukPaneli, BorderLayout.EAST);
        icerik.add(orta, BorderLayout.CENTER);

        // Altta istatistik kartları
        lblKpiBekleyen = new JLabel("0");
        lblKpiKirmizi = new JLabel("0");
        lblKpiMuayenede = new JLabel("0");
        lblKpiDoluluk = new JLabel("%0");
        JPanel kpiPaneli = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiPaneli.setOpaque(false);
        kpiPaneli.add(kpiKartiOlustur("Sırada bekleyen hasta", lblKpiBekleyen, Tema.MAVI));
        kpiPaneli.add(kpiKartiOlustur("Kırmızı alanda bekleyen", lblKpiKirmizi, Tema.KIRMIZI));
        kpiPaneli.add(kpiKartiOlustur("Muayenedeki hasta", lblKpiMuayenede, Tema.TURKUAZ));
        kpiPaneli.add(kpiKartiOlustur("Genel doktor doluluğu", lblKpiDoluluk, Tema.YESIL));

        // En altta son işlem yazısı ve kırmızı alan uyarısı
        lblDurumCubugu = ArayuzYardimcisi.etiketOlustur(" ", Tema.NORMAL, Tema.METIN_IKINCIL);
        lblKritikUyari = ArayuzYardimcisi.etiketOlustur("Kırmızı alanda bekleyen hasta var!",
                Tema.KALIN, Tema.KIRMIZI);
        lblKritikUyari.setVisible(false);

        JPanel durumSatiri = new JPanel(new BorderLayout(16, 0));
        durumSatiri.setOpaque(false);
        durumSatiri.add(lblDurumCubugu, BorderLayout.CENTER);
        durumSatiri.add(lblKritikUyari, BorderLayout.EAST);

        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setOpaque(false);
        alt.add(kpiPaneli, BorderLayout.NORTH);
        alt.add(durumSatiri, BorderLayout.SOUTH);
        icerik.add(alt, BorderLayout.SOUTH);
        return icerik;
    }

    // Kartta sayı solda, açıklaması sağında
    private KartPanelTasarimi kpiKartiOlustur(String baslik, JLabel degerEtiketi, Color renk) {
        KartPanelTasarimi kart = new KartPanelTasarimi(14);
        kart.setLayout(new BorderLayout(14, 0));
        kart.setBorder(new EmptyBorder(8, 20, 8, 20));
        degerEtiketi.setFont(Tema.KPI_SAYI);
        degerEtiketi.setForeground(renk);
        kart.add(degerEtiketi, BorderLayout.WEST);
        kart.add(ArayuzYardimcisi.etiketOlustur(baslik, Tema.NORMAL, Tema.METIN_IKINCIL), BorderLayout.CENTER);
        return kart;
    }

    // Tablonun üstündeki başlık, arama kutusu ve filtre
    private JPanel tabloBasligiOlustur() {
        JPanel basliklar = new JPanel(new GridLayout(2, 1, 0, 2));
        basliklar.setOpaque(false);
        basliklar.add(ArayuzYardimcisi.etiketOlustur("Hasta Listesi", Tema.BASLIK_ORTA, Tema.METIN_ANA));
        basliklar.add(ArayuzYardimcisi.etiketOlustur("Hastalar aciliyete göre sıralanır. Detay için satıra çift tıklayın.",
                Tema.KUCUK, Tema.METIN_IKINCIL));

        txtArama = new MetinKutusuTasarimi(14);
        txtArama.setToolTipText("Ad, soyad veya T.C. No");
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                tabloyuDoldur();
            }

            public void removeUpdate(DocumentEvent e) {
                tabloyuDoldur();
            }

            public void changedUpdate(DocumentEvent e) {
                tabloyuDoldur();
            }
        });
        String[] filtreler = {"Tüm Hastalar", "Sırada Bekleyenler", TriyajSeviyesi.KIRMIZI, TriyajSeviyesi.SARI,
                TriyajSeviyesi.YESIL, HastaDurumu.MUAYENEDE, HastaDurumu.TAMAMLANDI};
        cmbFiltre = new JComboBox<>(filtreler);
        ArayuzYardimcisi.comboStiliAyarla(cmbFiltre);
        cmbFiltre.addActionListener(e -> tabloyuDoldur());

        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        filtrePaneli.setOpaque(false);
        filtrePaneli.add(ArayuzYardimcisi.etiketOlustur("Ara:", Tema.KALIN, Tema.METIN_IKINCIL));
        filtrePaneli.add(txtArama);
        filtrePaneli.add(cmbFiltre);

        JPanel baslikSatiri = new JPanel(new BorderLayout());
        baslikSatiri.setOpaque(false);
        baslikSatiri.setBorder(new EmptyBorder(2, 6, 0, 0));
        baslikSatiri.add(basliklar, BorderLayout.WEST);
        baslikSatiri.add(filtrePaneli, BorderLayout.EAST);
        return baslikSatiri;
    }

    private KartPanelTasarimi tabloKartiOlustur() {
        String[] sutunlar = {"Sıra", "No", "Hasta", "Poliklinik", "Ateş", "Nabız", "SpO2", "Ağrı", "Puan", "Triyaj", "Durum"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new TabloTasarimi(tabloModeli) {
            @Override
            public Color hucreRengi(Object deger, int sutun) {
                return hastaHucreRengi(deger, sutun);
            }
        };

        int[] ortaliSutunlar = {SUTUN_SIRA, SUTUN_NO, SUTUN_ATES, SUTUN_NABIZ, SUTUN_SPO2, SUTUN_AGRI, SUTUN_PUAN};
        for (int sutun : ortaliSutunlar) {
            tablo.sutunuOrtala(sutun);
        }
        int[] genislikler = {46, 50, 125, 140, 54, 58, 56, 50, 52, 100, 98};
        for (int i = 0; i < genislikler.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);

            if (i != SUTUN_HASTA && i != SUTUN_POLIKLINIK) {
                tablo.getColumnModel().getColumn(i).setMinWidth(genislikler[i]);
            }
        }

        tablo.getSelectionModel().addListSelectionListener(e -> butonDurumlariniGuncelle());

        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablo.getSelectedRow() != -1) {
                    detayGoster();
                }
            }
        });

        // Kartın üstünde başlık ve arama, altında tablo
        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new BorderLayout(0, 10));
        kart.setBorder(new EmptyBorder(12, 12, 12, 12));
        kart.add(tabloBasligiOlustur(), BorderLayout.NORTH);
        kart.add(tablo.kaydirmaPaneliOlustur(), BorderLayout.CENTER);
        return kart;
    }

    private Color hastaHucreRengi(Object deger, int sutun) {
        String metin = deger.toString();

        if (sutun == SUTUN_TRIYAJ) {
            return ArayuzYardimcisi.triyajRengi(metin);
        }
        if (sutun == SUTUN_DURUM) {
            return ArayuzYardimcisi.durumRengi(metin);
        }
        if (sutun == SUTUN_ATES) {
            double ates = Double.parseDouble(metin);
            if (ates >= 38.5 || ates < 35.0) {
                return Tema.KIRMIZI;
            } else if (ates >= 37.5) {
                return Tema.TURUNCU;
            }
        }
        if (sutun == SUTUN_NABIZ) {
            int nabiz = Integer.parseInt(metin);
            if (nabiz > 110 || nabiz < 50) {
                return Tema.KIRMIZI;
            } else if (nabiz > 100) {
                return Tema.TURUNCU;
            }
        }
        if (sutun == SUTUN_SPO2) {
            int spo2 = Integer.parseInt(metin);
            if (spo2 < 90) {
                return Tema.KIRMIZI;
            } else if (spo2 < 96) {
                return Tema.TURUNCU;
            }
        }
        if (sutun == SUTUN_AGRI) {
            int agri = Integer.parseInt(metin);
            if (agri >= 8) {
                return Tema.KIRMIZI;
            } else if (agri >= 5) {
                return Tema.TURUNCU;
            }
        }
        return null;
    }

    // Verileri ekrana yansıtma

    private void verileriYenile() {
        int kirmiziBekleyen = yonetici.kirmiziAlanBekleyenSayisi();
        lblKpiBekleyen.setText(String.valueOf(yonetici.durumaGoreSay(HastaDurumu.SIRADA)));
        lblKpiKirmizi.setText(String.valueOf(kirmiziBekleyen));
        lblKpiMuayenede.setText(String.valueOf(yonetici.durumaGoreSay(HastaDurumu.MUAYENEDE)));

        if (kirmiziBekleyen > 0) {
            lblKritikUyari.setVisible(true);
        } else {
            lblKritikUyari.setVisible(false);
        }

        int doluluk = yonetici.genelDolulukYuzdesi();
        lblKpiDoluluk.setText("%" + doluluk);
        if (doluluk >= Kapasiteli.UYARI_YUZDESI) {
            lblKpiDoluluk.setForeground(Tema.TURUNCU);
        } else {
            lblKpiDoluluk.setForeground(Tema.YESIL);
        }

        dolulukPaneli.guncelle();
        tabloyuDoldur();
    }

    private void tabloyuDoldur() {
        int seciliNo = seciliHastaNo();
        tabloModeli.setRowCount(0);

        String arama = txtArama.getText().trim().toLowerCase();
        String filtre = cmbFiltre.getSelectedItem().toString();
        int siraNo = 0;

        for (Hasta h : yonetici.siraliHastalar()) {
            String sira = "-";
            if (h.getDurum().equals(HastaDurumu.SIRADA)) {
                siraNo++;
                sira = String.valueOf(siraNo);
            }

            if (!aramayaUygunMu(h, arama) || !filtreyeUygunMu(h, filtre)) {
                continue;
            }

            VitalBulgular v = h.getVitaller();
            Object[] satir = {
                    sira,
                    h.getId(),
                    h.getAdSoyad(),
                    h.getPoliklinik().getAd(),
                    v.getAtes(),
                    v.getNabiz(),
                    v.getOksijenSaturasyonu(),
                    v.getAgriSiddeti(),
                    h.getTriyajPuani(),
                    h.getTriyajSeviyesi(),
                    h.getDurum()
            };
            tabloModeli.addRow(satir);
        }

        for (int i = 0; i < tabloModeli.getRowCount(); i++) {
            if (satirdakiHastaNo(i) == seciliNo) {
                tablo.setRowSelectionInterval(i, i);
                break;
            }
        }
        butonDurumlariniGuncelle();
    }

    private boolean aramayaUygunMu(Hasta h, String arama) {
        if (arama.isEmpty()) {
            return true;
        }
        return h.getAdSoyad().toLowerCase().contains(arama) || h.getTcKimlikNo().contains(arama);
    }

    private boolean filtreyeUygunMu(Hasta h, String filtre) {
        switch (filtre) {
            case "Sırada Bekleyenler":
                return h.getDurum().equals(HastaDurumu.SIRADA);
            case TriyajSeviyesi.KIRMIZI:
            case TriyajSeviyesi.SARI:
            case TriyajSeviyesi.YESIL:
                return h.getTriyajSeviyesi().equals(filtre);
            case HastaDurumu.MUAYENEDE:
            case HastaDurumu.TAMAMLANDI:
                return h.getDurum().equals(filtre);
            default:
                return true;
        }
    }

    private void butonDurumlariniGuncelle() {
        Hasta secili = seciliHasta();
        boolean secimVar = (secili != null);
        boolean muayenede = secimVar && secili.getDurum().equals(HastaDurumu.MUAYENEDE);

        btnCagir.setEnabled(yonetici.durumaGoreSay(HastaDurumu.SIRADA) > 0);
        btnTamamla.setEnabled(muayenede);
        btnRecete.setEnabled(muayenede);
        btnDetay.setEnabled(secimVar);
        btnSil.setEnabled(secimVar);
        btnYeniHasta.setEnabled(yonetici.bosKapasiteVarMi());

        if (muayenede) {
            btnTamamla.setToolTipText(null);
            btnRecete.setToolTipText(null);
        } else {
            btnTamamla.setToolTipText("Önce muayenedeki bir hastayı seçin");
            btnRecete.setToolTipText("Önce muayenedeki bir hastayı seçin");
        }
    }

    private int satirdakiHastaNo(int satir) {
        return Integer.parseInt(tabloModeli.getValueAt(satir, SUTUN_NO).toString());
    }

    private int seciliHastaNo() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            return -1;
        }
        return satirdakiHastaNo(satir);
    }

    private Hasta seciliHasta() {
        int hastaNo = seciliHastaNo();
        if (hastaNo == -1) {
            return null;
        }
        return yonetici.noIleBul(hastaNo);
    }

    private void hastayiSec(int hastaNo) {
        for (int i = 0; i < tabloModeli.getRowCount(); i++) {
            if (satirdakiHastaNo(i) == hastaNo) {
                tablo.setRowSelectionInterval(i, i);
                tablo.scrollRectToVisible(tablo.getCellRect(i, 0, true));
                return;
            }
        }
    }

    // Buton işlemleri

    private void yeniHastaKaydi() {
        HastaKayitDiyalog pencere = new HastaKayitDiyalog(this, yonetici);
        pencere.setVisible(true);

        Hasta hasta = pencere.getKaydedilenHasta();
        if (hasta == null) {
            return;
        }

        txtArama.setText("");
        cmbFiltre.setSelectedIndex(0);
        verileriYenile();
        hastayiSec(hasta.getId());

        Doktor doktor = hasta.getDoktor();
        String mesaj = hasta.getAdSoyad() + " (" + hasta.getRolAdi() + ") kaydedildi.\n\n"
                + "Triyaj: " + hasta.getTriyajSeviyesi() + " (puan " + hasta.getTriyajPuani() + ")\n"
                + "Doktor: " + doktor.getUnvanliAd() + " (" + hasta.getPoliklinik().getAd() + ")";

        if (doktor.doluMu()) {
            mesaj += "\n\nDikkat: doktorun kapasitesi doldu.";
            JOptionPane.showMessageDialog(this, mesaj, "Kayıt Tamamlandı", JOptionPane.WARNING_MESSAGE);
        } else if (doktor.yogunMu()) {
            mesaj += "\n\nDikkat: doktorun doluluğu %" + Kapasiteli.UYARI_YUZDESI + "'i geçti.";
            JOptionPane.showMessageDialog(this, mesaj, "Kayıt Tamamlandı", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, mesaj, "Kayıt Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
        }
        durumGuncelle(hasta.getAdSoyad() + " kaydedildi.", Tema.METIN_IKINCIL);
    }

    private void siradakiHastayiCagir() {
        Hasta hasta = yonetici.siradakiHastayiCagir();
        if (hasta == null) {
            JOptionPane.showMessageDialog(this, "Sırada bekleyen hasta bulunmuyor.");
            return;
        }
        verileriYenile();
        hastayiSec(hasta.getId());
        JOptionPane.showMessageDialog(this,
                hasta.getAdSoyad() + " (" + hasta.getTriyajSeviyesi() + ")\n"
                        + hasta.getDoktor().getUnvanliAd() + " muayene odasına.",
                "Hasta Çağrısı", JOptionPane.INFORMATION_MESSAGE);
        durumGuncelle(hasta.getAdSoyad() + " muayeneye çağrıldı.", Tema.METIN_IKINCIL);
    }

    private void muayeneyiTamamla() {
        Hasta hasta = seciliHasta();
        if (hasta == null) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir hasta seçiniz!");
            return;
        }
        try {
            yonetici.muayeneyiTamamla(hasta);
            verileriYenile();
            durumGuncelle(hasta.getAdSoyad() + " muayenesi bitti.", Tema.METIN_IKINCIL);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İşlem Yapılamadı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void receteYaz() {
        Hasta hasta = seciliHasta();
        if (hasta == null) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir hasta seçiniz!");
            return;
        }
        new ReceteDiyalog(this, hasta, yonetici.getReceteServisi()).setVisible(true);
        yonetici.islemKaydet("Reçete güncellendi: " + hasta.getAdSoyad() + " (" + hasta.getRecete().ilacSayisi()
                + " ilaç, " + hasta.getRecete().getEngellenenDenemeler().size() + " engellenen deneme)");
        verileriYenile();
        durumGuncelle(hasta.getAdSoyad() + " reçetesi kaydedildi.", Tema.METIN_IKINCIL);
    }

    private void detayGoster() {
        Hasta hasta = seciliHasta();
        if (hasta != null) {
            new HastaDetayDiyalog(this, hasta).setVisible(true);
        }
    }

    private void vitalIzlemeAcKapat() {
        if (vitalZamanlayici.isRunning()) {
            vitalZamanlayici.stop();
            btnVitalIzleme.setText("Canlı İzleme: Kapalı");
            btnVitalIzleme.renkGuncelle(Tema.TURKUAZ_ACIK, Tema.TURKUAZ_ACIK_HOVER);
            btnVitalIzleme.setForeground(Tema.TURKUAZ_KOYU);
            yonetici.islemKaydet("Canlı vital izleme durduruldu.");
            durumGuncelle("Canlı izleme kapatıldı.", Tema.METIN_IKINCIL);
        } else {
            vitalZamanlayici.start();
            btnVitalIzleme.setText("Canlı İzleme: Açık");
            btnVitalIzleme.renkGuncelle(Tema.YESIL, Tema.YESIL_HOVER);
            btnVitalIzleme.setForeground(Tema.BEYAZ);
            yonetici.islemKaydet("Canlı vital izleme başlatıldı.");
            durumGuncelle("Canlı izleme açık, her 3 saniyede bir saatlik ölçüm yapılıyor.", Tema.METIN_IKINCIL);
        }
    }

    private void vitalIzlemeAdimi() {
        ArrayList<String> bildirimler;
        try {
            bildirimler = yonetici.saatlikOlcumYap();
        } catch (Exception ex) {
            vitalIzlemeAcKapat();
            JOptionPane.showMessageDialog(this, "Canlı izleme durduruldu: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            verileriYenile();
        }

        if (bildirimler.isEmpty()) {
            durumGuncelle("Saatlik ölçüm yapıldı, triyaj güncellendi.", Tema.METIN_IKINCIL);
            return;
        }

        String mesaj = "Triyaj değişti: ";
        boolean yukselenVar = false;
        for (String bildirim : bildirimler) {
            mesaj += bildirim + "   ";
            if (bildirim.contains("aciliyet arttı")) {
                yukselenVar = true;
            }
        }
        if (yukselenVar) {
            durumGuncelle(mesaj, Tema.KIRMIZI);
        } else {
            durumGuncelle(mesaj, Tema.SARI);
        }
    }

    private void seciliHastayiSil() {
        Hasta hasta = seciliHasta();
        if (hasta == null) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir hasta seçiniz!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this,
                hasta.getAdSoyad() + " silinsin mi?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (onay == JOptionPane.YES_OPTION) {
            yonetici.hastaSil(hasta.getId());
            verileriYenile();
            durumGuncelle(hasta.getAdSoyad() + " silindi.", Tema.METIN_IKINCIL);
        }
    }

    private void oturumuKapat() {
        int onay = JOptionPane.showConfirmDialog(this, "Çıkış yapılsın mı?", "Çıkış",
                JOptionPane.YES_NO_OPTION);
        if (onay != JOptionPane.YES_OPTION) {
            return;
        }
        vitalZamanlayici.stop();
        yonetici.islemKaydet("Oturum kapatıldı: " + kullaniciAdi + " (" + rol + ")");
        dispose();
        new GirisPenceresi(yonetici).setVisible(true);
    }

    private void durumGuncelle(String mesaj, Color renk) {
        lblDurumCubugu.setText("Son işlem: " + mesaj);
        lblDurumCubugu.setForeground(renk);
    }
}
