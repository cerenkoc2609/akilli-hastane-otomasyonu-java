package arayuz;

import model.CocukHasta;
import model.Hasta;
import model.TriyajSeviyesi;
import model.VitalBulgular;
import model.YasliHasta;
import servis.HastaneYoneticisi;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.DolulukCubugu;
import tasarim.KartPanelTasarimi;
import tasarim.Tema;
import yardimci.IstatistikHesaplayici;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

// Ortak Kısım
// Günlük istatistikler penceresi
public class IstatistikDiyalog extends JDialog {
    public IstatistikDiyalog(JFrame anaPencere, HastaneYoneticisi yonetici) {
        super(anaPencere, "İstatistikler", true);
        setSize(860, 560);
        setResizable(false);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 14));
        icerik.setBorder(new EmptyBorder(18, 18, 16, 18));
        setContentPane(icerik);

        // 1) Hastaları dizilere aktar
        ArrayList<Hasta> hastalar = yonetici.siraliHastalar();
        int hastaSayisi = hastalar.size();

        int[] yaslar = new int[hastaSayisi];
        double[] atesler = new double[hastaSayisi];
        int[] nabizlar = new int[hastaSayisi];
        int[] spo2Degerleri = new int[hastaSayisi];
        int[] triyajPuanlari = new int[hastaSayisi];

        int[] triyajSayilari = new int[3];
        int[] turSayilari = new int[3];

        for (int i = 0; i < hastaSayisi; i++) {
            Hasta h = hastalar.get(i);
            VitalBulgular v = h.getVitaller();
            yaslar[i] = h.getYas();
            atesler[i] = v.getAtes();
            nabizlar[i] = v.getNabiz();
            spo2Degerleri[i] = v.getOksijenSaturasyonu();
            triyajPuanlari[i] = h.getTriyajPuani();

            int sira = TriyajSeviyesi.oncelik(h.getTriyajSeviyesi()) - 1;
            if (sira >= 0 && sira < 3) {
                triyajSayilari[sira]++;
            }

            if (h instanceof CocukHasta) {
                turSayilari[0]++;
            } else if (h instanceof YasliHasta) {
                turSayilari[2]++;
            } else {
                turSayilari[1]++;
            }
        }

        // 2) Başlık
        JPanel baslik = new JPanel(new GridLayout(2, 1));
        baslik.setOpaque(false);
        baslik.add(ArayuzYardimcisi.etiketOlustur("İstatistikler", Tema.BASLIK_ORTA, Tema.TURKUAZ_KOYU));
        baslik.add(ArayuzYardimcisi.etiketOlustur("Toplam " + hastaSayisi + " hasta", Tema.KUCUK, Tema.METIN_IKINCIL));
        icerik.add(baslik, BorderLayout.NORTH);

        // 3) Özet kartları
        JPanel kartlar = new JPanel(new GridLayout(2, 4, 12, 12));
        kartlar.setOpaque(false);

        kartlar.add(ozetKarti("TOPLAM HASTA", String.valueOf(hastaSayisi), "", Tema.TURKUAZ));
        if (hastaSayisi > 0) {
            kartlar.add(ozetKarti("ORTALAMA YAŞ",
                    String.format("%.1f", IstatistikHesaplayici.ortalama(yaslar)), "", Tema.MAVI));
            kartlar.add(ozetKarti("MEDYAN YAŞ",
                    String.format("%.1f", IstatistikHesaplayici.medyan(yaslar)), "", Tema.MAVI));
            kartlar.add(ozetKarti("ORTALAMA PUAN",
                    String.format("%.1f", IstatistikHesaplayici.ortalama(triyajPuanlari)), "", Tema.SARI));
            kartlar.add(ozetKarti("ORTALAMA ATEŞ",
                    String.format("%.1f °C", IstatistikHesaplayici.ortalama(atesler)), "", Tema.TURUNCU));

            int enAtesli = IstatistikHesaplayici.enBuyugunIndeksi(atesler);
            int enHizliNabiz = IstatistikHesaplayici.enBuyugunIndeksi(nabizlar);
            int enDusukSpo2 = IstatistikHesaplayici.enKucugunIndeksi(spo2Degerleri);

            kartlar.add(ozetKarti("EN YÜKSEK ATEŞ", String.format("%.1f °C", atesler[enAtesli]),
                    hastalar.get(enAtesli).getAdSoyad(), Tema.KIRMIZI));
            kartlar.add(ozetKarti("EN YÜKSEK NABIZ", nabizlar[enHizliNabiz] + " /dk",
                    hastalar.get(enHizliNabiz).getAdSoyad(), Tema.KIRMIZI));
            kartlar.add(ozetKarti("EN DÜŞÜK SpO2", "%" + spo2Degerleri[enDusukSpo2],
                    hastalar.get(enDusukSpo2).getAdSoyad(), Tema.KIRMIZI));
        } else {
            // Hasta yokken ortalama hesaplanmaz
            kartlar.add(ozetKarti("ORTALAMA YAŞ", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("MEDYAN YAŞ", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("ORTALAMA PUAN", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("ORTALAMA ATEŞ", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("EN YÜKSEK ATEŞ", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("EN YÜKSEK NABIZ", "-", "kayıt yok", Tema.METIN_PASIF));
            kartlar.add(ozetKarti("EN DÜŞÜK SpO2", "-", "kayıt yok", Tema.METIN_PASIF));
        }

        // 4) Dağılım kartları
        String[] triyajAdlari = {TriyajSeviyesi.KIRMIZI, TriyajSeviyesi.SARI, TriyajSeviyesi.YESIL};
        Color[] triyajRenkleri = {Tema.KIRMIZI, Tema.SARI, Tema.YESIL};
        String[] turAdlari = {"Çocuk Hasta (0-17)", "Yetişkin Hasta (18-64)", "Yaşlı Hasta (65+)"};
        Color[] turRenkleri = {Tema.MAVI, Tema.TURKUAZ, Tema.TURUNCU};

        JPanel dagilimlar = new JPanel(new GridLayout(1, 2, 14, 0));
        dagilimlar.setOpaque(false);
        dagilimlar.add(dagilimKarti("TRİYAJ DAĞILIMI", triyajAdlari, triyajSayilari, triyajRenkleri, hastaSayisi));
        dagilimlar.add(dagilimKarti("HASTA TÜRÜ DAĞILIMI", turAdlari, turSayilari, turRenkleri, hastaSayisi));

        JPanel orta = new JPanel(new BorderLayout(0, 14));
        orta.setOpaque(false);
        orta.add(kartlar, BorderLayout.NORTH);
        orta.add(dagilimlar, BorderLayout.CENTER);
        icerik.add(orta, BorderLayout.CENTER);

        // 5) Kapat butonu
        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnKapat.setPreferredSize(new Dimension(110, 38));
        btnKapat.addActionListener(e -> dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        alt.add(btnKapat);
        icerik.add(alt, BorderLayout.SOUTH);
    }

    private KartPanelTasarimi ozetKarti(String baslik, String deger, String aciklama, Color renk) {
        KartPanelTasarimi kart = new KartPanelTasarimi(14);
        kart.setLayout(new GridLayout(3, 1, 0, 2));
        kart.setBorder(new EmptyBorder(10, 14, 10, 14));
        kart.add(ArayuzYardimcisi.etiketOlustur(baslik, Tema.KUCUK_KALIN, Tema.METIN_IKINCIL));
        kart.add(ArayuzYardimcisi.etiketOlustur(deger, Tema.BASLIK_BUYUK, renk));
        kart.add(ArayuzYardimcisi.etiketOlustur(aciklama, Tema.KUCUK, Tema.METIN_PASIF));
        return kart;
    }

    private KartPanelTasarimi dagilimKarti(String baslik, String[] adlar, int[] sayilar, Color[] renkler,
                                           int toplam) {
        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblBaslik = ArayuzYardimcisi.etiketOlustur(baslik, Tema.KUCUK_KALIN, Tema.METIN_IKINCIL);
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Başlık kart genişliğince uzar, böylece Windows'ta son harf kesilmez
        lblBaslik.setMaximumSize(new Dimension(Integer.MAX_VALUE, lblBaslik.getPreferredSize().height));
        kart.add(lblBaslik);
        kart.add(Box.createVerticalStrut(10));

        for (int i = 0; i < adlar.length; i++) {
            double yuzde = IstatistikHesaplayici.yuzdeHesapla(sayilar[i], toplam);

            JPanel ustSatir = new JPanel(new BorderLayout());
            ustSatir.setOpaque(false);
            ustSatir.add(ArayuzYardimcisi.etiketOlustur(adlar[i], Tema.KALIN, renkler[i]), BorderLayout.CENTER);
            ustSatir.add(ArayuzYardimcisi.etiketOlustur(
                    sayilar[i] + " hasta  |  %" + String.format("%.1f", yuzde), Tema.NORMAL, Tema.METIN_ANA),
                    BorderLayout.EAST);
            ustSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
            ustSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, ustSatir.getPreferredSize().height));

            DolulukCubugu cubuk = new DolulukCubugu();
            cubuk.guncelle((int) Math.round(yuzde), renkler[i]);
            cubuk.setAlignmentX(Component.LEFT_ALIGNMENT);

            kart.add(ustSatir);
            kart.add(Box.createVerticalStrut(6));
            kart.add(cubuk);
            kart.add(Box.createVerticalStrut(14));
        }
        kart.add(Box.createVerticalGlue());
        return kart;
    }
}
