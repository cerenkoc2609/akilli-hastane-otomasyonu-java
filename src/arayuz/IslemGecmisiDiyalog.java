package arayuz;

import servis.HastaneYoneticisi;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.Tema;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

// Ortak Kısım
// Yapılan işlemlerin saatli listesi
public class IslemGecmisiDiyalog extends JDialog {
    public IslemGecmisiDiyalog(JFrame anaPencere, HastaneYoneticisi yonetici) {
        super(anaPencere, "İşlem Geçmişi", true);
        setSize(820, 500);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 12));
        icerik.setBorder(new EmptyBorder(18, 18, 16, 18));
        setContentPane(icerik);

        ArrayList<String> gecmis = yonetici.getIslemGecmisi();

        JPanel baslik = new JPanel(new GridLayout(2, 1));
        baslik.setOpaque(false);
        baslik.add(ArayuzYardimcisi.etiketOlustur("İşlem Geçmişi", Tema.BASLIK_ORTA, Tema.TURKUAZ_KOYU));
        baslik.add(ArayuzYardimcisi.etiketOlustur("Toplam " + gecmis.size() + " işlem, en yenisi en üstte",
                Tema.KUCUK, Tema.METIN_IKINCIL));
        icerik.add(baslik, BorderLayout.NORTH);

        DefaultListModel<String> listeModeli = new DefaultListModel<>();
        for (int i = gecmis.size() - 1; i >= 0; i--) {
            listeModeli.addElement(gecmis.get(i));
        }

        JList<String> lstGecmis = new JList<>(listeModeli);
        lstGecmis.setFont(Tema.NORMAL);
        lstGecmis.setForeground(Tema.METIN_ANA);
        lstGecmis.setSelectionBackground(Tema.SECIM);
        lstGecmis.setSelectionForeground(Tema.METIN_ANA);
        lstGecmis.setFixedCellHeight(28);

        JScrollPane kaydirma = new JScrollPane(lstGecmis);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());

        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(10, 12, 10, 12));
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
}
