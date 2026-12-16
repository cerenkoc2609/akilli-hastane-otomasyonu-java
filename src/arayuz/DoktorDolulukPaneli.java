package arayuz;

import model.Doktor;
import model.Kapasiteli;
import tasarim.DolulukCubugu;
import tasarim.KartPanelTasarimi;
import tasarim.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;

// Modül 2 - Poliklinik ve Doktor Yük Dengeleme
// Ana ekrandaki doktor doluluk paneli
public class DoktorDolulukPaneli extends KartPanelTasarimi {
    private ArrayList<Doktor> doktorlar;
    private ArrayList<JLabel> sayiEtiketleri = new ArrayList<>();
    private ArrayList<JLabel> durumEtiketleri = new ArrayList<>();
    private ArrayList<DolulukCubugu> cubuklar = new ArrayList<>();

    public DoktorDolulukPaneli(ArrayList<Doktor> doktorlar) {
        super(16);
        this.doktorlar = doktorlar;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setPreferredSize(new Dimension(205, 0));

        JLabel lblBaslik = ArayuzYardimcisi.etiketOlustur("DOKTOR DOLULUĞU", Tema.KUCUK_KALIN, Tema.METIN_IKINCIL);
        JLabel lblAciklama = ArayuzYardimcisi.etiketOlustur("Uyarı eşiği: %" + Kapasiteli.UYARI_YUZDESI,
                Tema.KUCUK, Tema.METIN_PASIF);
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblAciklama.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Yazılar panel genişliğince uzar, böylece Windows'ta son harf kesilmez
        lblBaslik.setMaximumSize(new Dimension(Integer.MAX_VALUE, lblBaslik.getPreferredSize().height));
        lblAciklama.setMaximumSize(new Dimension(Integer.MAX_VALUE, lblAciklama.getPreferredSize().height));
        add(lblBaslik);
        add(Box.createVerticalStrut(2));
        add(lblAciklama);
        add(Box.createVerticalStrut(14));

        for (Doktor doktor : doktorlar) {
            add(doktorSatiriOlustur(doktor));
            add(Box.createVerticalStrut(14));
        }
        add(Box.createVerticalGlue());
        guncelle();
    }

    private JPanel doktorSatiriOlustur(Doktor doktor) {
        JPanel ustSatir = new JPanel(new BorderLayout());
        ustSatir.setOpaque(false);
        JLabel lblAd = ArayuzYardimcisi.etiketOlustur(doktor.getKisaAd(), Tema.KALIN, Tema.METIN_ANA);
        lblAd.setToolTipText(doktor.getUnvanliAd());
        JLabel lblSayi = ArayuzYardimcisi.etiketOlustur("", Tema.KALIN, Tema.METIN_ANA);
        ustSatir.add(lblAd, BorderLayout.CENTER);
        ustSatir.add(lblSayi, BorderLayout.EAST);

        JPanel ortaSatir = new JPanel(new BorderLayout());
        ortaSatir.setOpaque(false);
        JLabel lblDurum = ArayuzYardimcisi.etiketOlustur("", Tema.KUCUK_KALIN, Tema.YESIL);
        ortaSatir.add(ArayuzYardimcisi.etiketOlustur(doktor.getBirim(), Tema.KUCUK, Tema.METIN_IKINCIL), BorderLayout.CENTER);
        ortaSatir.add(lblDurum, BorderLayout.EAST);

        DolulukCubugu cubuk = new DolulukCubugu();

        JPanel satir = new JPanel();
        satir.setOpaque(false);
        satir.setLayout(new BoxLayout(satir, BoxLayout.Y_AXIS));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ustSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ortaSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        cubuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        satir.add(ustSatir);
        satir.add(ortaSatir);
        satir.add(Box.createVerticalStrut(6));
        satir.add(cubuk);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, satir.getPreferredSize().height));

        sayiEtiketleri.add(lblSayi);
        durumEtiketleri.add(lblDurum);
        cubuklar.add(cubuk);
        return satir;
    }

    public void guncelle() {
        for (int i = 0; i < doktorlar.size(); i++) {
            Doktor doktor = doktorlar.get(i);
            Color renk = ArayuzYardimcisi.dolulukRengi(doktor);

            sayiEtiketleri.get(i).setText(doktor.getAktifHastaSayisi() + "/" + doktor.getMaxKapasite());
            sayiEtiketleri.get(i).setForeground(renk);
            durumEtiketleri.get(i).setText(ArayuzYardimcisi.dolulukDurumu(doktor));
            durumEtiketleri.get(i).setForeground(renk);
            cubuklar.get(i).guncelle(doktor.dolulukYuzdesi(), renk);
        }
    }
}
