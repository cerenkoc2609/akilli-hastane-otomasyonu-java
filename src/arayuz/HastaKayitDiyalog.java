package arayuz;

import istisna.KapasiteAsimiException;
import model.Cinsiyet;
import model.Doktor;
import model.Hasta;
import model.Poliklinik;
import model.RiskEtiketi;
import model.VitalBulgular;
import servis.HastaneYoneticisi;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.MetinKutusuTasarimi;
import tasarim.Tema;
import yardimci.Dogrulama;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

// Ortak Kısım
// Yeni hasta kayıt penceresi ve hatalı veri kontrolleri
public class HastaKayitDiyalog extends JDialog {
    private HastaneYoneticisi yonetici;
    private ArrayList<Poliklinik> poliklinikler;
    private Hasta kaydedilenHasta = null;

    private MetinKutusuTasarimi txtAd, txtSoyad, txtTc, txtYas, txtSikayet;
    private MetinKutusuTasarimi txtAtes, txtNabiz, txtSpo2;
    private JRadioButton rbKadin, rbErkek;
    private ButtonGroup cinsiyetGrubu;
    private JSlider sldAgri;
    private JLabel lblAgriDegeri;
    private JComboBox<String> cmbPoliklinik;
    private JLabel lblKapasiteBilgisi;
    private JCheckBox[] alerjiKutulari;
    private JCheckBox[] kronikKutulari;
    private ButonTasarimi btnKaydet;

    public HastaKayitDiyalog(JFrame anaPencere, HastaneYoneticisi yonetici) {
        super(anaPencere, "Yeni Hasta Kaydı", true);
        this.yonetici = yonetici;
        this.poliklinikler = yonetici.getPoliklinikler();

        setSize(920, 600);
        setResizable(false);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 14));
        icerik.setBorder(new EmptyBorder(18, 18, 16, 18));
        setContentPane(icerik);

        JPanel baslik = new JPanel(new GridLayout(2, 1));
        baslik.setOpaque(false);
        baslik.add(ArayuzYardimcisi.etiketOlustur("Yeni Hasta Kaydı", Tema.BASLIK_ORTA, Tema.TURKUAZ_KOYU));
        baslik.add(ArayuzYardimcisi.etiketOlustur(
                "Triyaj puanı ve doktor, kayıttan sonra otomatik belirlenir.",
                Tema.KUCUK, Tema.METIN_IKINCIL));
        icerik.add(baslik, BorderLayout.NORTH);

        JPanel kartlar = new JPanel(new GridLayout(1, 2, 14, 0));
        kartlar.setOpaque(false);
        kartlar.add(kimlikKartiOlustur());
        kartlar.add(vitalKartiOlustur());
        icerik.add(kartlar, BorderLayout.CENTER);

        ButonTasarimi btnTemizle = new ButonTasarimi("Temizle", Tema.TURKUAZ_ACIK, Tema.TURKUAZ_ACIK_HOVER);
        btnTemizle.setForeground(Tema.TURKUAZ_KOYU);
        btnTemizle.setPreferredSize(new Dimension(110, 38));
        btnTemizle.addActionListener(e -> formuTemizle());
        JPanel solButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        solButonlar.setOpaque(false);
        solButonlar.add(btnTemizle);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        butonlar.setOpaque(false);
        ButonTasarimi btnIptal = new ButonTasarimi("İptal", Tema.TURKUAZ_ACIK, Tema.TURKUAZ_ACIK_HOVER);
        btnIptal.setForeground(Tema.TURKUAZ_KOYU);
        btnIptal.setPreferredSize(new Dimension(110, 38));
        btnIptal.addActionListener(e -> dispose());
        btnKaydet = new ButonTasarimi("Kaydet", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnKaydet.setPreferredSize(new Dimension(130, 38));
        btnKaydet.addActionListener(e -> kaydet());
        butonlar.add(btnIptal);
        butonlar.add(btnKaydet);

        JPanel altSatir = new JPanel(new BorderLayout());
        altSatir.setOpaque(false);
        altSatir.add(solButonlar, BorderLayout.WEST);
        altSatir.add(butonlar, BorderLayout.EAST);
        icerik.add(altSatir, BorderLayout.SOUTH);

        ilkUygunPoliklinigiSec();
        poliklinikDegisti();
    }

    // Form kartları

    private KartPanelTasarimi kimlikKartiOlustur() {
        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(14, 18, 14, 18));

        txtAd = new MetinKutusuTasarimi(14);
        txtSoyad = new MetinKutusuTasarimi(14);
        txtTc = new MetinKutusuTasarimi(14);
        txtYas = new MetinKutusuTasarimi(14);
        txtSikayet = new MetinKutusuTasarimi(14);

        // Yazarken karakter ve uzunluk sınırı
        klavyeKuraliEkle(txtAd, "HARF", 30);
        klavyeKuraliEkle(txtSoyad, "HARF", 30);
        klavyeKuraliEkle(txtTc, "RAKAM", 11);
        klavyeKuraliEkle(txtYas, "RAKAM", 3);
        klavyeKuraliEkle(txtSikayet, "SERBEST", 60);

        rbKadin = radyoButonOlustur(Cinsiyet.KADIN);
        rbErkek = radyoButonOlustur(Cinsiyet.ERKEK);
        cinsiyetGrubu = new ButtonGroup();
        cinsiyetGrubu.add(rbKadin);
        cinsiyetGrubu.add(rbErkek);
        JPanel cinsiyetPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cinsiyetPaneli.setOpaque(false);
        cinsiyetPaneli.add(rbKadin);
        cinsiyetPaneli.add(rbErkek);

        cmbPoliklinik = new JComboBox<>();
        for (Poliklinik p : poliklinikler) {
            cmbPoliklinik.addItem(p.getAd() + " (" + ornekSikayetler(p.getAd()) + ")");
        }
        ArayuzYardimcisi.comboStiliAyarla(cmbPoliklinik);
        cmbPoliklinik.addActionListener(e -> poliklinikDegisti());

        lblKapasiteBilgisi = ArayuzYardimcisi.etiketOlustur(" ", Tema.KUCUK, Tema.METIN_IKINCIL);

        int satir = 0;
        bolumBasligiEkle(kart, satir++, "HASTA BİLGİLERİ");
        satirEkle(kart, satir++, "Ad:", txtAd);
        satirEkle(kart, satir++, "Soyad:", txtSoyad);
        satirEkle(kart, satir++, "T.C. Kimlik No:", txtTc);
        satirEkle(kart, satir++, "Yaş:", txtYas);
        satirEkle(kart, satir++, "Cinsiyet:", cinsiyetPaneli);
        satirEkle(kart, satir++, "Şikayet:", txtSikayet);
        satirEkle(kart, satir++, "Poliklinik:", cmbPoliklinik);
        tamGenislikEkle(kart, satir++, lblKapasiteBilgisi);
        bosluguDoldur(kart, satir);
        return kart;
    }

    private KartPanelTasarimi vitalKartiOlustur() {
        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(14, 18, 14, 18));

        txtAtes = new MetinKutusuTasarimi("36.6", 6);
        txtNabiz = new MetinKutusuTasarimi("80", 6);
        txtSpo2 = new MetinKutusuTasarimi("98", 6);

        klavyeKuraliEkle(txtAtes, "ONDALIK", 4);
        klavyeKuraliEkle(txtNabiz, "RAKAM", 3);
        klavyeKuraliEkle(txtSpo2, "RAKAM", 3);

        sldAgri = new JSlider(VitalBulgular.AGRI_MIN, VitalBulgular.AGRI_MAX, 0);
        sldAgri.setMajorTickSpacing(1);
        sldAgri.setPaintTicks(true);
        sldAgri.setPaintLabels(true);
        sldAgri.setSnapToTicks(true);
        sldAgri.setOpaque(false);
        sldAgri.setFont(Tema.KUCUK);
        sldAgri.setForeground(Tema.METIN_IKINCIL);
        sldAgri.addChangeListener(e -> agriEtiketiniGuncelle());
        lblAgriDegeri = ArayuzYardimcisi.etiketOlustur(" ", Tema.KALIN, Tema.YESIL);
        agriEtiketiniGuncelle();

        JPanel vitalPaneli = new JPanel(new GridLayout(2, 4, 8, 8));
        vitalPaneli.setOpaque(false);
        vitalPaneli.add(ArayuzYardimcisi.etiketOlustur("Ateş (°C):", Tema.KALIN, Tema.METIN_IKINCIL));
        vitalPaneli.add(txtAtes);
        vitalPaneli.add(ArayuzYardimcisi.etiketOlustur("  Nabız:", Tema.KALIN, Tema.METIN_IKINCIL));
        vitalPaneli.add(txtNabiz);
        vitalPaneli.add(ArayuzYardimcisi.etiketOlustur("SpO2 (%):", Tema.KALIN, Tema.METIN_IKINCIL));
        vitalPaneli.add(txtSpo2);
        vitalPaneli.add(ArayuzYardimcisi.etiketOlustur("  Ağrı:", Tema.KALIN, Tema.METIN_IKINCIL));
        vitalPaneli.add(lblAgriDegeri);

        alerjiKutulari = onayKutulariOlustur(RiskEtiketi.ALERJILER);
        kronikKutulari = onayKutulariOlustur(RiskEtiketi.KRONIK_DURUMLAR);

        int satir = 0;
        bolumBasligiEkle(kart, satir++, "VİTAL BULGULAR");
        tamGenislikEkle(kart, satir++, vitalPaneli);
        tamGenislikEkle(kart, satir++, sldAgri);
        bolumBasligiEkle(kart, satir++, "ALERJİLER");
        tamGenislikEkle(kart, satir++, kutulariPaneleKoy(alerjiKutulari));
        bolumBasligiEkle(kart, satir++, "KRONİK DURUMLAR");
        tamGenislikEkle(kart, satir++, kutulariPaneleKoy(kronikKutulari));
        bosluguDoldur(kart, satir);
        return kart;
    }

    private JCheckBox[] onayKutulariOlustur(String[] secenekler) {
        JCheckBox[] kutular = new JCheckBox[secenekler.length];
        for (int i = 0; i < secenekler.length; i++) {
            kutular[i] = new JCheckBox(secenekler[i]);
            kutular[i].setOpaque(false);
            kutular[i].setForeground(Tema.METIN_ANA);
            kutular[i].setFont(Tema.NORMAL);
            kutular[i].setFocusPainted(false);
        }
        return kutular;
    }

    private JRadioButton radyoButonOlustur(String metin) {
        JRadioButton buton = new JRadioButton(metin);
        buton.setOpaque(false);
        buton.setForeground(Tema.METIN_ANA);
        buton.setFont(Tema.NORMAL);
        buton.setFocusPainted(false);
        return buton;
    }

    private void agriEtiketiniGuncelle() {
        int agri = sldAgri.getValue();
        lblAgriDegeri.setText(agri + " / 10");
        if (agri >= 8) {
            lblAgriDegeri.setForeground(Tema.KIRMIZI);
        } else if (agri >= 5) {
            lblAgriDegeri.setForeground(Tema.TURUNCU);
        } else {
            lblAgriDegeri.setForeground(Tema.YESIL);
        }
    }

    private JPanel kutulariPaneleKoy(JCheckBox[] kutular) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 2));
        panel.setOpaque(false);
        for (JCheckBox kutu : kutular) {
            panel.add(kutu);
        }
        return panel;
    }

    // Kapasite kontrolü (Modül 2)

    // Poliklinik listesindeki örnek şikayetler
    private String ornekSikayetler(String poliklinikAdi) {
        switch (poliklinikAdi) {
            case "Acil Dahiliye":
                return "ateş, karın ağrısı";
            case "Kardiyoloji":
                return "göğüs ağrısı, çarpıntı";
            case "Göğüs Hastalıkları":
                return "öksürük, nefes darlığı";
            case "Ortopedi":
                return "kırık, burkulma";
            default:
                return "";
        }
    }

    private void ilkUygunPoliklinigiSec() {
        for (int i = 0; i < poliklinikler.size(); i++) {
            if (!poliklinikler.get(i).doluMu()) {
                cmbPoliklinik.setSelectedIndex(i);
                return;
            }
        }
    }

    private void poliklinikDegisti() {
        Poliklinik secilen = poliklinikler.get(cmbPoliklinik.getSelectedIndex());
        try {
            Doktor doktor = secilen.enUygunDoktoruBul();
            String yogunluk = "";
            if (secilen.yogunMu()) {
                yogunluk = " - yoğun";
                lblKapasiteBilgisi.setForeground(Tema.TURUNCU);
            } else {
                lblKapasiteBilgisi.setForeground(Tema.METIN_IKINCIL);
            }
            lblKapasiteBilgisi.setText("Doktor: " + doktor.getUnvanliAd() + " (%"
                    + doktor.dolulukYuzdesi() + " dolu)" + yogunluk);
            btnKaydet.setEnabled(true);
        } catch (KapasiteAsimiException ex) {
            lblKapasiteBilgisi.setText("Bu poliklinik dolu! Başka poliklinik seçin.");
            lblKapasiteBilgisi.setForeground(Tema.KIRMIZI);
            btnKaydet.setEnabled(false);
        }
    }

    // Klavye kuralları

    // Kutuya yazılabilecek karakterleri ve en fazla uzunluğu sınırlar
    private void klavyeKuraliEkle(MetinKutusuTasarimi alan, String tur, int enFazla) {
        alan.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char karakter = e.getKeyChar();
                // Silme, Enter ve Ctrl tuşları her zaman çalışır
                if (karakter == KeyEvent.VK_BACK_SPACE || karakter == KeyEvent.VK_DELETE
                        || karakter == KeyEvent.VK_ENTER || e.isControlDown()) {
                    return;
                }

                boolean ayracVar = alan.getText().contains(".") || alan.getText().contains(",");
                boolean uygun;
                switch (tur) {
                    case "RAKAM":
                        uygun = Character.isDigit(karakter);
                        break;
                    case "HARF":
                        uygun = Character.isLetter(karakter) || karakter == ' ';
                        break;
                    case "ONDALIK":
                        uygun = Character.isDigit(karakter) || ((karakter == '.' || karakter == ',') && !ayracVar);
                        break;
                    default:
                        uygun = true;
                }

                // Uzunluk sınırı (seçili yazının üzerine yazılabilir)
                if (alan.getText().length() >= enFazla && alan.getSelectedText() == null) {
                    uygun = false;
                }

                if (!uygun) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }

    // Kaydetme ve hata kontrolü

    private boolean metinAlanlariGecerliMi() {
        if (!Dogrulama.sadeceHarfMi(txtAd.getText()) || txtAd.getText().trim().length() < 2) {
            return hataGoster(txtAd, "Ad en az 2 harf olmalı ve sadece harflerden oluşmalıdır!");
        }
        if (!Dogrulama.sadeceHarfMi(txtSoyad.getText()) || txtSoyad.getText().trim().length() < 2) {
            return hataGoster(txtSoyad, "Soyad en az 2 harf olmalı ve sadece harflerden oluşmalıdır!");
        }
        if (txtTc.getText().trim().length() != 11) {
            return hataGoster(txtTc, "T.C. Kimlik No 11 haneli olmalıdır!");
        }
        if (!Dogrulama.tcGecerliMi(txtTc.getText())) {
            return hataGoster(txtTc, "T.C. Kimlik No sadece rakamdan oluşmalı ve 0 ile başlayamaz!");
        }
        if (Dogrulama.bosMu(txtSikayet.getText())) {
            return hataGoster(txtSikayet, "Şikayet boş bırakılamaz!");
        }
        return true;
    }

    private boolean hataGoster(MetinKutusuTasarimi alan, String mesaj) {
        alan.hataliIsaretle();
        JOptionPane.showMessageDialog(this, mesaj, "Hatalı Veri Girişi", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private void kaydet() {
        if (!metinAlanlariGecerliMi()) {
            return;
        }

        String cinsiyet;
        if (rbKadin.isSelected()) {
            cinsiyet = Cinsiyet.KADIN;
        } else if (rbErkek.isSelected()) {
            cinsiyet = Cinsiyet.ERKEK;
        } else {
            JOptionPane.showMessageDialog(this, "Lütfen cinsiyet seçiniz!", "Hatalı Veri Girişi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int yas, nabiz, spo2;
        double ates;
        // Her değer önce sayıya çevrilir, sonra aralığı kontrol edilir.
        // Hatalı değerin kutusu kırmızı işaretlenir.
        try {
            yas = Integer.parseInt(txtYas.getText().trim());
        } catch (NumberFormatException ex) {
            hataGoster(txtYas, "Yaş alanına geçerli bir tam sayı giriniz!");
            return;
        }
        if (!Dogrulama.araliktaMi(yas, Hasta.YAS_MIN, Hasta.YAS_MAX)) {
            hataGoster(txtYas, "Yaş " + Hasta.YAS_MIN + " ile " + Hasta.YAS_MAX + " arasında olmalıdır!");
            return;
        }
        try {
            ates = Double.parseDouble(txtAtes.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            hataGoster(txtAtes, "Ateş alanına geçerli bir sayı giriniz! (Örn: 38.5)");
            return;
        }
        if (!Dogrulama.araliktaMi(ates, VitalBulgular.ATES_MIN, VitalBulgular.ATES_MAX)) {
            hataGoster(txtAtes, "Ateş " + VitalBulgular.ATES_MIN + " ile " + VitalBulgular.ATES_MAX
                    + " °C arasında olmalıdır!");
            return;
        }
        try {
            nabiz = Integer.parseInt(txtNabiz.getText().trim());
        } catch (NumberFormatException ex) {
            hataGoster(txtNabiz, "Nabız alanına geçerli bir tam sayı giriniz!");
            return;
        }
        if (!Dogrulama.araliktaMi(nabiz, VitalBulgular.NABIZ_MIN, VitalBulgular.NABIZ_MAX)) {
            hataGoster(txtNabiz, "Nabız " + VitalBulgular.NABIZ_MIN + " ile " + VitalBulgular.NABIZ_MAX
                    + " arasında olmalıdır!");
            return;
        }
        try {
            spo2 = Integer.parseInt(txtSpo2.getText().trim());
        } catch (NumberFormatException ex) {
            hataGoster(txtSpo2, "SpO2 alanına geçerli bir tam sayı giriniz!");
            return;
        }
        if (!Dogrulama.araliktaMi(spo2, VitalBulgular.SPO2_MIN, VitalBulgular.SPO2_MAX)) {
            hataGoster(txtSpo2, "SpO2 %" + VitalBulgular.SPO2_MIN + " ile %" + VitalBulgular.SPO2_MAX
                    + " arasında olmalıdır!");
            return;
        }
        int agri = sldAgri.getValue();

        try {
            VitalBulgular vitaller = new VitalBulgular(ates, nabiz, spo2, agri);
            Hasta yeniHasta = yonetici.hastaOlustur(txtAd.getText(), txtSoyad.getText(), txtTc.getText(), yas,
                    cinsiyet, txtSikayet.getText(), vitaller);

            for (JCheckBox kutu : alerjiKutulari) {
                if (kutu.isSelected()) {
                    yeniHasta.alerjiEkle(kutu.getText());
                }
            }
            for (JCheckBox kutu : kronikKutulari) {
                if (kutu.isSelected()) {
                    yeniHasta.kronikDurumEkle(kutu.getText());
                }
            }

            Poliklinik secilen = poliklinikler.get(cmbPoliklinik.getSelectedIndex());
            yonetici.hastaKaydet(yeniHasta, secilen);
            kaydedilenHasta = yeniHasta;
            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hatalı Veri Girişi", JOptionPane.WARNING_MESSAGE);
        } catch (KapasiteAsimiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kapasite Dolu", JOptionPane.ERROR_MESSAGE);
            poliklinikDegisti();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Beklenmeyen bir hata oluştu: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void formuTemizle() {
        txtAd.setText("");
        txtSoyad.setText("");
        txtTc.setText("");
        txtYas.setText("");
        txtSikayet.setText("");

        txtAtes.setText("36.6");
        txtNabiz.setText("80");
        txtSpo2.setText("98");
        sldAgri.setValue(0);

        cinsiyetGrubu.clearSelection();
        for (JCheckBox kutu : alerjiKutulari) {
            kutu.setSelected(false);
        }
        for (JCheckBox kutu : kronikKutulari) {
            kutu.setSelected(false);
        }
        ilkUygunPoliklinigiSec();

        txtAd.requestFocus();
    }

    public Hasta getKaydedilenHasta() {
        return kaydedilenHasta;
    }

    // Yerleşim yardımcıları

    private void bolumBasligiEkle(JPanel panel, int satir, String metin) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = satir;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        int ustBosluk = 10;
        if (satir == 0) {
            ustBosluk = 0;
        }
        gbc.insets = new Insets(ustBosluk, 4, 4, 4);
        panel.add(ArayuzYardimcisi.etiketOlustur(metin, Tema.KUCUK_KALIN, Tema.TURKUAZ), gbc);
    }

    private void satirEkle(JPanel panel, int satir, String etiket, JComponent bilesen) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = satir;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        panel.add(ArayuzYardimcisi.etiketOlustur(etiket, Tema.KALIN, Tema.METIN_IKINCIL), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(bilesen, gbc);
    }

    private void tamGenislikEkle(JPanel panel, int satir, JComponent bilesen) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = satir;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);
        panel.add(bilesen, gbc);
    }

    private void bosluguDoldur(JPanel panel, int satir) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = satir;
        gbc.weighty = 1;
        JPanel bosluk = new JPanel();
        bosluk.setOpaque(false);
        panel.add(bosluk, gbc);
    }
}
