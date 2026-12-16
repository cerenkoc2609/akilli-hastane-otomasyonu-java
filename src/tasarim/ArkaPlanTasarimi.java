package tasarim;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Tasarım
// Yukarıdan aşağıya renk geçişli arka plan
public class ArkaPlanTasarimi extends JPanel {
    private Color ustRenk;
    private Color altRenk;

    public ArkaPlanTasarimi(Color ustRenk, Color altRenk) {
        this.ustRenk = ustRenk;
        this.altRenk = altRenk;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // Renk geçişi daha yumuşak çizilir
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint gradyan = new GradientPaint(0, 0, ustRenk, 0, getHeight(), altRenk);
        g2.setPaint(gradyan);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
