package service;

import model.Basvuru;
import java.util.ArrayList;
import java.util.List;

// Sinirli tur parametreli Generic depo sinifi
public class BasvuruDeposu<T extends Basvuru> {
    private final List<T> kayitlar = new ArrayList<>();

    public synchronized void ekle(T basvuru) {
        kayitlar.add(basvuru);
    }

    public synchronized boolean sil(T basvuru) {
        return kayitlar.remove(basvuru);
    }

    public synchronized List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    public synchronized int boyut() {
        return kayitlar.size();
    }

    // Generic Metot 1: Herhangi bir turdeki listeyi ekrana yazdirir
    public static <E> void listeYazdir(List<E> liste) {
        for (E eleman : liste) {
            System.out.println("  - " + eleman);
        }
    }

    // Method Overloading: listeyi baslikla birlikte ekrana yazdirir
    public static <E> void listeYazdir(List<E> liste, String baslik) {
        System.out.println("=== " + baslik + " ===");
        listeYazdir(liste);
    }

    // Generic Metot 2: Listede belirli bir elemanin olup olmadigini kontrol eder
    public static <E> boolean iceriyorMu(List<E> liste, E aranan) {
        return liste.contains(aranan);
    }

    // Wildcard (? extends Number) kullanimi: Sayisal puan listesinin ortalamasini hesaplar
    public static double ortalamaHesapla(List<? extends Number> sayilar) {
        if (sayilar == null || sayilar.isEmpty()) return 0.0;
        double toplam = 0.0;
        for (Number n : sayilar) {
            toplam += n.doubleValue();
        }
        return toplam / sayilar.size();
    }
}