package model;

// Modül 1 - Reçete & İlaç Etkileşim
// Alerji ve kronik durum etiketleri
public class RiskEtiketi {
    // Alerjiler
    public static final String PENISILIN = "Penisilin alerjisi";
    public static final String NSAII = "Aspirin/NSAİİ alerjisi";
    public static final String SULFONAMID = "Sülfonamid alerjisi";

    // Kronik / özel durumlar
    public static final String ASTIM = "Astım";
    public static final String BOBREK = "Böbrek yetmezliği";
    public static final String KARACIGER = "Karaciğer yetmezliği";
    public static final String KANAMA = "Kanama bozukluğu";
    public static final String DIYABET = "Diyabet";
    public static final String HIPERTANSIYON = "Hipertansiyon";
    public static final String HAMILELIK = "Hamilelik";

    public static final String[] ALERJILER = {PENISILIN, NSAII, SULFONAMID};
    public static final String[] KRONIK_DURUMLAR = {ASTIM, BOBREK, KARACIGER, KANAMA, DIYABET, HIPERTANSIYON, HAMILELIK};
}
