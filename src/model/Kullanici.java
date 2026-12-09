package model;

import exception.GecersizDegerException;

// Tum kullanicilarin Ogrenci ve Koordinator ortak ozelliklerini tutan soyut sinif
public abstract class Kullanici {
    private static int kullaniciSayaci = 1000; // static alan: otomatik ID uretimi icin
    private final int kullaniciId;             // final alan: yapicida bir kez verilir
    private String ad;
    private String soyad;
    private String email;

    // Yapici 1: Tum bilgilerle olusturma
    public Kullanici(String ad, String soyad, String email) {
        this.kullaniciId = ++kullaniciSayaci;
        setAd(ad);
        setSoyad(soyad);
        setEmail(email);
    }

    // Yapici 2 (Constructor Overloading + this kullanimi)
    public Kullanici(String ad, String soyad) {
        this(ad, soyad, "belirtilmedi@gazi.edu.tr");
    }

    // Abstract metotlar (Alt siniflar tarafindan override edilecek)
    public abstract String rolGetir();
    public abstract void ozetBilgiYazdir();

    // Somut  metotlar
    public String tamAdGetir() {
        return ad + " " + soyad;
    }

    // Method Overloading: buyukHarf true ise tam adi buyuk harfle dondurur
    public String tamAdGetir(boolean buyukHarf) {
        return buyukHarf ? tamAdGetir().toUpperCase() : tamAdGetir();
    }

    // protected metot: Sadece alt siniflarin erisebildigi yardimci metot
    protected String kimlikEtiketiOlustur() {
        return "[" + kullaniciId + " - " + rolGetir() + "]";
    }

    // final metot: Alt siniflar tarafindan degistirilemez (ID guvenligi icin)
    public final int getKullaniciId() {
        return kullaniciId;
    }

    // static metot: Toplam olusturulan kullanici sayisini dondurur
    public static int getToplamKullaniciSayisi() {
        return kullaniciSayaci - 1000;
    }

    public String getAd() { return ad; }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Ad bos birakilamaz!");
        }
        this.ad = ad.trim();
    }

    public String getSoyad() { return soyad; }

    public void setSoyad(String soyad) {
        if (soyad == null || soyad.trim().isEmpty()) {
            throw new GecersizDegerException("Soyad bos birakilamaz!");
        }
        this.soyad = soyad.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new GecersizDegerException("Gecerli bir e-posta adresi giriniz!");
        }
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return kimlikEtiketiOlustur() + " " + tamAdGetir() + " (" + email + ")";
    }
}