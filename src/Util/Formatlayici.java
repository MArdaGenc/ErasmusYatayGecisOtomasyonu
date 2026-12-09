package Util;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

    // Konsol ciktilarini renklendiren, tarih ve metin bicimlendiren yardimci (utility) sinif
    public class Formatlayici {

        // Renkli konsol icin ANSI renk kodlari (BONUS: renkli konsol ciktilari)
        public static final String SIFIRLA = "\u001B[0m";
        public static final String KIRMIZI = "\u001B[31m";
        public static final String YESIL = "\u001B[32m";
        public static final String SARI = "\u001B[33m";
        public static final String MAVI = "\u001B[34m";

        // Ekranda gosterilecek tarih bicimleri (gun.ay.yil)
        private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        private static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        // Basarili bir islemin mesajini yesil renkte yazdirir
        public static void basariYazdir(String mesaj) {
            System.out.println(YESIL + "[BASARILI] " + mesaj + SIFIRLA);
        }

        // Hata mesajini kirmizi renkte yazdirir
        public static void hataYazdir(String mesaj) {
            System.out.println(KIRMIZI + "[HATA] " + mesaj + SIFIRLA);
        }

        // Bilgi mesajini mavi renkte yazdirir
        public static void bilgiYazdir(String mesaj) {
            System.out.println(MAVI + "[BILGI] " + mesaj + SIFIRLA);
        }

        // Uyari mesajini sari renkte yazdirir
        public static void uyariYazdir(String mesaj) {
            System.out.println(SARI + "[UYARI] " + mesaj + SIFIRLA);
        }

        // Basligi buyuk harfle mavi renkte yazar, altina basligin uzunlugu kadar cizgi ceker
        public static void baslikYazdir(String baslik) {
            System.out.println(MAVI + baslik.toUpperCase() + SIFIRLA);
            System.out.println(cizgi(baslik.length()));
        }

        // Paket ici (default) erisim: yalnizca util paketindeki siniflar kullanir,
        // disaridan cagrilmasina gerek olmadigi icin public yapilmadi
        static String cizgi(int uzunluk) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < uzunluk; i++) {
                sb.append('-');
            }
            return sb.toString();
        }

        // LocalDate'i ekranda gosterilecek "gg.AA.yyyy" bicimine cevirir
        public static String tarihFormatla(LocalDate tarih) {
            if (tarih == null) {
                return "-";
            }
            return tarih.format(TARIH_FORMATI);
        }

        // LocalDateTime'i "gg.AA.yyyy SS:dd" bicimine cevirir
        public static String tarihSaatFormatla(LocalDateTime tarihSaat) {
            if (tarihSaat == null) {
                return "-";
            }
            return tarihSaat.format(TARIH_SAAT_FORMATI);
        }

        // Dosyadaki "yyyy-MM-dd" bicimindeki metni LocalDate'e cevirir (yuklerken kullanilir)
        public static LocalDate tarihOku(String metin) {
            return LocalDate.parse(metin.trim());
        }

        // Dosyaya yazilacak tek bir alan degerinden ayrac (;) ve satir sonu karakterlerini temizler.
        // Butun satira degil, her alana ayri ayri uygulanir; yoksa alanlari ayiran ; isaretleri de silinir.
        public static String alanTemizle(String metin) {
            if (metin == null) {
                return "";
            }
            return metin.trim().replace(";", ",").replace("\n", " ");
        }

        // Metnin ilk harfini buyuk, kalanini kucuk yapar (ornek: "aYSE" -> "Ayse")
        public static String basHarfBuyut(String metin) {
            if (metin == null || metin.trim().isEmpty()) {
                return "";
            }
            String temiz = metin.trim();
            return Character.toUpperCase(temiz.charAt(0)) + temiz.substring(1).toLowerCase();
        }
    }

