package model;

import exception.BasvuruSuresiDoluException;
import exception.GecersizDegerException;
import java.time.LocalDate;

// 3. seviye alt sinif: Erasmus ozel puanlama (%50 GANO + %50 Dil) ve hibe orani
public class ErasmusBasvurusu extends DegisimProgramiBasvurusu {
    public static final double MIN_GANO = 3.00;
    public static final short MIN_DIL_PUANI = 75;

    private float aylikHibeEuro; // primitive float kullanimi
    private boolean ilkKezMi;

    public ErasmusBasvurusu(Ogrenci ogrenci, String hedefUniversite, LocalDate sonBasvuruTarihi,
                            char donemKodu, String hedefUlke, float aylikHibeEuro, boolean ilkKezMi)
            throws BasvuruSuresiDoluException {
        super(ogrenci, hedefUniversite, sonBasvuruTarihi, donemKodu, hedefUlke, MIN_GANO);
        setAylikHibeEuro(aylikHibeEuro);
        this.ilkKezMi = ilkKezMi;
    }

    @Override
    public String basvuruTuruGetir() {
        return "Erasmus";
    }

    @Override
    public boolean barajiGectiMi() {
        // Erasmus icin GANO >= 3.00 ve Dil >= 75 sarti
        return super.barajiGectiMi() && getOgrenci().getDilPuani() >= MIN_DIL_PUANI;
    }

    @Override
    public double yerlestirmePuaniHesapla() {
        double gano100 = getOgrenci().getGano() * 25.0;
        double dil = getOgrenci().getDilPuani();
        return (gano100 * 0.50) + (dil * 0.50) + ekPuanHesapla();
    }

    @Override
    public double ekPuanHesapla() {
        // Daha once yararlandiysa -10 puan kesintisi
        return ilkKezMi ? 0.0 : -10.0;
    }

    @Override
    public String puanDetayiYazdir() {
        // super.metotAdi() ile ust sinif davranisini genisletme
        return super.puanDetayiYazdir() + " | Hibe: " + aylikHibeEuro + " EUR | Ulke: " + getHedefUlke();
    }

    public float getAylikHibeEuro() { return aylikHibeEuro; }

    public void setAylikHibeEuro(float aylikHibeEuro) {
        if (aylikHibeEuro < 0) {
            throw new GecersizDegerException("Aylik hibe negatif olamaz!");
        }
        this.aylikHibeEuro = aylikHibeEuro;
    }

    public boolean isIlkKezMi() { return ilkKezMi; }
    public void setIlkKezMi(boolean ilkKezMi) { this.ilkKezMi = ilkKezMi; }

    @Override
    public String toString() {
        return super.toString() + " | Hibe: " + aylikHibeEuro + " EUR";
    }
}