package model;

import exception.GecersizDegerException;
import exception.GecersizGanoException;
import java.util.Objects;

// Ogrenci bilgilerini tutan ve GANO'ya gore dogal siralama  yapan sinif
public class Ogrenci extends Kullanici implements Comparable<Ogrenci> {
    public static final double MIN_GANO = 0.0;
    public static final double MAX_GANO = 4.0;

    private String ogrenciNo;
    private double gano;
    private int yksSiralamasi;
    private byte sinifDuzeyi; // primitive byte kullanimi
    private YabanciDil yabanciDil;
    private short dilPuani;   // primitive short kullanimi

    public Ogrenci(String ad, String soyad, String email, String ogrenciNo,
                   double gano, int yksSiralamasi, byte sinifDuzeyi,
                   YabanciDil yabanciDil, short dilPuani) {
        super(ad, soyad, email);
        setOgrenciNo(ogrenciNo);
        setGano(gano);
        setYksSiralamasi(yksSiralamasi);
        setSinifDuzeyi(sinifDuzeyi);
        setYabanciDil(yabanciDil);
        setDilPuani(dilPuani);
    }

    @Override
    public String rolGetir() {
        return "Ogrenci";
    }

    @Override
    public void ozetBilgiYazdir() {
        System.out.println(super.toString() + " | No: " + ogrenciNo +
                " | GANO: " + gano + " | Dil (" + yabanciDil + "): " + dilPuani);
    }

    // Dogal siralama: GANO yuksek olan one gecer
    @Override
    public int compareTo(Ogrenci diger) {
        return Double.compare(diger.gano, this.gano);
    }

    // HashSet / HashMap anahtari olarak kullanabilmek icin equals ve hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ogrenci)) return false;
        Ogrenci ogrenci = (Ogrenci) o;
        return Objects.equals(ogrenciNo, ogrenci.ogrenciNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ogrenciNo);
    }

    public String getOgrenciNo() { return ogrenciNo; }

    public void setOgrenciNo(String ogrenciNo) {
        if (ogrenciNo == null || ogrenciNo.trim().length() < 5) {
            throw new GecersizDegerException("Ogrenci numarasi en az 5 karakter olmalidir!");
        }
        this.ogrenciNo = ogrenciNo.trim();
    }

    public double getGano() { return gano; }

    public void setGano(double gano) {
        if (gano < MIN_GANO || gano > MAX_GANO) {
            throw new GecersizGanoException("GANO 0.00 ile 4.00 arasinda olmalidir! Girilen: " + gano);
        }
        this.gano = gano;
    }

    public int getYksSiralamasi() { return yksSiralamasi; }

    public void setYksSiralamasi(int yksSiralamasi) {
        if (yksSiralamasi <= 0) {
            throw new GecersizDegerException("YKS siralamasi pozitif olmalidir!");
        }
        this.yksSiralamasi = yksSiralamasi;
    }

    public byte getSinifDuzeyi() { return sinifDuzeyi; }

    public void setSinifDuzeyi(byte sinifDuzeyi) {
        if (sinifDuzeyi < 1 || sinifDuzeyi > 6) {
            throw new GecersizDegerException("Sinif duzeyi 1-6 arasinda olmalidir!");
        }
        this.sinifDuzeyi = sinifDuzeyi;
    }

    public YabanciDil getYabanciDil() { return yabanciDil; }

    public void setYabanciDil(YabanciDil yabanciDil) {
        if (yabanciDil == null) {
            throw new GecersizDegerException("Yabanci dil bos olamaz!");
        }
        this.yabanciDil = yabanciDil;
    }

    public short getDilPuani() { return dilPuani; }

    public void setDilPuani(short dilPuani) {
        if (dilPuani < 0 || dilPuani > 100) {
            throw new GecersizDegerException("Dil puani 0-100 arasinda olmalidir!");
        }
        this.dilPuani = dilPuani;
    }

    @Override
    public String toString() {
        return super.toString() + " | No: " + ogrenciNo + " | GANO: " + gano;
    }
}