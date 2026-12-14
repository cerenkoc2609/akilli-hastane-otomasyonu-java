package servis;

import istisna.IlacEtkilesimException;
import model.Hasta;
import model.HastaDurumu;
import model.Ilac;
import model.RiskEtiketi;

import java.util.ArrayList;

// Modül 1 - Reçete & İlaç Etkileşim
// Reçeteye ilaç eklerken alerji ve ilaç etkileşimi kontrolü
public class ReceteKontrolServisi {
    private ArrayList<Ilac> ilacKatalogu = new ArrayList<>();

    public ReceteKontrolServisi() {
        katalogYukle();
    }

    private void katalogYukle() {
        ilacKatalogu.add(new Ilac("Parasetamol", "Ağrı kesici / ateş düşürücü",
                new String[]{RiskEtiketi.KARACIGER},
                new String[]{}));
        ilacKatalogu.add(new Ilac("İbuprofen", "Ağrı kesici (NSAİİ)",
                new String[]{RiskEtiketi.NSAII, RiskEtiketi.BOBREK, RiskEtiketi.HAMILELIK},
                new String[]{"Varfarin", "Aspirin"}));
        ilacKatalogu.add(new Ilac("Aspirin", "Ağrı kesici / kan sulandırıcı",
                new String[]{RiskEtiketi.NSAII, RiskEtiketi.ASTIM, RiskEtiketi.KANAMA},
                new String[]{"Varfarin", "İbuprofen"}));
        ilacKatalogu.add(new Ilac("Amoksisilin", "Antibiyotik (penisilin grubu)",
                new String[]{RiskEtiketi.PENISILIN},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Kotrimoksazol", "Antibiyotik (sülfonamid)",
                new String[]{RiskEtiketi.SULFONAMID},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Propranolol", "Beta bloker",
                new String[]{RiskEtiketi.ASTIM},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Metformin", "Diyabet ilacı",
                new String[]{RiskEtiketi.BOBREK},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Varfarin", "Kan sulandırıcı",
                new String[]{RiskEtiketi.KANAMA, RiskEtiketi.HAMILELIK},
                new String[]{"Aspirin", "İbuprofen"}));
        ilacKatalogu.add(new Ilac("Lisinopril", "Tansiyon ilacı",
                new String[]{RiskEtiketi.HAMILELIK},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Prednizolon", "Kortizon",
                new String[]{RiskEtiketi.DIYABET},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Salbutamol", "Bronş genişletici",
                new String[]{},
                new String[]{}));
        ilacKatalogu.add(new Ilac("Pantoprazol", "Mide koruyucu",
                new String[]{},
                new String[]{}));
    }

    public ArrayList<Ilac> getIlacKatalogu() {
        return new ArrayList<>(ilacKatalogu);
    }

    public Ilac adIleBul(String ilacAdi) {
        for (Ilac ilac : ilacKatalogu) {
            if (ilac.getAd().equalsIgnoreCase(ilacAdi)) {
                return ilac;
            }
        }
        return null;
    }

    public void ilacEkle(Hasta hasta, Ilac ilac) throws IlacEtkilesimException {
        if (hasta == null || ilac == null) {
            throw new IllegalArgumentException("Hasta ve ilaç seçilmelidir!");
        }
        if (!hasta.getDurum().equals(HastaDurumu.MUAYENEDE)) {
            throw new IllegalStateException("Reçete sadece muayenedeki hastaya yazılabilir!");
        }
        if (hasta.getRecete().ilacVarMi(ilac.getAd())) {
            throw new IllegalArgumentException(ilac.getAd() + " zaten reçetede var!");
        }

        ArrayList<String> nedenler = new ArrayList<>();

        // Kontrol 1: alerji ve kronik durum
        for (String riskliDurum : ilac.getRiskliDurumlar()) {
            if (hasta.alerjisiVarMi(riskliDurum)) {
                nedenler.add("Alerji: hastada " + riskliDurum + " var");
            } else if (hasta.kronikDurumuVarMi(riskliDurum)) {
                nedenler.add("Kronik durum: " + riskliDurum + " olan hastaya bu ilaç verilmemeli");
            }
        }

        // Kontrol 2: ilaç etkileşimi
        for (Ilac mevcutIlac : hasta.getRecete().getIlaclar()) {
            if (mevcutIlac.etkilesimVarMi(ilac)) {
                nedenler.add("İlaç etkileşimi: reçetedeki " + mevcutIlac.getAd() + " ile birlikte kullanılamaz");
            }
        }

        if (nedenler.size() > 0) {
            // Engellenen deneme: ilaç adı ve altında nedenler
            String kayit = ilac.getAd();
            for (String neden : nedenler) {
                kayit += "\n" + neden;
            }
            hasta.getRecete().engellenenEkle(kayit);
            throw new IlacEtkilesimException(ilac.getAd(), nedenler);
        }

        hasta.getRecete().ilacEkle(ilac);
    }
}
