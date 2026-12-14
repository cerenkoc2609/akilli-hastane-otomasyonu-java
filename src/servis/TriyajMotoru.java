package servis;

import model.Hasta;
import model.TriyajSeviyesi;
import model.TriyajSonucu;
import model.VitalBulgular;

import java.util.ArrayList;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Vital bulgulara göre risk puanı ve Kırmızı / Sarı / Yeşil alan ataması
public class TriyajMotoru {
    public static final int KIRMIZI_ESIK = 7;
    public static final int SARI_ESIK = 3;

    public TriyajSonucu degerlendir(Hasta hasta) {
        VitalBulgular v = hasta.getVitaller();
        int puan = 0;
        boolean kritikBulgu = false;
        ArrayList<String> gerekceler = new ArrayList<>();

        // 1) Ateş
        double ates = v.getAtes();
        if (ates >= 40.0) {
            puan += 3;
            gerekceler.add("+3  Ateş " + ates + " °C (çok yüksek)");
        } else if (ates >= 38.5) {
            puan += 2;
            gerekceler.add("+2  Ateş " + ates + " °C (yüksek)");
        } else if (ates >= 37.5) {
            puan += 1;
            gerekceler.add("+1  Ateş " + ates + " °C (hafif yüksek)");
        } else if (ates < 35.0) {
            puan += 3;
            gerekceler.add("+3  Vücut ısısı " + ates + " °C (çok düşük)");
        }
        if (ates >= 41.0 || ates < 33.0) {
            kritikBulgu = true;
        }

        // 2) Nabız
        int nabiz = v.getNabiz();
        if (nabiz > 130 || nabiz < 40) {
            puan += 3;
            gerekceler.add("+3  Nabız " + nabiz + " (tehlikeli seviyede)");
        } else if (nabiz > 110 || nabiz < 50) {
            puan += 2;
            gerekceler.add("+2  Nabız " + nabiz + " (normal dışı)");
        } else if (nabiz > 100) {
            puan += 1;
            gerekceler.add("+1  Nabız " + nabiz + " (hafif yüksek)");
        }
        if (nabiz > 150 || nabiz < 35) {
            kritikBulgu = true;
        }

        // 3) SpO2
        int spo2 = v.getOksijenSaturasyonu();
        if (spo2 < 90) {
            puan += 4;
            kritikBulgu = true;
            gerekceler.add("+4  SpO2 %" + spo2 + " (kritik düşük)");
        } else if (spo2 < 94) {
            puan += 2;
            gerekceler.add("+2  SpO2 %" + spo2 + " (düşük)");
        } else if (spo2 < 96) {
            puan += 1;
            gerekceler.add("+1  SpO2 %" + spo2 + " (sınırda)");
        }

        // 4) Ağrı
        int agriPuani;
        switch (v.getAgriSiddeti()) {
            case 10:
            case 9:
            case 8:
                agriPuani = 3;
                break;
            case 7:
            case 6:
            case 5:
                agriPuani = 2;
                break;
            case 4:
            case 3:
                agriPuani = 1;
                break;
            default:
                agriPuani = 0;
        }
        if (agriPuani > 0) {
            puan += agriPuani;
            gerekceler.add("+" + agriPuani + "  Ağrı şiddeti " + v.getAgriSiddeti() + "/10");
        }

        // 5) Yaş
        int yasPuani = hasta.yasRiskPuani();
        if (yasPuani > 0) {
            puan += yasPuani;
            gerekceler.add("+" + yasPuani + "  " + hasta.getRolAdi() + ", " + hasta.getYas() + " yaş (risk grubu)");
        }

        // 6) Kronik durumlar
        if (hasta.kronikDurumSayisi() >= 2) {
            puan += 1;
            gerekceler.add("+1  " + hasta.kronikDurumSayisi() + " kronik / özel durum");
        }

        // Alan ataması
        String seviye;
        if (kritikBulgu || puan >= KIRMIZI_ESIK) {
            seviye = TriyajSeviyesi.KIRMIZI;
        } else if (puan >= SARI_ESIK) {
            seviye = TriyajSeviyesi.SARI;
        } else {
            seviye = TriyajSeviyesi.YESIL;
        }

        if (gerekceler.isEmpty()) {
            gerekceler.add("Vital bulgular normal sınırlarda");
        }
        if (kritikBulgu) {
            gerekceler.add(0, "KRİTİK BULGU: puana bakılmadan Kırmızı Alan");
        }
        return new TriyajSonucu(puan, seviye, gerekceler, kritikBulgu);
    }
}
