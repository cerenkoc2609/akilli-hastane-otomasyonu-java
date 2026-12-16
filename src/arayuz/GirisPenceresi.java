package arayuz;

import servis.HastaneYoneticisi;
import servis.KullaniciKontrol;
import tasarim.ArkaPlanTasarimi;
import tasarim.ButonTasarimi;
import tasarim.KartPanelTasarimi;
import tasarim.MetinKutusuTasarimi;
import tasarim.Tema;
import yardimci.Dogrulama;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

// Ortak Kısım
// Personel giriş ekranı
public class GirisPenceresi extends JFrame {
    private static final char GIZLI_KARAKTER = '•';

    private HastaneYoneticisi yonetici;
    private MetinKutusuTasarimi txtKullaniciAdi;
    private JPasswordField txtSifre;
    private JCheckBox chkSifreyiGoster;
    private JLabel lblHataliGiris;
    private int kalanHak = KullaniciKontrol.DENEME_HAKKI;

    public GirisPenceresi(HastaneYoneticisi yonetici) {
        this.yonetici = yonetici;

        setTitle("Akıllı Hastane - Giriş");
        setSize(460, 520);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ArkaPlanTasarimi arkaPlan = new ArkaPlanTasarimi(Tema.ARKA_PLAN, Tema.ARKA_PLAN_ALT);
        arkaPlan.setLayout(new GridBagLayout());
        setContentPane(arkaPlan);

        KartPanelTasarimi kart = new KartPanelTasarimi(20);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(26, 30, 18, 30));
        kart.setPreferredSize(new Dimension(360, 420));

        txtKullaniciAdi = new MetinKutusuTasarimi(16);

        txtSifre = new JPasswordField(16);
        txtSifre.setFont(Tema.NORMAL);
        txtSifre.setForeground(Tema.METIN_ANA);
        txtSifre.setBackground(Tema.KART);
        txtSifre.setCaretColor(Tema.TURKUAZ);
        txtSifre.setEchoChar(GIZLI_KARAKTER);
        txtSifre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.KART_KENARLIK, 1),
                new EmptyBorder(7, 10, 7, 10)));

        chkSifreyiGoster = new JCheckBox("Şifreyi göster");
        chkSifreyiGoster.setOpaque(false);
        chkSifreyiGoster.setFont(Tema.KUCUK);
        chkSifreyiGoster.setForeground(Tema.METIN_IKINCIL);
        chkSifreyiGoster.setFocusPainted(false);
        chkSifreyiGoster.addActionListener(e -> sifreGorunurlugunuDegistir());

        ButonTasarimi btnGiris = new ButonTasarimi("Giriş Yap", Tema.TURKUAZ, Tema.TURKUAZ_HOVER);
        btnGiris.setPreferredSize(new Dimension(200, 40));
        btnGiris.addActionListener(e -> girisYap());
        getRootPane().setDefaultButton(btnGiris);

        lblHataliGiris = ArayuzYardimcisi.etiketOlustur(" ", Tema.KUCUK_KALIN, Tema.KIRMIZI);
        lblHataliGiris.setVisible(false);

        int satir = 0;
        ekle(kart, ArayuzYardimcisi.etiketOlustur("AKILLI HASTANE", Tema.BASLIK_BUYUK, Tema.TURKUAZ), satir++, 0);
        ekle(kart, ArayuzYardimcisi.etiketOlustur("Triyaj & Hasta Güvenliği Sistemi", Tema.NORMAL,
                Tema.METIN_IKINCIL), satir++, 22);
        ekle(kart, ArayuzYardimcisi.etiketOlustur("Personel Girişi", Tema.BASLIK_ORTA, Tema.METIN_ANA), satir++, 14);
        ekle(kart, ArayuzYardimcisi.etiketOlustur("Kullanıcı adı", Tema.KALIN, Tema.METIN_IKINCIL), satir++, 4);
        ekle(kart, txtKullaniciAdi, satir++, 12);
        ekle(kart, ArayuzYardimcisi.etiketOlustur("Şifre", Tema.KALIN, Tema.METIN_IKINCIL), satir++, 4);
        ekle(kart, txtSifre, satir++, 4);
        ekle(kart, chkSifreyiGoster, satir++, 14);
        ekle(kart, btnGiris, satir++, 8);
        ekle(kart, lblHataliGiris, satir++, 0);

        // Araya boşluk koyulur, deneme hesabı kartın en altında durur
        GridBagConstraints bosluk = new GridBagConstraints();
        bosluk.gridy = satir++;
        bosluk.weighty = 1;
        kart.add(new JLabel(" "), bosluk);

        JLabel lblDenemeHesabi = ArayuzYardimcisi.etiketOlustur("admin - admin123", Tema.KUCUK, Tema.METIN_PASIF);
        lblDenemeHesabi.setHorizontalAlignment(SwingConstants.CENTER);
        ekle(kart, lblDenemeHesabi, satir, 0);

        // Giriş kartı pencerenin ortasında durur
        arkaPlan.add(kart);
    }

    private void ekle(JComponent kart, JComponent bilesen, int satir, int altBosluk) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = satir;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, altBosluk, 0);
        kart.add(bilesen, gbc);
    }

    private void sifreGorunurlugunuDegistir() {
        if (chkSifreyiGoster.isSelected()) {
            txtSifre.setEchoChar((char) 0);
        } else {
            txtSifre.setEchoChar(GIZLI_KARAKTER);
        }
    }

    private void girisYap() {
        String kullaniciAdi = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword());

        if (Dogrulama.bosMu(kullaniciAdi) || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kullanıcı adı ve şifre boş bırakılamaz!", "Eksik Bilgi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rol = KullaniciKontrol.girisYap(kullaniciAdi, sifre);
        if (rol != null) {
            AnaPencere anaPencere = new AnaPencere(yonetici, kullaniciAdi, rol);
            anaPencere.setVisible(true);
            dispose();
            return;
        }

        kalanHak--;
        if (kalanHak == 0) {
            JOptionPane.showMessageDialog(this, KullaniciKontrol.DENEME_HAKKI + " kez hatalı giriş yapıldı.\n"
                    + "Güvenlik nedeniyle program kapatılıyor.", "Giriş Engellendi", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        lblHataliGiris.setText("Kullanıcı adı veya şifre hatalı! Kalan hak: " + kalanHak);
        lblHataliGiris.setVisible(true);
        txtSifre.setText("");
        txtSifre.requestFocus();
    }
}
