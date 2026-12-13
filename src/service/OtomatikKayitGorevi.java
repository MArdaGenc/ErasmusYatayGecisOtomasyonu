package service;

import util.Formatlayici;

// Tum kayitlari dosyalara yazan gorev; ana akisi bekletmeden ayri bir thread'de calistirilir.
// Thread olusturmanin 2. yolu: Runnable arayuzunu uygulamak (implements Runnable).
// Kullanimi: Thread t = new Thread(new OtomatikKayitGorevi()); t.start(); t.join();
public class OtomatikKayitGorevi implements Runnable {

    // Thread baslatilinca calisan metot: SistemYoneticisi uzerinden kayitlari dosyaya yazar
    @Override
    public void run() {
        String threadAdi = Thread.currentThread().getName();
        try {
            Formatlayici.bilgiYazdir("[" + threadAdi + "] Kayitlar dosyaya yaziliyor...");
            SistemYoneticisi.getInstance().kaydet(); // synchronized: ayni anda baska thread veriyi degistiremez
        } finally {
            // Kayit basarili da olsa hata da olsa bu satir calisir
            Formatlayici.bilgiYazdir("[" + threadAdi + "] Otomatik kayit gorevi bitti.");
        }
    }
}
