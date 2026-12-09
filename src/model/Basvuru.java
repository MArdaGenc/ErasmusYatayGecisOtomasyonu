package model;

import exception.BasvuruSuresiDoluException;
import Util.Formatlayici;
import java.time.LocalDate;

// Tum basvuru turlerinin ortak ozelliklerini tutan 2. soyut (abstract) sinif
public abstract class Basvuru {
    private static long kodSayaci = 20260000L; // primitive long + static alan
    private final long basvuruKodu;            // final alan
    private Ogrenci ogrenci;
    private String hedefUniversite;
    private LocalDate basvuruTarihi;
    private LocalDate sonBasvuruTarihi;
    private BasvuruDurumu durum;
    private char donemKodu;                    // primitive char ('G': Guz, 'B': Bahar)

    public Basvuru(Ogrenci ogrenci, String hedefUniversite, LocalDate sonBasvuruTarihi, char donemKodu)
            throws BasvuruSuresiDoluException {
        LocalDate bugun = LocalDate.now();
        // Tarih karsilastirma (isAfter) ve checked exception firlatma
        if (sonBasvuruTarihi != null && bugun.isAfter(sonBasvuruTarihi)) {
            throw new BasvuruSuresiDoluException("Bu ilanin son basvuru tarihi (" +
                    Formatlayici.tarihFormatla(sonBasvuruTarihi) + ") gecmistir!");
        }
        this.basvuruKodu = ++kodSayaci;
        setOgrenci(ogrenci);
        setHedefUniversite(hedefUniversite);
        this.basvuruTarihi = bugun;
        this.sonBasvuruTarihi = (sonBasvuruTarihi != null) ? sonBasvuruTarihi : bugun.plusDays(30); // gun ekleme
        this.durum = BasvuruDurumu.BEKLEMEDE;
        setDonemKodu(donemKodu);
    }

    // Abstract metotlar (En az 2 adet)
    public abstract String basvuruTuruGetir();
    public abstract double genelPuanHesapla();

    // Somut (concrete) metotlar (En az 2 adet)
    public boolean suresiGectiMi() {
        return LocalDate.now().isAfter(sonBasvuruTarihi);
    }

    public String temelOzetGetir() {
        String donem = (donemKodu == 'G') ? "Guz" : "Bahar";
        return "#" + basvuruKodu + " [" + basvuruTuruGetir() + "] " + ogrenci.tamAdGetir()
                + " -> " + hedefUniversite + " (" + donem + ") | Durum: " + durum;
    }

    // Getter ve Setter metotlari
    public long getBasvuruKodu() { return basvuruKodu; }
    public Ogrenci getOgrenci() { return ogrenci; }

    public void setOgrenci(Ogrenci ogrenci) {
        if (ogrenci == null) throw new IllegalArgumentException("Ogrenci bos olamaz!");
        this.ogrenci = ogrenci;
    }

    public String getHedefUniversite() { return hedefUniversite; }

    public void setHedefUniversite(String hedefUniversite) {
        if (hedefUniversite == null || hedefUniversite.trim().isEmpty()) {
            throw new IllegalArgumentException("Hedef universite bos olamaz!");
        }
        this.hedefUniversite = hedefUniversite.trim();
    }

    public LocalDate getBasvuruTarihi() { return basvuruTarihi; }
    public LocalDate getSonBasvuruTarihi() { return sonBasvuruTarihi; }
    public BasvuruDurumu getDurum() { return durum; }
    public void setDurum(BasvuruDurumu durum) { this.durum = durum; }
    public char getDonemKodu() { return donemKodu; }

    public void setDonemKodu(char donemKodu) {
        char buyuk = Character.toUpperCase(donemKodu);
        if (buyuk != 'G' && buyuk != 'B') {
            throw new IllegalArgumentException("Donem kodu sadece 'G' (Guz) veya 'B' (Bahar) olabilir!");
        }
        this.donemKodu = buyuk;
    }

    @Override
    public String toString() {
        return temelOzetGetir() + " | Puan: " + String.format("%.2f", genelPuanHesapla());
    }
}