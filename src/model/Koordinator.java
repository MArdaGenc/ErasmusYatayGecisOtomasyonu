package model;

import exception.GecersizDegerException;

// Basvurulari yoneten universite koordinatorunu temsil eden sinif
public class Koordinator extends Kullanici {
    private String bolum;
    private String unvan;
    private String ofisNo;
    private boolean yetkiliMi; // primitive boolean kullanimi

    public Koordinator(String ad, String soyad, String email,
                       String bolum, String unvan, String ofisNo, boolean yetkiliMi) {
        super(ad, soyad, email);
        setBolum(bolum);
        setUnvan(unvan);
        setOfisNo(ofisNo);
        this.yetkiliMi = yetkiliMi;
    }

    @Override
    public String rolGetir() {
        return "Koordinator";
    }

    @Override
    public void ozetBilgiYazdir() {
        // Kosullu islec (?:) ve ust siniftaki protected metoda alt siniftan dogrudan erisim
        String yetkiDurumu = yetkiliMi ? "Tam Yetkili" : "Salt Okunur";
        System.out.println(kimlikEtiketiOlustur() + " " + tamAdGetir()
                + " | " + unvan + " - " + bolum + " (" + yetkiDurumu + ")");
    }

    public String getBolum() { return bolum; }

    public void setBolum(String bolum) {
        if (bolum == null || bolum.trim().isEmpty()) {
            throw new GecersizDegerException("Bolum bos olamaz!");
        }
        this.bolum = bolum.trim();
    }

    public String getUnvan() { return unvan; }

    public void setUnvan(String unvan) {
        if (unvan == null || unvan.trim().isEmpty()) {
            throw new GecersizDegerException("Unvan bos olamaz!");
        }
        this.unvan = unvan.trim();
    }

    public String getOfisNo() { return ofisNo; }
    public void setOfisNo(String ofisNo) { this.ofisNo = (ofisNo == null) ? "" : ofisNo.trim(); }

    public boolean isYetkiliMi() { return yetkiliMi; }
    public void setYetkiliMi(boolean yetkiliMi) { this.yetkiliMi = yetkiliMi; }

    @Override
    public String toString() {
        return super.toString() + " | " + unvan + " (" + bolum + ")";
    }
}