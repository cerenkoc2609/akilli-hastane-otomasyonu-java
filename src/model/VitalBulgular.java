package model;

import yardimci.Dogrulama;

// Modül 3 - Akıllı Triyaj ve Dinamik Sıra
// Hastanın vital bulguları ve değer aralığı kontrolü
public class VitalBulgular {
    // Kabul edilen değer aralıkları
    public static final double ATES_MIN = 30.0;
    public static final double ATES_MAX = 45.0;
    public static final int NABIZ_MIN = 20;
    public static final int NABIZ_MAX = 250;
    public static final int SPO2_MIN = 50;
    public static final int SPO2_MAX = 100;
    public static final int AGRI_MIN = 0;
    public static final int AGRI_MAX = 10;

    // Canlı izlemede değerlerin kalacağı gerçekçi aralık
    public static final double IZLEME_ATES_MIN = 34.5;
    public static final double IZLEME_ATES_MAX = 41.5;
    public static final int IZLEME_NABIZ_MIN = 40;
    public static final int IZLEME_NABIZ_MAX = 170;
    public static final int IZLEME_SPO2_MIN = 82;
    public static final int IZLEME_SPO2_MAX = 100;

    private double ates;               // °C
    private int nabiz;                 // atım / dakika
    private int oksijenSaturasyonu;    // SpO2 (%)
    private int agriSiddeti;           // 0 - 10 arası

    public VitalBulgular(double ates, int nabiz, int oksijenSaturasyonu, int agriSiddeti) {
        if (!Dogrulama.araliktaMi(ates, ATES_MIN, ATES_MAX)) {
            throw new IllegalArgumentException("Ateş " + ATES_MIN + " ile " + ATES_MAX + " °C arasında olmalıdır!");
        }
        if (!Dogrulama.araliktaMi(nabiz, NABIZ_MIN, NABIZ_MAX)) {
            throw new IllegalArgumentException("Nabız " + NABIZ_MIN + " ile " + NABIZ_MAX + " arasında olmalıdır!");
        }
        if (!Dogrulama.araliktaMi(oksijenSaturasyonu, SPO2_MIN, SPO2_MAX)) {
            throw new IllegalArgumentException("SpO2 %" + SPO2_MIN + " ile %" + SPO2_MAX + " arasında olmalıdır!");
        }
        if (!Dogrulama.araliktaMi(agriSiddeti, AGRI_MIN, AGRI_MAX)) {
            throw new IllegalArgumentException("Ağrı şiddeti " + AGRI_MIN + " ile " + AGRI_MAX + " arasında olmalıdır!");
        }
        this.ates = Math.round(ates * 10) / 10.0;
        this.nabiz = nabiz;
        this.oksijenSaturasyonu = oksijenSaturasyonu;
        this.agriSiddeti = agriSiddeti;
    }

    public double getAtes() {
        return ates;
    }

    public int getNabiz() {
        return nabiz;
    }

    public int getOksijenSaturasyonu() {
        return oksijenSaturasyonu;
    }

    public int getAgriSiddeti() {
        return agriSiddeti;
    }
}
