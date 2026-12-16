package service;

import model.Basvuru;
import model.BasvuruDurumu;
import model.Degerlendirilebilir;
import model.ErasmusBasvurusu;
import model.Ogrenci;
import model.SiralamaHesaplanabilir;
import model.Universite;
import model.YatayGecisBasvurusu;
import util.DosyaIslemleri;
import util.Formatlayici;

import java.util.ArrayList;
import java.util.List;

// Sistemdeki ogrenci, universite ve basvuru verilerinden ozet istatistik raporu ureten servis sinifi
public class IstatistikRaporlayici {

    public static final double BASARI_GANO_SINIRI = 3.00;
    public static final double YUKSEK_PUAN_SINIRI = 70.0;

    // Menu 9 secildiginde tum istatistik bolumlerini sirayla ekrana yazdirir
    public static void raporYazdir() {
        SistemYoneticisi yonetici = SistemYoneticisi.getInstance();
        List<Ogrenci> ogrenciler = yonetici.ogrencileriGetir();
        List<Universite> universiteler = yonetici.universiteleriGetir();
        List<Basvuru> basvurular = yonetici.tumBasvurular();

        Formatlayici.baslikYazdir("Sistem Istatistik Raporu");
        genelOzetYazdir(yonetici, ogrenciler, universiteler, basvurular);
        ulkeDagilimiYazdir(universiteler);
        basvuruMatrisiYazdir(basvurular);
        System.out.println();
        yonetici.universiteRaporuYazdir(); // Map.entrySet() ile universite basvuru/kontenjan ozeti
        ganoSiralamasiYazdir(yonetici);    // Comparable + Collections.sort ile GANO siralamasi
        basariliOgrencileriYazdir(yonetici, basvurular);
        dosyaDurumuYazdir();               // Scanner(File) + hasNextLine() ile dosya satir sayilari
    }

    // Genel kayit sayilarini ve ogrencilerin ortalama GANO degerini yazdirir
    private static void genelOzetYazdir(SistemYoneticisi yonetici,
                                        List<Ogrenci> ogrenciler,
                                        List<Universite> universiteler,
                                        List<Basvuru> basvurular) {
        List<Double> ganoListesi = new ArrayList<>();
        for (Ogrenci o : ogrenciler) {
            ganoListesi.add(o.getGano());
        }

        // Wildcard (? extends Number) metot kullanimi
        double ortalamaGano = BasvuruDeposu.ortalamaHesapla(ganoListesi);

        System.out.println("Toplam Ogrenci    : " + ogrenciler.size());
        System.out.println("Toplam Koordinator: " + yonetici.koordinatorleriGetir().size());
        System.out.println("Toplam Universite : " + universiteler.size());
        System.out.println("Toplam Basvuru    : " + basvurular.size());
        System.out.printf("Ortalama GANO     : %.2f%n", ortalamaGano);
    }

    // SistemYoneticisi.ULKELER tek boyutlu dizisini donguyle dolasarak ulke bazli universite sayisini yazdirir
    private static void ulkeDagilimiYazdir(List<Universite> universiteler) {
        System.out.println("\n--- Anlasmali Ulke Dagilimi (1D Dizi) ---");
        String[] ulkeler = SistemYoneticisi.ULKELER;

        for (int i = 0; i < ulkeler.length; i++) {
            int uniSayisi = 0;
            for (Universite u : universiteler) {
                if (u.getUlke().equalsIgnoreCase(ulkeler[i])) {
                    uniSayisi++;
                }
            }
            System.out.print("  " + ulkeler[i] + ": " + uniSayisi + " uni");

            // % (mod) operatoru ile her 3 ulkede bir alt satira gecilir
            if ((i + 1) % 3 == 0 || i == ulkeler.length - 1) {
                System.out.println();
            } else {
                System.out.print("  |");
            }
        }
    }

    // Basvurulari 2 boyutlu diziye yerlestirir, Generic depo ve interface referanslariyla puan ozetini cikarir
    private static void basvuruMatrisiYazdir(List<Basvuru> basvurular) {
        BasvuruDurumu[] durumlar = BasvuruDurumu.values();
        String[] turAdlari = {"Erasmus    ", "Yatay Gecis"};

        // 2 boyutlu dizi: [0: Erasmus, 1: Yatay Gecis][sutun: BasvuruDurumu]
        int[][] matris = new int[2][durumlar.length];

        // Sinirli Generic sinif kullanimi (BasvuruDeposu<T extends Basvuru>)
        BasvuruDeposu<ErasmusBasvurusu> erasmusDeposu = new BasvuruDeposu<>();
        BasvuruDeposu<YatayGecisBasvurusu> yatayDeposu = new BasvuruDeposu<>();
        List<Double> puanlar = new ArrayList<>();
        int barajGecen = 0;

        for (Basvuru b : basvurular) {
            int sutun = b.getDurum().ordinal();

            if (b instanceof ErasmusBasvurusu) {
                erasmusDeposu.ekle((ErasmusBasvurusu) b);
                matris[0][sutun]++;
            } else if (b instanceof YatayGecisBasvurusu) {
                yatayDeposu.ekle((YatayGecisBasvurusu) b);
                matris[1][sutun]++;
            }

            // Interface turunden referans kullanimi
            if (b instanceof Degerlendirilebilir) {
                Degerlendirilebilir deg = (Degerlendirilebilir) b;
                if (deg.barajiGectiMi()) {
                    barajGecen++;
                }
            }
            if (b instanceof SiralamaHesaplanabilir) {
                SiralamaHesaplanabilir sir = (SiralamaHesaplanabilir) b;
                puanlar.add(sir.yerlestirmePuaniHesapla());
            }
        }

        // Ic ice for dongusuyle 2 boyutlu diziyi tablo olarak yazdirma
        System.out.println("\n--- Basvuru Turu x Durum Tablosu (2D Dizi) ---");
        System.out.print("Tur         | ");
        for (BasvuruDurumu d : durumlar) {
            System.out.printf("%-11s ", d.name());
        }
        System.out.println("| Toplam");

        for (int i = 0; i < matris.length; i++) {
            int satirToplami = 0;
            System.out.print(turAdlari[i] + " | ");
            for (int j = 0; j < matris[i].length; j++) {
                System.out.printf("%-11d ", matris[i][j]);
                satirToplami += matris[i][j];
            }
            System.out.println("| " + satirToplami);
        }

        // Wildcard ortalama, explicit/implicit tip donusumu ve kosullu islec (?:)
        double ortalamaPuan = BasvuruDeposu.ortalamaHesapla(puanlar);
        int tamOrtalamaPuan = (int) ortalamaPuan;  // Explicit tip donusumu (double -> int)

        double barajGecenDouble = barajGecen;      // Implicit tip donusumu (int -> double)
        double barajOrani = basvurular.isEmpty() ? 0.0 : (barajGecenDouble / basvurular.size()) * 100.0;
        String seviye = (ortalamaPuan >= YUKSEK_PUAN_SINIRI) ? "Yuksek" : "Normal";

        System.out.println("\nErasmus Basvuru Sayisi    : " + erasmusDeposu.boyut());
        System.out.println("Yatay Gecis Basvuru Sayisi: " + yatayDeposu.boyut());
        System.out.printf("Ortalama Yerlestirme Puani: %.2f (Tam kisim: %d - Seviye: %s)%n",
                ortalamaPuan, tamOrtalamaPuan, seviye);
        System.out.printf("Baraji Gecen Basvuru      : %d / %d (%%%.1f)%n",
                barajGecen, basvurular.size(), barajOrani);
    }

    // Ogrencileri Comparable (compareTo) dogal siralamasina gore GANO yuksekten dusuge yazdirir
    private static void ganoSiralamasiYazdir(SistemYoneticisi yonetici) {
        List<Ogrenci> siraliOgrenciler = yonetici.ganoyaGoreOgrenciler();
        if (siraliOgrenciler.isEmpty()) {
            return;
        }
        System.out.println("\n--- GANO Siralamasi (Comparable) ---");
        for (int i = 0; i < siraliOgrenciler.size(); i++) {
            Ogrenci o = siraliOgrenciler.get(i);
            // Method overloading kullanimi: tamAdGetir(true) buyuk harfle dondurur
            System.out.printf("  %d. %s (No: %s) - GANO: %.2f%n",
                    (i + 1), o.tamAdGetir(true), o.getOgrenciNo(), o.getGano());
        }
    }

    // Stream API ile GANO sinirini gecen ogrencileri ve son islem gecmisini listeler
    private static void basariliOgrencileriYazdir(SistemYoneticisi yonetici, List<Basvuru> basvurular) {
        List<Ogrenci> onurOgrencileri = yonetici.ganoUstundekiler(BASARI_GANO_SINIRI);
        System.out.println();

        if (onurOgrencileri.isEmpty()) {
            Formatlayici.uyariYazdir("GANO >= " + BASARI_GANO_SINIRI + " olan kayitli ogrenci yok.");
        } else {
            // Generic metot (overloaded surumu) kullanimi
            BasvuruDeposu.listeYazdir(onurOgrencileri, "GANO >= " + BASARI_GANO_SINIRI + " Ogrenciler");

            int basvuranSayisi = 0;
            for (Basvuru b : basvurular) {
                if (BasvuruDeposu.iceriyorMu(onurOgrencileri, b.getOgrenci())) {
                    basvuranSayisi++;
                }
            }
            System.out.println("Bu gruptan basvuru yapan sayisi: " + basvuranSayisi);
        }

        List<String> gecmis = yonetici.islemGecmisiniGetir();
        if (!gecmis.isEmpty()) {
            System.out.println("\n--- Son Islemler (Toplam Islem: " + SistemYoneticisi.getToplamIslemSayisi() + ") ---");
            int gosterilecek = Math.min(5, gecmis.size());
            for (int i = 0; i < gosterilecek; i++) {
                System.out.println("  " + (i + 1) + ". " + gecmis.get(i));
            }
        }
    }

    // Kayit dosyalarindaki mevcut satir sayilarini Scanner(File) kullanan yardimci metotla yazdirir
    private static void dosyaDurumuYazdir() {
        System.out.println("\n--- Kayit Dosyalari Satir Sayilari ---");
        System.out.println("ogrenciler.txt    : " + DosyaIslemleri.satirSayisiBul(DosyaIslemleri.OGRENCI_DOSYASI) + " satir");
        System.out.println("koordinatorler.txt: " + DosyaIslemleri.satirSayisiBul(DosyaIslemleri.KOORDINATOR_DOSYASI) + " satir");
        System.out.println("universiteler.txt : " + DosyaIslemleri.satirSayisiBul(DosyaIslemleri.UNIVERSITE_DOSYASI) + " satir");
        System.out.println("basvurular.txt    : " + DosyaIslemleri.satirSayisiBul(DosyaIslemleri.BASVURU_DOSYASI) + " satir");
        System.out.println("sonuclar.txt      : " + DosyaIslemleri.satirSayisiBul(DosyaIslemleri.SONUC_DOSYASI) + " satir");
    }
}