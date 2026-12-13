package app;

import util.Formatlayici;
import service.OtomatikKayitGorevi;
import service.SistemYoneticisi;
import service.SureKontrolThread;

import java.util.InputMismatchException;
import java.util.Scanner;

// Programi baslatan ana sinif: konsol menusunu gosterir ve secimlere gore ilgili islemi cagirir
public class Main {

    // Klavyeden girdi okumak icin tum sinifta ortak kullanilan Scanner
    private static final Scanner GIRDI = new Scanner(System.in);

    // Arka planda son basvuru tarihlerini kontrol eden thread
    private static SureKontrolThread sureKontrol;

    // Programin giris noktasi: secim 0 (cikis) olana kadar menuyu tekrar tekrar gosterir
    public static void main(String[] args) {
        Formatlayici.baslikYazdir("Erasmus ve Yatay Gecis Otomasyonu");
        SistemYoneticisi.getInstance().yukle(); // onceki kayitlari dosyadan okur

        // Sure kontrol thread'ini baslatir; menu calisirken arka planda calismaya devam eder
        sureKontrol = new SureKontrolThread();
        sureKontrol.start();

        int secim;
        do {
            menuyuYazdir();
            secim = sayiOku("Seciminiz: ", 0, 9);
            switch (secim) {
                case 1:
                    ogrenciEkle();
                    break;
                case 2:
                    koordinatorEkle();
                    break;
                case 3:
                    universiteIlaniEkle();
                    break;
                case 4:
                    erasmusBasvurusuYap();
                    break;
                case 5:
                    yatayGecisBasvurusuYap();
                    break;
                case 6:
                    basvurulariSirala();
                    break;
                case 7:
                    asilYedekListesiOlustur();
                    break;
                case 8:
                    ogrenciAraGuncelleSil();
                    break;
                case 9:
                    istatistikGoster();
                    break;
                case 0:
                    cikisYap();
                    break;
                default:
                    // sayiOku 0-9 disini kabul etmedigi icin normalde buraya dusulmez
                    Formatlayici.hataYazdir("Gecersiz secim!");
            }
        } while (secim != 0);
    }

    // Ana menunun 10 maddesini renkli olarak ekrana yazar
    private static void menuyuYazdir() {
        System.out.println();
        System.out.println(Formatlayici.MAVI + "========== ANA MENU ==========" + Formatlayici.SIFIRLA);
        System.out.println(" 1 - Ogrenci ekle");
        System.out.println(" 2 - Koordinator ekle");
        System.out.println(" 3 - Universite ilani ekle");
        System.out.println(" 4 - Erasmus basvurusu yap");
        System.out.println(" 5 - Yatay gecis basvurusu yap");
        System.out.println(" 6 - Basvurulari sirala");
        System.out.println(" 7 - Asil / yedek listesini olustur");
        System.out.println(" 8 - Ogrenci ara / guncelle / sil");
        System.out.println(" 9 - Istatistikler");
        System.out.println(Formatlayici.KIRMIZI + " 0 - Kaydet ve cik" + Formatlayici.SIFIRLA);
    }

    // guvenli girdi okuma

    // Kullanicidan min-max araliginda bir tam sayi ister.
    // Harf girilirse veya aralik disindaysa uyarir ve tekrar sorar; program asla cokmez.
    static int sayiOku(String mesaj, int min, int max) {
        while (true) {
            System.out.print(mesaj);
            try {
                int deger = GIRDI.nextInt();
                GIRDI.nextLine(); // satir sonunda kalan Enter'i temizler
                if (deger < min || deger > max) {
                    Formatlayici.uyariYazdir(min + " ile " + max + " arasinda bir sayi giriniz.");
                    continue;
                }
                return deger;
            } catch (InputMismatchException e) {
                GIRDI.nextLine(); // hatali girilen metni tampondan atar, yoksa sonsuz donguye girer
                Formatlayici.hataYazdir("Lutfen harf degil, sayi giriniz!");
            }
        }
    }

    // sayiOku'nun ondalikli sayi surumu (overloading: ayni ad, farkli parametre turleri).
    // Ornek: GANO icin sayiOku("GANO: ", 0.0, 4.0)
    static double sayiOku(String mesaj, double min, double max) {
        while (true) {
            System.out.print(mesaj);
            try {
                double deger = GIRDI.nextDouble();
                GIRDI.nextLine();
                if (deger < min || deger > max) {
                    Formatlayici.uyariYazdir(min + " ile " + max + " arasinda bir deger giriniz.");
                    continue;
                }
                return deger;
            } catch (InputMismatchException e) {
                GIRDI.nextLine();
                Formatlayici.hataYazdir("Lutfen gecerli bir sayi giriniz! (ornek: 3,25)");
            }
        }
    }

    // Kullanicidan bos olmayan bir metin ister; bos birakilirsa tekrar sorar
    static String metinOku(String mesaj) {
        String metin;
        do {
            System.out.print(mesaj);
            metin = GIRDI.nextLine().trim();
            if (metin.isEmpty()) {
                Formatlayici.uyariYazdir("Bu alan bos birakilamaz.");
            }
        } while (metin.isEmpty());
        return metin;
    }

    //  menu islemleri (sonraki adimlarda SistemYoneticisi'ne baglanacak)

    // 1: Yeni ogrenci kaydi alir
    private static void ogrenciEkle() {
        yakindaMesaji("Ogrenci ekleme");
    }

    // 2: Yeni koordinator kaydi alir
    private static void koordinatorEkle() {
        yakindaMesaji("Koordinator ekleme");
    }

    // 3: Kontenjan ve son tarihle yeni universite ilani ekler
    private static void universiteIlaniEkle() {
        yakindaMesaji("Universite ilani ekleme");
    }

    // 4: Ogrenci adina Erasmus basvurusu olusturur
    private static void erasmusBasvurusuYap() {
        yakindaMesaji("Erasmus basvurusu");
    }

    // 5: Ogrenci adina yatay gecis basvurusu olusturur
    private static void yatayGecisBasvurusuYap() {
        yakindaMesaji("Yatay gecis basvurusu");
    }

    // 6: Basvurulari kullanicinin sectigi olcute gore siralayip listeler
    private static void basvurulariSirala() {
        yakindaMesaji("Basvuru siralama");
    }

    // 7: Kontenjana gore asil / yedek / red listesini olusturur
    private static void asilYedekListesiOlustur() {
        yakindaMesaji("Asil / yedek listesi");
    }

    // 8: Ogrenciyi numarasiyla bulur; bilgisini gunceller veya siler
    private static void ogrenciAraGuncelleSil() {
        yakindaMesaji("Ogrenci arama / guncelleme / silme");
    }

    // 9: Basvuru istatistiklerini gosterir
    private static void istatistikGoster() {
        service.IstatistikRaporlayici.raporYazdir();
    }

    // 0: Arka plan thread'ini durdurur, kayitlari ayri bir thread'de dosyaya yazar ve programi kapatir
    private static void cikisYap() {
        sureKontrol.durdur(); // sleep() icindeki thread'i interrupt ile uyandirir

        Thread kayitThread = new Thread(new OtomatikKayitGorevi(), "OtomatikKayitThread");
        kayitThread.start();

        try {
            // join(): iki thread de bitene kadar ana thread burada bekler,
            // boylece kayit tamamlanmadan program kapanmaz
            sureKontrol.join();
            kayitThread.join();
        } catch (InterruptedException e) {
            Formatlayici.hataYazdir("Thread'ler beklenirken kesinti oldu: " + e.getMessage());
        }
        Formatlayici.basariYazdir("Programdan cikiliyor. Iyi gunler!");
    }

    // Henuz yazilmamis islemler icin ortak bilgi mesaji
    private static void yakindaMesaji(String islemAdi) {
        Formatlayici.uyariYazdir(islemAdi + " ozelligi yakinda eklenecek.");
    }
}
