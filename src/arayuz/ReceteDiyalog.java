package arayuz;

import istisna.IlacEtkilesimException;
import model.Hasta;
import model.Ilac;
import servis.ReceteKontrolServisi;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.Tema;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.util.ArrayList;

// Modül 1 - Reçete & İlaç Etkileşim
// Reçete yazma penceresi
public class ReceteDiyalog extends JDialog {
    private Hasta hasta;
    private ReceteKontrolServisi servis;
    private ArrayList<Ilac> katalog;

    private JComboBox<String> cmbIlac;
    private DefaultListModel<String> receteModeli = new DefaultListModel<>();
    private JList<String> lstRecete;
    private KartPanelTasarimi uyariKarti;
    private JLabel lblUyariBaslik;
    private JTextArea txtUyariAciklama;
    private ButonTasarimi btnCikar;

    public ReceteDiyalog(JFrame anaPencere, Hasta hasta, ReceteKontrolServisi servis) {
        super(anaPencere, "Reçete Yaz", true);
        this.hasta = hasta;
        this.servis = servis;
        this.katalog = servis.getIlacKatalogu();

        setSize(760, 600);
        setResizable(false);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 12));
        icerik.setBorder(new EmptyBorder(18, 18, 16, 18));
        setContentPane(icerik);

        icerik.add(hastaKartiOlustur(), BorderLayout.NORTH);
        icerik.add(ortaBolumOlustur(), BorderLayout.CENTER);
        icerik.add(butonlariOlustur(), BorderLayout.SOUTH);

        uyariGoster(Tema.TURKUAZ, "İlaç seçip Ekle'ye basın.", "Alerji ve ilaç etkileşimi otomatik kontrol edilir.");
        listeyiYenile();
    }

    // ---------------- Bileşenler ----------------

    private KartPanelTasarimi hastaKartiOlustur() {
        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new GridLayout(4, 1, 0, 3));
        kart.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel ustSatir = new JPanel(new BorderLayout());
        ustSatir.setOpaque(false);
        ustSatir.add(ArayuzYardimcisi.etiketOlustur(hasta.getAdSoyad(), Tema.BASLIK_ORTA, Tema.METIN_ANA), BorderLayout.WEST);
        ustSatir.add(ArayuzYardimcisi.etiketOlustur(hasta.getTriyajSeviyesi() + "  |  Puan " + hasta.getTriyajPuani(),
                Tema.KALIN, ArayuzYardimcisi.triyajRengi(hasta.getTriyajSeviyesi())), BorderLayout.EAST);
        kart.add(ustSatir);

        kart.add(ArayuzYardimcisi.etiketOlustur(hasta.getYas() + " yaş  |  " + hasta.getCinsiyet() + "  |  "
                + hasta.getPoliklinik().getAd() + "  |  " + hasta.getDoktor().getUnvanliAd(), Tema.NORMAL, Tema.METIN_IKINCIL));

        Color alerjiRengi = Tema.METIN_IKINCIL;
        if (!hasta.alerjiMetni().equals("Yok")) {
            alerjiRengi = Tema.KIRMIZI;
        }
        Color kronikRengi = Tema.METIN_IKINCIL;
        if (!hasta.kronikDurumMetni().equals("Yok")) {
            kronikRengi = Tema.TURUNCU;
        }
        kart.add(ArayuzYardimcisi.etiketOlustur("Alerjiler: " + hasta.alerjiMetni(), Tema.KALIN, alerjiRengi));
        kart.add(ArayuzYardimcisi.etiketOlustur("Kronik / özel durumlar: " + hasta.kronikDurumMetni(), Tema.KALIN, kronikRengi));
        return kart;
    }

    private JPanel ortaBolumOlustur() {
        cmbIlac = new JComboBox<>();
        for (Ilac ilac : katalog) {
            cmbIlac.addItem(ilac.getAd() + "  -  " + ilac.getGrup());
        }
        ArayuzYardimcisi.comboStiliAyarla(cmbIlac);
        cmbIlac.setMaximumRowCount(12);

        ButonTasarimi btnEkle = new ButonTasarimi("Ekle", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnEkle.setPreferredSize(new Dimension(110, 38));
        btnEkle.addActionListener(e -> ilacEkle());

        JPanel secimSatiri = new JPanel(new BorderLayout(10, 0));
        secimSatiri.setOpaque(false);
        secimSatiri.add(ArayuzYardimcisi.etiketOlustur("İlaç:", Tema.KALIN, Tema.METIN_IKINCIL), BorderLayout.WEST);
        secimSatiri.add(cmbIlac, BorderLayout.CENTER);
        secimSatiri.add(btnEkle, BorderLayout.EAST);

        uyariKarti = new KartPanelTasarimi(14);
        uyariKarti.setLayout(new BorderLayout(0, 2));
        uyariKarti.setBorder(new EmptyBorder(12, 16, 12, 16));
        lblUyariBaslik = ArayuzYardimcisi.etiketOlustur(" ", Tema.KALIN, Tema.TURKUAZ);
        // Uyarı açıklaması (birden fazla satır olabilir)
        txtUyariAciklama = new JTextArea(" ");
        txtUyariAciklama.setEditable(false);
        txtUyariAciklama.setFocusable(false);
        txtUyariAciklama.setOpaque(false);
        txtUyariAciklama.setLineWrap(true);
        txtUyariAciklama.setWrapStyleWord(true);
        txtUyariAciklama.setFont(Tema.NORMAL);
        txtUyariAciklama.setForeground(Tema.METIN_ANA);
        uyariKarti.add(lblUyariBaslik, BorderLayout.NORTH);
        uyariKarti.add(txtUyariAciklama, BorderLayout.CENTER);

        lstRecete = new JList<>(receteModeli);
        lstRecete.setFont(Tema.NORMAL);
        lstRecete.setForeground(Tema.METIN_ANA);
        lstRecete.setSelectionBackground(Tema.SECIM);
        lstRecete.setSelectionForeground(Tema.METIN_ANA);
        lstRecete.setFixedCellHeight(32);
        lstRecete.addListSelectionListener(e -> btnCikar.setEnabled(lstRecete.getSelectedIndex() != -1));

        JScrollPane kaydirma = new JScrollPane(lstRecete);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());

        KartPanelTasarimi listeKarti = new KartPanelTasarimi(16);
        listeKarti.setLayout(new BorderLayout(0, 8));
        listeKarti.setBorder(new EmptyBorder(12, 14, 12, 14));
        listeKarti.add(ArayuzYardimcisi.etiketOlustur("REÇETEDEKİ İLAÇLAR", Tema.KUCUK_KALIN, Tema.TURKUAZ), BorderLayout.NORTH);
        listeKarti.add(kaydirma, BorderLayout.CENTER);

        JPanel ust = new JPanel(new BorderLayout(0, 12));
        ust.setOpaque(false);
        ust.add(secimSatiri, BorderLayout.NORTH);
        ust.add(uyariKarti, BorderLayout.CENTER);

        JPanel orta = new JPanel(new BorderLayout(0, 12));
        orta.setOpaque(false);
        orta.add(ust, BorderLayout.NORTH);
        orta.add(listeKarti, BorderLayout.CENTER);
        return orta;
    }

    private JPanel butonlariOlustur() {
        btnCikar = new ButonTasarimi("İlacı Çıkar", Tema.KIRMIZI, Tema.KIRMIZI_HOVER);
        btnCikar.setPreferredSize(new Dimension(130, 38));
        btnCikar.setEnabled(false);
        btnCikar.addActionListener(e -> seciliIlaciCikar());

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", Tema.TURKUAZ_ACIK, Tema.TURKUAZ_ACIK_HOVER);
        btnKapat.setForeground(Tema.TURKUAZ_KOYU);
        btnKapat.setPreferredSize(new Dimension(110, 38));
        btnKapat.addActionListener(e -> dispose());

        JPanel butonlar = new JPanel(new BorderLayout());
        butonlar.setOpaque(false);
        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sol.setOpaque(false);
        sol.add(btnCikar);
        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sag.setOpaque(false);
        sag.add(btnKapat);
        butonlar.add(sol, BorderLayout.WEST);
        butonlar.add(sag, BorderLayout.EAST);
        return butonlar;
    }

    // ---------------- İşlemler ----------------

    private void ilacEkle() {
        Ilac secilenIlac = katalog.get(cmbIlac.getSelectedIndex());
        try {
            servis.ilacEkle(hasta, secilenIlac);
            uyariGoster(Tema.YESIL, secilenIlac.getAd() + " reçeteye eklendi.", "");
            listeyiYenile();
        } catch (IlacEtkilesimException ex) {
            String nedenler = "";
            for (String neden : ex.getNedenler()) {
                if (!nedenler.isEmpty()) {
                    nedenler += "\n";
                }
                nedenler += "• " + neden;
            }
            uyariGoster(Tema.KIRMIZI, ex.getIlacAdi() + " reçeteye eklenemez!", nedenler);
            Toolkit.getDefaultToolkit().beep();
        } catch (IllegalArgumentException ex) {
            uyariGoster(Tema.TURUNCU, ex.getMessage(), "");
        } catch (IllegalStateException ex) {
            uyariGoster(Tema.TURUNCU, ex.getMessage(), "");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Beklenmeyen bir hata oluştu: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seciliIlaciCikar() {
        int secilenSira = lstRecete.getSelectedIndex();
        if (secilenSira == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen listeden bir ilaç seçiniz!");
            return;
        }
        String secilenSatir = lstRecete.getSelectedValue();
        int onay = JOptionPane.showConfirmDialog(this, secilenSatir.trim() + "\n\nReçeteden çıkarılsın mı?",
                "Onay", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            hasta.getRecete().ilacCikar(secilenSira);
            uyariGoster(Tema.TURKUAZ, "İlaç reçeteden çıkarıldı.", "");
            listeyiYenile();
        }
    }

    private void listeyiYenile() {
        receteModeli.clear();
        int sira = 1;
        for (Ilac ilac : hasta.getRecete().getIlaclar()) {
            receteModeli.addElement("  " + sira + ".  " + ilac.getAd() + "   (" + ilac.getGrup() + ")");
            sira++;
        }
        btnCikar.setEnabled(false);
    }

    private void uyariGoster(Color renk, String baslik, String aciklama) {
        lblUyariBaslik.setText(baslik);
        lblUyariBaslik.setForeground(renk);
        txtUyariAciklama.setText(aciklama);
        if (renk == Tema.TURKUAZ) {
            uyariKarti.kenarlikAyarla(renk, 1);
        } else {
            uyariKarti.kenarlikAyarla(renk, 2);
        }
    }
}
