package model;

import exception.GecersizDegerException;
import Util.Formatlayici;
import java.time.LocalDate;
import java.util.Objects;

// Anlasmali universitelerin kontenjan ve son basvuru tarihi bilgilerini tutan model sinifi
public class Universite {
    private static int kodSayaci = 100; // Otomatik universite kodu uretimi icin static alan
    private final int universiteKodu;   // final alan: yapicida bir kez verilir
    private String ad;
    private String ulke;
    private boolean yurtDisiMi;         // primitive boolean kullanimi
    private int kontenjan;
    private LocalDate sonBasvuruTarihi;

    // Yapici 1: Tum bilgilerle universite olusturma
    public Universite(String ad, String ulke, boolean yurtDisiMi, int kontenjan, LocalDate sonBasvuruTarihi) {
        this.universiteKodu = ++kodSayaci;
        setAd(ad);
        setUlke(ulke);
        this.yurtDisiMi = yurtDisiMi;
        setKontenjan(kontenjan);
        setSonBasvuruTarihi(sonBasvuruTarihi);
    }

    // Yapici 2 (Constructor Overloading + this(...) kullanimi): Varsayilan 30 gunluk basvuru suresi
    public Universite(String ad, String ulke, boolean yurtDisiMi, int kontenjan) {
        this(ad, ulke, yurtDisiMi, kontenjan, LocalDate.now().plusDays(30));
    }

    // Son basvuru tarihinin gecip gecmedigini kontrol eder (LocalDate.isBefore)
    public boolean basvuruSuresiDolduMu() {
        return sonBasvuruTarihi.isBefore(LocalDate.now());
    }

    // HashSet icinde ayni universitenin tekrar eklenmesini onlemek icin equals ve hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Universite)) return false;
        Universite that = (Universite) o;
        return ad.equalsIgnoreCase(that.ad) && ulke.equalsIgnoreCase(that.ulke);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ad.toLowerCase(), ulke.toLowerCase());
    }

    public int getUniversiteKodu() { return universiteKodu; }

    public String getAd() { return ad; }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Universite adi bos olamaz!");
        }
        this.ad = ad.trim();
    }

    public String getUlke() { return ulke; }

    public void setUlke(String ulke) {
        if (ulke == null || ulke.trim().isEmpty()) {
            throw new GecersizDegerException("Ulke adi bos olamaz!");
        }
        this.ulke = ulke.trim();
    }

    public boolean isYurtDisiMi() { return yurtDisiMi; }

    public void setYurtDisiMi(boolean yurtDisiMi) {
        this.yurtDisiMi = yurtDisiMi;
    }

    public int getKontenjan() { return kontenjan; }

    public void setKontenjan(int kontenjan) {
        if (kontenjan <= 0) {
            throw new GecersizDegerException("Kontenjan sifirdan buyuk olmalidir! Girilen: " + kontenjan);
        }
        this.kontenjan = kontenjan;
    }

    public LocalDate getSonBasvuruTarihi() { return sonBasvuruTarihi; }

    public void setSonBasvuruTarihi(LocalDate sonBasvuruTarihi) {
        if (sonBasvuruTarihi == null) {
            throw new GecersizDegerException("Son basvuru tarihi bos olamaz!");
        }
        this.sonBasvuruTarihi = sonBasvuruTarihi;
    }

    @Override
    public String toString() {
        String tur = yurtDisiMi ? "Yurt Disi" : "Yurt Ici";
        return "[" + universiteKodu + "] " + ad + " (" + ulke + " - " + tur + ")"
                + " | Kontenjan: " + kontenjan
                + " | Son Tarih: " + Formatlayici.tarihFormatla(sonBasvuruTarihi);
    }
}