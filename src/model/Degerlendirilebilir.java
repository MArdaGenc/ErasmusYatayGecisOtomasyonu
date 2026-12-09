package model;

// Basvurularin kosullari saglayip saglamadigini denetleyen arayuz
public interface Degerlendirilebilir {
    boolean barajiGectiMi();
    String durumMesajiGetir();
    void basvuruyuSonuclandir();
}