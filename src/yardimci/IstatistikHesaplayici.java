package yardimci;

import java.util.Arrays;

// Ortak Kısım
// Ortalama, medyan, en büyük ve en küçük hesapları
public class IstatistikHesaplayici {
    public static double ortalama(int[] dizi) {
        if (dizi.length == 0) {
            return 0;
        }
        int toplam = 0;
        for (int sayi : dizi) {
            toplam += sayi;
        }
        return (double) toplam / dizi.length;
    }

    public static double ortalama(double[] dizi) {
        if (dizi.length == 0) {
            return 0;
        }
        double toplam = 0;
        for (double sayi : dizi) {
            toplam += sayi;
        }
        return toplam / dizi.length;
    }

    // Medyan
    public static double medyan(int[] dizi) {
        if (dizi.length == 0) {
            return 0;
        }
        int[] kopya = new int[dizi.length];
        for (int i = 0; i < dizi.length; i++) {
            kopya[i] = dizi[i];
        }
        Arrays.sort(kopya);

        int orta = kopya.length / 2;
        if (kopya.length % 2 == 0) {
            return (kopya[orta - 1] + kopya[orta]) / 2.0;
        } else {
            return kopya[orta];
        }
    }

    public static int enBuyugunIndeksi(int[] dizi) {
        if (dizi.length == 0) {
            return -1;
        }
        int enBuyukIndeks = 0;
        for (int i = 1; i < dizi.length; i++) {
            if (dizi[i] > dizi[enBuyukIndeks]) {
                enBuyukIndeks = i;
            }
        }
        return enBuyukIndeks;
    }

    public static int enBuyugunIndeksi(double[] dizi) {
        if (dizi.length == 0) {
            return -1;
        }
        int enBuyukIndeks = 0;
        for (int i = 1; i < dizi.length; i++) {
            if (dizi[i] > dizi[enBuyukIndeks]) {
                enBuyukIndeks = i;
            }
        }
        return enBuyukIndeks;
    }

    public static int enKucugunIndeksi(int[] dizi) {
        if (dizi.length == 0) {
            return -1;
        }
        int enKucukIndeks = 0;
        for (int i = 1; i < dizi.length; i++) {
            if (dizi[i] < dizi[enKucukIndeks]) {
                enKucukIndeks = i;
            }
        }
        return enKucukIndeks;
    }

    public static double yuzdeHesapla(int sayi, int toplam) {
        if (toplam == 0) {
            return 0;
        }
        return (double) sayi * 100 / toplam;
    }
}
