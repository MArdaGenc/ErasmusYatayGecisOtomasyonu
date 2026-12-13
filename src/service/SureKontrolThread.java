package service;

import util.Formatlayici;

// Arka planda belirli araliklarla calisip son basvuru tarihi gecmis universitelerin
// bekleyen basvurularini otomatik olarak kapatan thread.
// Thread olusturmanin 1. yolu: Thread sinifini kalitmak (extends Thread).
public class SureKontrolThread extends Thread {

    // Iki kontrol arasinda beklenecek varsayilan sure (milisaniye): 30 saniye
    public static final long VARSAYILAN_BEKLEME_MS = 30000;

    // Bu thread'in iki kontrol arasinda bekleyecegi sure (yapicida bir kez verilir)
    private final long beklemeSuresiMs;

    // Kontrol araligini alan yapici
    public SureKontrolThread(long beklemeSuresiMs) {
        super("SureKontrolThread"); // thread'e ad verir (hata ayiklamada gorunur)
        this.beklemeSuresiMs = beklemeSuresiMs;
        // Daemon thread: ana program kapanirsa bu thread de onu bekletmeden kapanir
        setDaemon(true);
    }

    // Varsayilan aralikla (30 sn) calisan yapici (constructor overloading + this(...))
    public SureKontrolThread() {
        this(VARSAYILAN_BEKLEME_MS);
    }

    // start() cagrilinca ayri bir thread olarak calisan metot.
    // Durdurulana (interrupt) kadar: kontrol et -> bekle -> kontrol et ...
    @Override
    public void run() {
        while (!isInterrupted()) {
            int kapatilan = SistemYoneticisi.getInstance().suresiGecenleriKapat();
            if (kapatilan > 0) {
                Formatlayici.uyariYazdir("[Sure Kontrolu] Son tarihi gecmis " + kapatilan
                        + " basvuru otomatik olarak reddedildi.");
            }
            try {
                Thread.sleep(beklemeSuresiMs);
            } catch (InterruptedException e) {
                // Bekleme sirasinda durdurulduk: donguden cikip thread'i bitiriyoruz
                break;
            }
        }
    }

    // Thread'i durdurur: sleep() icinde bekliyorsa InterruptedException ile hemen uyanir
    public void durdur() {
        interrupt();
    }
}
