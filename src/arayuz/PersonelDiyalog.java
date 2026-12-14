package arayuz;

import model.Personel;
import servis.HastaneYoneticisi;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.TabloTasarimi;
import tasarim.Tema;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

// Ortak Kısım
// Personel listesi penceresi
public class PersonelDiyalog extends JDialog {
    public PersonelDiyalog(JFrame anaPencere, HastaneYoneticisi yonetici) {
        super(anaPencere, "Personel Listesi", true);
        setSize(900, 480);
        setLocationRelativeTo(anaPencere);

        ArkaPlanTasarimi icerik = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        icerik.setLayout(new BorderLayout(0, 12));
        icerik.setBorder(new EmptyBorder(18, 18, 16, 18));
        setContentPane(icerik);

        JPanel baslik = new JPanel(new GridLayout(2, 1));
        baslik.setOpaque(false);
        baslik.add(ArayuzYardimcisi.etiketOlustur("Hastane Personeli", Tema.BASLIK_ORTA, Tema.TURKUAZ_KOYU));
        baslik.add(ArayuzYardimcisi.etiketOlustur("Doktor ve hemşireler",
                Tema.KUCUK, Tema.METIN_IKINCIL));
        icerik.add(baslik, BorderLayout.NORTH);

        String[] sutunlar = {"No", "Ad Soyad", "Rol", "Birim", "Görev Tanımı", "Ek Bilgi"};
        DefaultTableModel model = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Personel p : yonetici.getPersoneller()) {
            Object[] satir = {p.getId(), p.toString(), p.getRolAdi(), p.getBirim(), p.gorevTanimi(), p.ozetBilgi()};
            model.addRow(satir);
        }

        TabloTasarimi tablo = new TabloTasarimi(model) {
            @Override
            public Color hucreRengi(Object deger, int sutun) {
                if (sutun == 2 && deger.equals("Doktor")) {
                    return Tema.TURKUAZ;
                } else if (sutun == 2) {
                    return Tema.MAVI;
                }
                return null;
            }
        };
        tablo.sutunuOrtala(0);
        int[] genislikler = {45, 190, 80, 140, 200, 180};
        for (int i = 0; i < genislikler.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
        }

        KartPanelTasarimi kart = new KartPanelTasarimi(16);
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(10, 10, 10, 10));
        kart.add(tablo.kaydirmaPaneliOlustur(), BorderLayout.CENTER);
        icerik.add(kart, BorderLayout.CENTER);

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnKapat.setPreferredSize(new Dimension(110, 38));
        btnKapat.addActionListener(e -> dispose());

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);
        alt.add(btnKapat);
        icerik.add(alt, BorderLayout.SOUTH);
    }
}
