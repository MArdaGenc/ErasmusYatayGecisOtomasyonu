package app;

import util.Formatlayici;
import service.OtomatikKayitGorevi;
import service.SistemYoneticisi;
import service.SureKontrolThread;
import exception.BasvuruSuresiDoluException;
import exception.GecersizDegerException;
import exception.GecersizGanoException;
import model.Basvuru;
import model.ErasmusBasvurusu;
import model.Koordinator;
import model.Ogrenci;
import model.Universite;
import model.YabanciDil;
import model.YatayGecisBasvurusu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

// Programi baslatan ana sinif: konsol menusunu gosterir ve secimlere gore ilgili islemi cagirir
public class Main {

    // Klavyeden girdi okumak icin tum sinifta ortak kullanilan Scanner
    private static final Scanner GIRDI = new Scanner(System.in);

    // Arka planda son basvuru tarihlerini kontrol eden thread
    private static SureKontrolThread sureKontrol;

    // Yatay gecis icin kabul edilen en buyuk YKS siralamasi
    private static final int YKS_BARAJ_SIRALAMASI = 39000;

    // Kullanicidan tarih alirken beklenen bicim (gun.ay.yil)
    private static final DateTimeFormatter GIRIS_TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy");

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
    // Hem nokta (3.25) hem virgul (3,25) kabul eder.
    static double sayiOku(String mesaj, double min, double max) {
        while (true) {
            System.out.print(mesaj);
            String satir = GIRDI.nextLine().trim().replace(',', '.');
            try {
                double deger = Double.parseDouble(satir);
                if (deger < min || deger > max) {
                    Formatlayici.uyariYazdir(min + " ile " + max + " arasinda bir deger giriniz.");
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                Formatlayici.hataYazdir("Lutfen gecerli bir sayi giriniz! (ornek: 3.25 veya 3,25)");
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

    // Evet/hayir sorusu sorar; "e" veya "evet" ile baslayan cevap true dondurur
    static boolean evetMi(String mesaj) {
        String cevap = metinOku(mesaj + " (e/h): ").toLowerCase();
        return cevap.startsWith("e");
    }

    // Kullanicidan gg.aa.yyyy biciminde tarih ister; hatali girilirse tekrar sorar
    static LocalDate tarihOku(String mesaj) {
        while (true) {
            String metin = metinOku(mesaj + " (gg.aa.yyyy): ");
            try {
                return LocalDate.parse(metin, GIRIS_TARIH_BICIMI);
            } catch (DateTimeParseException e) {
                Formatlayici.hataYazdir("Tarih bicimi hatali! Ornek: 01.03.2027");
            }
        }
    }

    // Donem kodunu ister: yalnizca G (Guz) veya B (Bahar) kabul edilir
    static char donemOku() {
        while (true) {
            char kod = Character.toUpperCase(metinOku("Donem (G: Guz, B: Bahar): ").charAt(0));
            if (kod == 'G' || kod == 'B') {
                return kod;
            }
            Formatlayici.uyariYazdir("Sadece G veya B giriniz.");
        }
    }

    // Yurt disi (Erasmus) veya yurt ici (yatay gecis) universiteleri numarali listeler ve birini sectirir.
    // Uygun universite yoksa null dondurur.
    static Universite universiteSec(boolean yurtDisi) {
        List<Universite> uygunlar = new ArrayList<>();
        for (Universite u : SistemYoneticisi.getInstance().universiteleriGetir()) {
            if (u.isYurtDisiMi() == yurtDisi) {
                uygunlar.add(u);
            }
        }
        if (uygunlar.isEmpty()) {
            Formatlayici.uyariYazdir("Uygun universite yok. Once menu 3 ile ilan ekleyin.");
            return null;
        }
        for (int i = 0; i < uygunlar.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + uygunlar.get(i));
        }
        int secim = sayiOku("Universite numarasi: ", 1, uygunlar.size());
        return uygunlar.get(secim - 1);
    }

    // menu islemleri

    // 1: Yeni ogrenci kaydi alir
    private static void ogrenciEkle() {
        Formatlayici.baslikYazdir("Yeni Ogrenci");
        String ogrenciNo = metinOku("Ogrenci no: ");
        String ad = Formatlayici.basHarfBuyut(metinOku("Ad: "));
        String soyad = Formatlayici.basHarfBuyut(metinOku("Soyad: "));
        String email = metinOku("E-posta: ");
        double gano = sayiOku("GANO (0-4): ", 0.0, 4.0);
        int yksSiralamasi = sayiOku("YKS siralamasi: ", 1, 3000000);
        byte sinif = (byte) sayiOku("Sinif (1-6): ", 1, 6);          // explicit donusum int -> byte

        YabanciDil[] diller = YabanciDil.values();
        for (int i = 0; i < diller.length; i++) {
            System.out.println("  " + (i + 1) + " - " + diller[i]);
        }
        YabanciDil dil = diller[sayiOku("Yabanci dil: ", 1, diller.length) - 1];
        short dilPuani = (short) sayiOku("Dil puani (0-100): ", 0, 100); // explicit donusum int -> short

        try {
            Ogrenci ogrenci = new Ogrenci(ad, soyad, email, ogrenciNo, gano, yksSiralamasi, sinif, dil, dilPuani);
            if (SistemYoneticisi.getInstance().ogrenciEkle(ogrenci)) {
                Formatlayici.basariYazdir(ogrenci.tamAdGetir() + " eklendi.");
            }
        } catch (GecersizGanoException e) {
            Formatlayici.hataYazdir(e.getMessage());
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Ogrenci eklenemedi: " + e.getMessage());
        }
    }

    // 2: Yeni koordinator kaydi alir
    private static void koordinatorEkle() {
        Formatlayici.baslikYazdir("Yeni Koordinator");
        String ad = Formatlayici.basHarfBuyut(metinOku("Ad: "));
        String soyad = Formatlayici.basHarfBuyut(metinOku("Soyad: "));
        String email = metinOku("E-posta: ");
        String bolum = metinOku("Bolum: ");
        String unvan = metinOku("Unvan (ornek: Dr. Ogr. Uyesi): ");
        String ofisNo = metinOku("Ofis no: ");
        boolean yetkili = evetMi("Basvurulari onaylama yetkisi var mi?");
        try {
            Koordinator koordinator = new Koordinator(ad, soyad, email, bolum, unvan, ofisNo, yetkili);
            if (SistemYoneticisi.getInstance().koordinatorEkle(koordinator)) {
                Formatlayici.basariYazdir(koordinator.tamAdGetir() + " koordinator olarak eklendi.");
            }
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Koordinator eklenemedi: " + e.getMessage());
        }
    }

    // 3: Kontenjan ve son tarihle yeni universite ilani ekler
    private static void universiteIlaniEkle() {
        Formatlayici.baslikYazdir("Yeni Universite Ilani");
        String ad = metinOku("Universite adi: ");
        String ulke = Formatlayici.basHarfBuyut(metinOku("Ulke: "));
        boolean yurtDisi = !(ulke.equalsIgnoreCase("Turkiye") || ulke.equalsIgnoreCase("Türkiye"));
        int kontenjan = sayiOku("Kontenjan: ", 1, 500);
        LocalDate sonTarih = tarihOku("Son basvuru tarihi");
        if (sonTarih.isBefore(LocalDate.now())) {
            Formatlayici.uyariYazdir("Bu tarih gecmiste; bu ilana basvuru yapilamayacak.");
        }
        try {
            Universite universite = new Universite(ad, ulke, yurtDisi, kontenjan, sonTarih);
            if (SistemYoneticisi.getInstance().universiteEkle(universite)) {
                Formatlayici.basariYazdir(universite.getAd() + " eklendi ("
                        + (yurtDisi ? "Erasmus" : "Yatay gecis") + " ilani).");
            }
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Ilan eklenemedi: " + e.getMessage());
        }
    }

    // 4: Ogrenci adina Erasmus basvurusu olusturur
    private static void erasmusBasvurusuYap() {
        Formatlayici.baslikYazdir("Erasmus Basvurusu");
        try {
            Ogrenci ogrenci = SistemYoneticisi.getInstance().ogrenciBul(metinOku("Ogrenci no: "));
            Universite universite = universiteSec(true);
            if (universite == null) {
                return;
            }
            char donem = donemOku();
            float hibe = (float) sayiOku("Aylik hibe (EUR): ", 0.0, 5000.0);
            boolean ilkKez = evetMi("Erasmus'tan ilk kez mi yararlaniyor?");

            Basvuru basvuru = new ErasmusBasvurusu(ogrenci, universite.getAd(),
                    universite.getSonBasvuruTarihi(), donem, universite.getUlke(), hibe, ilkKez);
            SistemYoneticisi.getInstance().basvuruEkle(basvuru);
            Formatlayici.basariYazdir("Basvuru alindi: " + basvuru);
        } catch (BasvuruSuresiDoluException e) {
            Formatlayici.hataYazdir(e.getMessage());
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Basvuru yapilamadi: " + e.getMessage());
        } catch (Exception e) {
            Formatlayici.hataYazdir("Beklenmeyen hata: " + e.getMessage());
        }
    }

    // 5: Ogrenci adina yatay gecis basvurusu olusturur
    private static void yatayGecisBasvurusuYap() {
        Formatlayici.baslikYazdir("Yatay Gecis Basvurusu");
        try {
            Ogrenci ogrenci = SistemYoneticisi.getInstance().ogrenciBul(metinOku("Ogrenci no: "));
            Universite universite = universiteSec(false);
            if (universite == null) {
                return;
            }
            char donem = donemOku();
            String hedefBolum = metinOku("Hedef bolum: ");

            Basvuru basvuru = new YatayGecisBasvurusu(ogrenci, universite.getAd(),
                    universite.getSonBasvuruTarihi(), donem, hedefBolum, YKS_BARAJ_SIRALAMASI);
            SistemYoneticisi.getInstance().basvuruEkle(basvuru);
            Formatlayici.basariYazdir("Basvuru alindi: " + basvuru);
        } catch (BasvuruSuresiDoluException e) {
            Formatlayici.hataYazdir(e.getMessage());
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Basvuru yapilamadi: " + e.getMessage());
        } catch (Exception e) {
            Formatlayici.hataYazdir("Beklenmeyen hata: " + e.getMessage());
        }
    }

    // 6: Basvurulari kullanicinin sectigi olcute gore siralayip listeler
    private static void basvurulariSirala() {
        System.out.println("Siralama olcutu: 1 - Puana gore   2 - Basvuru tarihine gore");
        int olcut = sayiOku("Seciminiz: ", 1, 2);
        List<Basvuru> liste = SistemYoneticisi.getInstance().siraliBasvurular(olcut);
        if (liste.isEmpty()) {
            Formatlayici.uyariYazdir("Henuz hic basvuru yok.");
            return;
        }
        Formatlayici.baslikYazdir(olcut == 1 ? "Basvurular (puana gore)" : "Basvurular (tarihe gore)");
        int sira = 1;
        for (Basvuru b : liste) {
            System.out.println(sira + ". " + b);
            sira++;
        }
    }

    // 7: Kontenjana gore asil / yedek / red listesini olusturur, ekrana ve sonuclar.txt'ye yazar
    private static void asilYedekListesiOlustur() {
        int[] sayilar = SistemYoneticisi.getInstance().yerlestir();
        Formatlayici.baslikYazdir("Yerlestirme Sonuclari");
        for (String satir : SistemYoneticisi.getInstance().sonucSatirlariOlustur()) {
            // Durumu renkli gostermek icin satirin icerigine bakilir
            if (satir.contains("ONAYLANDI")) {
                System.out.println(Formatlayici.YESIL + satir + Formatlayici.SIFIRLA);
            } else if (satir.contains("YEDEK")) {
                System.out.println(Formatlayici.SARI + satir + Formatlayici.SIFIRLA);
            } else if (satir.contains("REDDEDILDI")) {
                System.out.println(Formatlayici.KIRMIZI + satir + Formatlayici.SIFIRLA);
            } else {
                System.out.println(satir);
            }
        }
        Formatlayici.basariYazdir(sayilar[0] + " asil, " + sayilar[1] + " yedek, " + sayilar[2]
                + " red. Liste veriler/sonuclar.txt dosyasina kaydedildi.");
    }

    // 8: Ogrenciyi numarasiyla bulur; bilgisini gunceller veya siler
    private static void ogrenciAraGuncelleSil() {
        Formatlayici.baslikYazdir("Ogrenci Ara / Guncelle / Sil");
        Ogrenci ogrenci;
        try {
            ogrenci = SistemYoneticisi.getInstance().ogrenciBul(metinOku("Ogrenci no: "));
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir(e.getMessage());
            return;
        }
        ogrenci.ozetBilgiYazdir();

        System.out.println("  1 - GANO guncelle");
        System.out.println("  2 - Dil puani guncelle");
        System.out.println("  3 - Ogrenciyi sil");
        System.out.println("  0 - Geri don");
        int secim = sayiOku("Seciminiz: ", 0, 3);
        try {
            switch (secim) {
                case 1:
                    ogrenci.setGano(sayiOku("Yeni GANO (0-4): ", 0.0, 4.0));
                    SistemYoneticisi.getInstance().ogrenciGuncelle(ogrenci);
                    Formatlayici.basariYazdir("GANO guncellendi.");
                    break;
                case 2:
                    ogrenci.setDilPuani((short) sayiOku("Yeni dil puani (0-100): ", 0, 100));
                    SistemYoneticisi.getInstance().ogrenciGuncelle(ogrenci);
                    Formatlayici.basariYazdir("Dil puani guncellendi.");
                    break;
                case 3:
                    if (evetMi(ogrenci.tamAdGetir() + " ve tum basvurulari silinsin mi?")) {
                        SistemYoneticisi.getInstance().ogrenciSil(ogrenci.getOgrenciNo());
                        Formatlayici.basariYazdir("Ogrenci silindi.");
                    }
                    break;
                default:
                    break; // 0: geri don
            }
        } catch (GecersizGanoException e) {
            Formatlayici.hataYazdir(e.getMessage());
        } catch (GecersizDegerException e) {
            Formatlayici.hataYazdir("Guncellenemedi: " + e.getMessage());
        }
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

}