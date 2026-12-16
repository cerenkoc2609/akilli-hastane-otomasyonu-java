package arayuz;

import model.Hasta;
import model.HastaDurumu;
import model.Ilac;
import model.TriyajSeviyesi;
import model.TriyajSonucu;
import model.VitalBulgular;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.Tema;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Hastanın triyaj raporu
public class HastaDetayDiyalog extends JDialog {
    private JPanel rapor;

    public HastaDetayDiyalog(JFrame anaPencere, Hasta hasta) {
        super(anaPencere, "Hasta Detayı - " + hasta.getAdSoyad(), true);
        setSize(620, 660);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 12));
        icerik.setBorder(new EmptyBorder(16, 16, 14, 16));
        setContentPane(icerik);

        // Rapor satırları alt alta dizilir
        rapor = new JPanel();
        rapor.setLayout(new BoxLayout(rapor, BoxLayout.Y_AXIS));
        rapor.setOpaque(false);
        rapor.setBorder(new EmptyBorder(6, 8, 6, 8));
        raporOlustur(hasta);

        JScrollPane kaydirma = new JScrollPane(rapor);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);

        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(8, 8, 8, 8));
        kart.add(kaydirma, BorderLayout.CENTER);
        icerik.add(kart, BorderLayout.CENTER);

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnKapat.setPreferredSize(new Dimension(110, 38));
        btnKapat.addActionListener(e -> dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        alt.add(btnKapat);
        icerik.add(alt, BorderLayout.SOUTH);
    }

    // Rapor

    private void raporOlustur(Hasta h) {
        TriyajSonucu sonuc = h.getTriyajSonucu();
        VitalBulgular v = h.getVitaller();

        // Kimlik bilgileri
        satirEkle(h.getAdSoyad(), Tema.BASLIK_ORTA, Tema.METIN_ANA);
        satirEkle(h.getRolAdi() + "  |  " + h.getYas() + " yaş  |  " + h.getCinsiyet() + "  |  T.C. "
                + h.getMaskeliTc(), Tema.NORMAL, Tema.METIN_IKINCIL);
        satirEkle("Şikayet: " + h.getSikayet() + "  |  Durum: " + h.getDurum(), Tema.NORMAL, Tema.METIN_ANA);

        // Triyaj sonucu
        bolumBasligi("TRİYAJ SONUCU");
        satirEkle(sonuc.getSeviye() + "   (Puan: " + sonuc.getPuan() + "  |  Hedef: "
                + TriyajSeviyesi.hedefSure(sonuc.getSeviye()) + ")", Tema.KALIN,
                ArayuzYardimcisi.triyajRengi(sonuc.getSeviye()));
        for (String gerekce : sonuc.getGerekceler()) {
            if (gerekce.startsWith("KRİTİK")) {
                satirEkle("    " + gerekce, Tema.KALIN, Tema.KIRMIZI);
            } else {
                satirEkle("    " + gerekce, Tema.NORMAL, Tema.METIN_ANA);
            }
        }

        // Vital bulgular
        bolumBasligi("VİTAL BULGULAR");
        satirEkle("Ateş: " + v.getAtes() + " °C   Nabız: " + v.getNabiz() + "   SpO2: %"
                + v.getOksijenSaturasyonu() + "   Ağrı: " + v.getAgriSiddeti() + "/10", Tema.NORMAL, Tema.METIN_ANA);

        // Poliklinik ve doktor
        bolumBasligi("POLİKLİNİK VE DOKTOR");
        satirEkle(h.getPoliklinik().getAd() + "  |  " + h.getDoktor().getUnvanliAd(), Tema.NORMAL, Tema.METIN_ANA);

        // Alerji ve kronik durumlar
        bolumBasligi("ALERJİ VE KRONİK DURUMLAR");
        satirEkle("Alerjiler: " + h.alerjiMetni(), Tema.NORMAL, Tema.METIN_ANA);
        satirEkle("Kronik / özel durumlar: " + h.kronikDurumMetni(), Tema.NORMAL, Tema.METIN_ANA);

        // Reçete
        bolumBasligi("REÇETE");
        if (h.getRecete().ilacSayisi() == 0) {
            if (h.getDurum().equals(HastaDurumu.SIRADA)) {
                satirEkle("Hasta henüz muayene edilmedi.", Tema.NORMAL, Tema.METIN_IKINCIL);
            } else {
                satirEkle("Reçeteye ilaç eklenmedi.", Tema.NORMAL, Tema.METIN_IKINCIL);
            }
        } else {
            for (Ilac ilac : h.getRecete().getIlaclar()) {
                satirEkle("•  " + ilac.getAd() + "  (" + ilac.getGrup() + ")", Tema.NORMAL, Tema.METIN_ANA);
            }
        }
        if (h.getRecete().getEngellenenDenemeler().size() > 0) {
            satirEkle(" ", Tema.NORMAL, Tema.METIN_ANA);
            satirEkle("Engellenen ilaçlar:", Tema.KALIN, Tema.KIRMIZI);
            for (String deneme : h.getRecete().getEngellenenDenemeler()) {
                String[] satirlar = deneme.split("\n");
                satirEkle("•  " + satirlar[0], Tema.KALIN, Tema.METIN_ANA);
                for (int i = 1; i < satirlar.length; i++) {
                    satirEkle("      " + satirlar[i], Tema.NORMAL, Tema.METIN_ANA);
                }
            }
        }
    }

    private void satirEkle(String metin, Font yaziTipi, Color renk) {
        JLabel satir = ArayuzYardimcisi.etiketOlustur(metin, yaziTipi, renk);
        // Satır pencere genişliğince uzar, böylece Windows'ta son harf kesilmez
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, satir.getPreferredSize().height));
        rapor.add(satir);
    }

    private void bolumBasligi(String baslik) {
        satirEkle(" ", Tema.NORMAL, Tema.METIN_ANA);
        satirEkle(baslik, Tema.KALIN, Tema.TURKUAZ);
    }
}
