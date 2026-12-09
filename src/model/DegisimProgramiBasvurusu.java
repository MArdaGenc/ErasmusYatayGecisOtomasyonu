package model;

import exception.BasvuruSuresiDoluException;
import java.time.LocalDate;

// 3 seviyeli kalitimin orta sinifi; hem extends hem coklu implements kullanir
public class DegisimProgramiBasvurusu extends Basvuru implements Degerlendirilebilir, SiralamaHesaplanabilir {
    private String hedefUlke;
    private double minGanoBaraji;

    public DegisimProgramiBasvurusu(Ogrenci ogrenci, String hedefUniversite, LocalDate sonBasvuruTarihi,
                                    char donemKodu, String hedefUlke, double minGanoBaraji)
            throws BasvuruSuresiDoluException {
        super(ogrenci, hedefUniversite, sonBasvuruTarihi, donemKodu);
        this.hedefUlke = hedefUlke;
        this.minGanoBaraji = minGanoBaraji;
    }

    @Override
    public String basvuruTuruGetir() {
        return "Degisim Programi";
    }

    @Override
    public double genelPuanHesapla() {
        return yerlestirmePuaniHesapla();
    }

    @Override
    public boolean barajiGectiMi() {
        return getOgrenci().getGano() >= minGanoBaraji;
    }

    @Override
    public String durumMesajiGetir() {
        return barajiGectiMi() ? "Baraj gecti, siralamaya alindi." : "GANO barajinin altinda.";
    }

    @Override
    public void basvuruyuSonuclandir() {
        if (barajiGectiMi()) {
            setDurum(BasvuruDurumu.ONAYLANDI);
        } else {
            setDurum(BasvuruDurumu.REDDEDILDI);
        }
    }

    @Override
    public double yerlestirmePuaniHesapla() {
        // GANO 100'luk sisteme cevrilir (4.00 -> 100)
        return (getOgrenci().getGano() * 25.0) + ekPuanHesapla();
    }

    @Override
    public double ekPuanHesapla() {
        return 0.0;
    }

    @Override
    public String puanDetayiYazdir() {
        return "Temel Puan: " + String.format("%.2f", yerlestirmePuaniHesapla());
    }

    public String getHedefUlke() { return hedefUlke; }
    public double getMinGanoBaraji() { return minGanoBaraji; }
}