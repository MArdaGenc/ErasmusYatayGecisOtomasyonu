package model;

// Farkli basvuru turlerine gore yerlestirme puani hesaplayan arayuz
public interface SiralamaHesaplanabilir {
    double yerlestirmePuaniHesapla();
    double ekPuanHesapla();
    String puanDetayiYazdir();
}