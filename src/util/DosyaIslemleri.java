package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Verileri goreli dosya yollariyla .txt dosyalarina yazan ve okuyan yardimci (utility) sinif
public class DosyaIslemleri {

    // Verilerin tutuldugu klasor (proje kokune goreli)
    public static final String VERI_KLASORU = "veriler";

    // Platform bagimsiz goreli dosya yollari (File.separator Windows'ta \, Mac/Linux'ta / olur)
    public static final String OGRENCI_DOSYASI = dosyaYolu("ogrenciler.txt");
    public static final String KOORDINATOR_DOSYASI = dosyaYolu("koordinatorler.txt");
    public static final String UNIVERSITE_DOSYASI = dosyaYolu("universiteler.txt");
    public static final String BASVURU_DOSYASI = dosyaYolu("basvurular.txt");
    public static final String SONUC_DOSYASI = dosyaYolu("sonuclar.txt");

    // Verilen dosya adini veri klasoru icindeki goreli yola cevirir
    public static String dosyaYolu(String dosyaAdi) {
        return VERI_KLASORU + File.separator + dosyaAdi;
    }

    // Veri klasoru yoksa olusturur
    private static void klasorKontrol() {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }

    // Satirlari dosyaya yazar (FileWriter + BufferedWriter).
    // try-with-resources sayesinde yazici blok bitince otomatik kapanir.
    // Hata olursa throws ile cagiran tarafa (SistemYoneticisi) iletilir.
    public static void satirlariYaz(String dosyaYolu, List<String> satirlar) throws IOException {
        klasorKontrol();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosyaYolu))) {
            for (String satir : satirlar) {
                writer.write(satir);
                writer.newLine();
            }
        }
    }

    // Dosyadaki bos olmayan satirlari liste olarak dondurur (BufferedReader + FileReader).
    // Dosya henuz yoksa (ilk calistirma) bos liste dondurur.
    public static List<String> satirlariOku(String dosyaYolu) throws IOException {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            return satirlar;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    satirlar.add(satir);
                }
            }
        }
        return satirlar;
    }

    // Dosyadaki satir sayisini Scanner(File) ile sayar.
    // hasNextLine() kontrolu, satir kalmadiginda NoSuchElementException olusmasini onler.
    public static int satirSayisiBul(String dosyaYolu) {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            return 0;
        }
        int sayac = 0;
        try (Scanner scanner = new Scanner(dosya)) {
            while (scanner.hasNextLine()) {
                scanner.nextLine();
                sayac++;
            }
        } catch (IOException e) {
            Formatlayici.hataYazdir("Dosya okunurken hata olustu: " + e.getMessage());
        }
        return sayac;
    }
}