package tasarim;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Tasarım
// Yuvarlak köşeli kart paneli (hocamızın örneğinden uyarlandı)
public class KartPanelTasarimi extends JPanel {
    private int koseYaricapi;
    private Color kartRengi;
    private Color kenarlikRengi;
    private int kenarlikKalinligi = 1;

    public KartPanelTasarimi(int koseYaricapi, Color kartRengi, Color kenarlikRengi) {
        this.koseYaricapi = koseYaricapi;
        this.kartRengi = kartRengi;
        this.kenarlikRengi = kenarlikRengi;
        setOpaque(false);
    }

    public KartPanelTasarimi(int koseYaricapi) {
        this(koseYaricapi, Tema.KART, Tema.KART_KENARLIK);
    }

    public void kenarlikAyarla(Color renk, int kalinlik) {
        this.kenarlikRengi = renk;
        this.kenarlikKalinligi = kalinlik;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Kartın iç dolgu
        g2.setColor(kartRengi);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, koseYaricapi, koseYaricapi);

        // Kartın ince dış kenarlığı
        int pay = kenarlikKalinligi / 2;
        g2.setColor(kenarlikRengi);
        g2.setStroke(new BasicStroke(kenarlikKalinligi));
        g2.drawRoundRect(pay, pay, getWidth() - 1 - pay * 2, getHeight() - 1 - pay * 2, koseYaricapi, koseYaricapi);

        g2.dispose();
        super.paintComponent(g);
    }
}
