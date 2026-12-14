package istisna;

import java.util.ArrayList;

// Modül 1 - Reçete & İlaç Etkileşim
// Riskli ilaç eklenmek istendiğinde fırlatılan hata
public class IlacEtkilesimException extends Exception {
    private String ilacAdi;
    private ArrayList<String> nedenler;

    public IlacEtkilesimException(String ilacAdi, ArrayList<String> nedenler) {
        super(mesajOlustur(ilacAdi, nedenler));
        this.ilacAdi = ilacAdi;
        this.nedenler = nedenler;
    }

    private static String mesajOlustur(String ilacAdi, ArrayList<String> nedenler) {
        String mesaj = "'" + ilacAdi + "' reçeteye eklenemez! İşlem güvenlik nedeniyle durduruldu.";
        for (String neden : nedenler) {
            mesaj += "\n  • " + neden;
        }
        return mesaj;
    }

    public String getIlacAdi() {
        return ilacAdi;
    }

    public ArrayList<String> getNedenler() {
        return nedenler;
    }
}
