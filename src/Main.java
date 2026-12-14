import arayuz.GirisPenceresi;
import servis.HastaneYoneticisi;

import javax.swing.SwingUtilities;

// Ortak Kısım
// Programın başlangıç noktası
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HastaneYoneticisi yonetici = new HastaneYoneticisi();
            GirisPenceresi girisPenceresi = new GirisPenceresi(yonetici);
            girisPenceresi.setVisible(true);
        });
    }
}
