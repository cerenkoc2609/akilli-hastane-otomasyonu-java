package arayuz;

import model.HastaDurumu;
import model.Kapasiteli;
import model.TriyajSeviyesi;
import tasarim.Tema;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

// Ortak Kısım
// Pencerelerin ortak kullandığı yardımcı metotlar
public class ArayuzYardimcisi {
    public static JLabel etiketOlustur(String metin, Font yaziTipi, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(yaziTipi);
        etiket.setForeground(renk);
        return etiket;
    }

    public static void comboStiliAyarla(JComboBox<String> combo) {
        combo.setBackground(Tema.KART);
        combo.setForeground(Tema.METIN_ANA);
        combo.setFont(Tema.NORMAL);
    }

    // Renk kuralları

    public static Color triyajRengi(String seviye) {
        if (seviye.equals(TriyajSeviyesi.KIRMIZI)) {
            return Tema.KIRMIZI;
        } else if (seviye.equals(TriyajSeviyesi.SARI)) {
            return Tema.SARI;
        } else if (seviye.equals(TriyajSeviyesi.YESIL)) {
            return Tema.YESIL;
        }
        return Tema.METIN_IKINCIL;
    }

    public static Color durumRengi(String durum) {
        if (durum.equals(HastaDurumu.SIRADA)) {
            return Tema.MAVI;
        } else if (durum.equals(HastaDurumu.MUAYENEDE)) {
            return Tema.TURKUAZ;
        }
        return Tema.METIN_PASIF;
    }

    public static Color dolulukRengi(Kapasiteli birim) {
        if (birim.doluMu()) {
            return Tema.KIRMIZI;
        } else if (birim.yogunMu()) {
            return Tema.TURUNCU;
        }
        return Tema.YESIL;
    }

    public static String dolulukDurumu(Kapasiteli birim) {
        if (birim.doluMu()) {
            return "DOLU";
        } else if (birim.yogunMu()) {
            return "YOĞUN";
        }
        return "UYGUN";
    }
}
