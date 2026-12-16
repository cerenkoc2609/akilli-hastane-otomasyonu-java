package tasarim;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Tasarım
// Yuvarlak köşeli, renkli buton
public class ButonTasarimi extends JButton {
    private Color normalRenk;
    private Color hoverRenk;
    private Color aktifRenk;
    private int koseYaricapi = 14;

    public ButonTasarimi(String metin, Color normalRenk, Color hoverRenk) {
        super(metin);
        this.normalRenk = normalRenk;
        this.hoverRenk = hoverRenk;
        this.aktifRenk = normalRenk;

        setForeground(Tema.BEYAZ);
        setFont(Tema.KALIN);
        setBorder(new EmptyBorder(8, 14, 8, 14));

        // Java'nın hazır buton görünümü kapatılır
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);

        // Fare üzerine gelince el işareti çıkar
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Fare butonun üzerine gelince renk koyulaşır
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    aktifRenk = hoverRenk;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                aktifRenk = normalRenk;
                repaint();
            }
        });
    }

    public void renkGuncelle(Color yeniNormal, Color yeniHover) {
        this.normalRenk = yeniNormal;
        this.hoverRenk = yeniHover;
        this.aktifRenk = yeniNormal;
        repaint();
    }

    @Override
    public void setEnabled(boolean aktif) {
        super.setEnabled(aktif);
        if (aktif) {
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            aktifRenk = normalRenk;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (isEnabled()) {
            g2.setColor(aktifRenk);
        } else {
            g2.setColor(Tema.BUTON_PASIF);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), koseYaricapi, koseYaricapi);

        g2.dispose();
        // Butonun yazısı zeminin üstüne çizilir
        super.paintComponent(g);
    }
}
