package tasarim;

import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Tasarım
// Doktorun doluluğunu gösteren çubuk (JProgressBar'dan türetildi)
public class DolulukCubugu extends JProgressBar {
    private Color dolguRengi = Tema.YESIL;

    public DolulukCubugu() {
        super(0, 100);
        setBorderPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(120, 8));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
    }

    public void guncelle(int yeniYuzde, Color renk) {
        if (yeniYuzde < 0) {
            yeniYuzde = 0;
        }
        if (yeniYuzde > 100) {
            yeniYuzde = 100;
        }
        setValue(yeniYuzde);
        this.dolguRengi = renk;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int yukseklik = getHeight();

        g2.setColor(Tema.PASIF);
        g2.fillRoundRect(0, 0, getWidth(), yukseklik, yukseklik, yukseklik);

        int doluGenislik = getWidth() * getValue() / getMaximum();
        if (doluGenislik > 0) {
            g2.setColor(dolguRengi);
            g2.fillRoundRect(0, 0, Math.max(doluGenislik, yukseklik), yukseklik, yukseklik, yukseklik);
        }
        g2.dispose();
    }
}
