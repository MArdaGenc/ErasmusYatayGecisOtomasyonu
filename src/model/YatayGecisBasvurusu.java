package model;

import exception.BasvuruSuresiDoluException;
import java.time.LocalDate;

// 3. seviye alt sinif: Yatay Gecis ozel puanlama (GANO + YKS siralamasi)
public class YatayGecisBasvurusu extends DegisimProgramiBasvurusu {
    private String hedefBolum;
    private int yksBarajSiralamasi;

    public YatayGecisBasvurusu(Ogrenci ogrenci, String hedefUniversite, LocalDate sonBasvuruTarihi,
                               char donemKodu, String hedefBolum, int yksBarajSiralamasi)
            throws BasvuruSuresiDoluException {
        super(ogrenci, hedefUniversite, sonBasvuruTarihi, donemKodu, "Turkiye", 2.50);
        this.hedefBolum = hedefBolum;
        this.yksBarajSiralamasi = yksBarajSiralamasi;
    }

    @Override
    public String basvuruTuruGetir() {
        return "Yatay Gecis";
    }

    @Override
    public boolean barajiGectiMi() {
        return super.barajiGectiMi() && getOgrenci().getYksSiralamasi() <= yksBarajSiralamasi;
    }

    @Override
    public double yerlestirmePuaniHesapla() {
        double gano100 = getOgrenci().getGano() * 25.0;
        // YKS siralamasi ne kadar kucukse o kadar yuksek katki
        double yksKatki = Math.max(0, 100.0 - (getOgrenci().getYksSiralamasi() / 1000.0));
        return (gano100 * 0.60) + (yksKatki * 0.40);
    }

    public String getHedefBolum() { return hedefBolum; }
    public int getYksBarajSiralamasi() { return yksBarajSiralamasi; }
}