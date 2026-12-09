package service;

import Util.Formatlayici;
import exception.BasvuruSuresiDoluException;
import exception.GecersizDegerException;
import model.Basvuru;
import model.ErasmusBasvurusu;
import model.Ogrenci;
import model.Universite;
import model.YatayGecisBasvurusu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Sistemdeki tum ogrenci, universite ve basvuru kayitlarini tek merkezden yoneten sinif.
// Singleton: programda bu siniftan yalnizca bir nesne olur, herkes ayni kayitlari gorur.
public class SistemYoneticisi {

    // ---------- Singleton ----------

    // Tek nesnenin tutuldugu static alan (ilk istendiginde olusturulur)
    private static SistemYoneticisi ornek;

    // ---------- static alanlar ve sabitler ----------

    // Anlasmali ulkeler (1 boyutlu dizi)
    public static final String[] ULKELER = {"Almanya", "Italya", "Ispanya", "Polonya", "Hollanda", "Turkiye"};

    // Islem gecmisinde tutulacak en fazla kayit sayisi
    public static final int MAKS_ISLEM_GECMISI = 20;

    // Program boyunca yapilan toplam islem sayisi (static sayac)
    private static int toplamIslemSayisi = 0;

    // Program ilk acildiginda sisteme yuklenecek universiteler
    private static final List<Universite> BASLANGIC_UNIVERSITELERI = new ArrayList<>();

    // static blok: sinif belleğe ilk yuklendiginde bir kez calisir ve baslangic tablosunu hazirlar
    static {
        BASLANGIC_UNIVERSITELERI.add(new Universite("TU Munich", ULKELER[0], true, 2, LocalDate.of(2027, 3, 1)));
        BASLANGIC_UNIVERSITELERI.add(new Universite("Politecnico di Milano", ULKELER[1], true, 2, LocalDate.of(2027, 3, 1)));
        BASLANGIC_UNIVERSITELERI.add(new Universite("Universidad de Granada", ULKELER[2], true, 1, LocalDate.of(2027, 3, 15)));
        BASLANGIC_UNIVERSITELERI.add(new Universite("Gazi Universitesi", ULKELER[5], false, 2, LocalDate.of(2027, 2, 1)));
        BASLANGIC_UNIVERSITELERI.add(new Universite("Hacettepe Universitesi", ULKELER[5], false, 1, LocalDate.of(2027, 2, 1)));
        // Son basvuru tarihi gecmis bir universite (sure kontrolunu denemek icin)
        BASLANGIC_UNIVERSITELERI.add(new Universite("Ankara Universitesi", ULKELER[5], false, 1, LocalDate.of(2026, 11, 1)));
    }

    // ---------- nesne alanlari (koleksiyonlar) ----------

    // Tum ogrenciler, eklenme sirasiyla (List arayuzu referans, ArrayList nesne)
    private final List<Ogrenci> ogrenciler = new ArrayList<>();

    // Ogrenci numarasindan ogrenciye hizli erisim; TreeMap anahtarlari sirali tutar
    private final Map<String, Ogrenci> noIleOgrenci = new TreeMap<>();

    // Universiteler; HashSet ayni universitenin iki kez eklenmesini Universite.equals ile engeller
    private final Set<Universite> universiteler = new HashSet<>();

    // Ic ice koleksiyon: universite adi -> o universiteye yapilan basvurular
    private final Map<String, List<Basvuru>> universiteBasvurulari = new HashMap<>();

    // Son islemler; LinkedList basa ekleme ve sondan silmede hizlidir
    private final LinkedList<String> islemGecmisi = new LinkedList<>();

    // private yapici: disaridan "new SistemYoneticisi()" yazilamaz, nesne sadece getInstance ile alinir
    private SistemYoneticisi() {
        for (Universite u : BASLANGIC_UNIVERSITELERI) {
            universiteEkle(u);
        }
    }

    // Tek nesneyi dondurur; yoksa ilk cagrida olusturur.
    // synchronized: iki thread ayni anda cagirirsa yanlislikla iki nesne olusmasin
    public static synchronized SistemYoneticisi getInstance() {
        if (ornek == null) {
            ornek = new SistemYoneticisi();
        }
        return ornek;
    }

    // ---------- ogrenci islemleri ----------

    // Yeni ogrenci ekler; ayni numarali ogrenci varsa eklemez ve false dondurur
    public boolean ogrenciEkle(Ogrenci ogrenci) {
        if (ogrenci == null) {
            throw new GecersizDegerException("Eklenecek ogrenci bos olamaz!");
        }
        if (noIleOgrenci.containsKey(ogrenci.getOgrenciNo())) {
            Formatlayici.uyariYazdir(ogrenci.getOgrenciNo() + " numarali ogrenci zaten kayitli.");
            return false;
        }
        ogrenciler.add(ogrenci);
        noIleOgrenci.put(ogrenci.getOgrenciNo(), ogrenci);
        islemKaydet("Ogrenci eklendi: " + ogrenci.tamAdGetir());
        return true;
    }

    // Ogrenciyi numarasiyla bulur; bulunamazsa GecersizDegerException firlatir
    public Ogrenci ogrenciBul(String ogrenciNo) {
        Ogrenci ogrenci = noIleOgrenci.get(ogrenciNo.trim());
        if (ogrenci == null) {
            throw new GecersizDegerException(ogrenciNo + " numarali ogrenci bulunamadi!");
        }
        return ogrenci;
    }

    // Ogrenciyi adiyla arar (buyuk/kucuk harf fark etmez); ilk eslesmede break ile durur
    public Ogrenci ogrenciAdIleBul(String ad) {
        Ogrenci bulunan = null;
        for (int i = 0; i < ogrenciler.size(); i++) {
            if (ogrenciler.get(i).getAd().equalsIgnoreCase(ad.trim())) {
                bulunan = ogrenciler.get(i);
                break;
            }
        }
        return bulunan;
    }

    // Ayni numarali eski ogrenci kaydini yenisiyle degistirir (guncelleme)
    public void ogrenciGuncelle(Ogrenci yeniKayit) {
        int sira = ogrenciler.indexOf(yeniKayit); // Ogrenci.equals numaraya bakar
        if (sira < 0) {
            throw new GecersizDegerException(yeniKayit.getOgrenciNo() + " numarali ogrenci bulunamadi!");
        }
        ogrenciler.set(sira, yeniKayit);
        noIleOgrenci.replace(yeniKayit.getOgrenciNo(), yeniKayit);
        islemKaydet("Ogrenci guncellendi: " + yeniKayit.tamAdGetir());
    }

    // Ogrenciyi ve tum basvurularini siler; ogrenci yoksa false dondurur.
    // synchronized: basvuru listelerine dokundugu icin thread'lerle cakismasin
    public synchronized boolean ogrenciSil(String ogrenciNo) {
        Ogrenci silinen = noIleOgrenci.remove(ogrenciNo.trim());
        if (silinen == null) {
            return false;
        }
        ogrenciler.remove(silinen);
        for (List<Basvuru> liste : universiteBasvurulari.values()) {
            // BONUS: lambda ifadesi ile kosula uyan elemanlari silme
            liste.removeIf(b -> b.getOgrenci().equals(silinen));
        }
        islemKaydet("Ogrenci silindi: " + silinen.tamAdGetir());
        return true;
    }

    // Ogrenci listesinin bir kopyasini dondurur (disaridan asil liste bozulmasin)
    public List<Ogrenci> ogrencileriGetir() {
        return new ArrayList<>(ogrenciler);
    }

    // ---------- universite islemleri ----------

    // Yeni universite (ilan) ekler; ayni ad + ulke zaten varsa eklemez
    public boolean universiteEkle(Universite universite) {
        if (!universiteler.add(universite)) {
            Formatlayici.uyariYazdir(universite.getAd() + " zaten kayitli.");
            return false;
        }
        universiteBasvurulari.putIfAbsent(universite.getAd(), new ArrayList<>());
        islemKaydet("Universite eklendi: " + universite.getAd());
        return true;
    }

    // Universiteyi adiyla bulur (buyuk/kucuk harf fark etmez); yoksa null dondurur
    public Universite universiteBul(String ad) {
        for (Universite u : universiteler) {
            if (u.getAd().equalsIgnoreCase(ad.trim())) {
                return u;
            }
        }
        return null;
    }

    // Universitelerin listesini dondurur
    public List<Universite> universiteleriGetir() {
        return new ArrayList<>(universiteler);
    }

    // ---------- basvuru islemleri ----------

    // Basvuruyu kontrol edip ilgili universitenin listesine ekler.
    // Son tarih gecmisse checked exception'i cagiran tarafa (menu) iletir (throws).
    public synchronized void basvuruEkle(Basvuru basvuru) throws BasvuruSuresiDoluException {
        Universite universite = universiteBul(basvuru.getHedefUniversite());
        if (universite == null) {
            throw new GecersizDegerException(basvuru.getHedefUniversite() + " sistemde kayitli degil!");
        }
        if (universite.basvuruSuresiDolduMu()) {
            throw new BasvuruSuresiDoluException(universite.getAd() + " icin son basvuru tarihi ("
                    + Formatlayici.tarihFormatla(universite.getSonBasvuruTarihi()) + ") gecti!");
        }
        // Erasmus yalnizca yurt disi, yatay gecis yalnizca yurt ici universitelere yapilir
        if (basvuru instanceof ErasmusBasvurusu && !universite.isYurtDisiMi()) {
            throw new GecersizDegerException("Erasmus basvurusu yalnizca yurt disi universitelere yapilir!");
        }
        if (basvuru instanceof YatayGecisBasvurusu && universite.isYurtDisiMi()) {
            throw new GecersizDegerException("Yatay gecis basvurusu yalnizca yurt ici universitelere yapilir!");
        }
        // Ayni ogrenci ayni turde ikinci kez basvuramaz
        for (Basvuru mevcut : tumBasvurular()) {
            boolean ayniOgrenci = mevcut.getOgrenci().equals(basvuru.getOgrenci());
            boolean ayniTur = mevcut.basvuruTuruGetir().equals(basvuru.basvuruTuruGetir());
            if (ayniOgrenci && ayniTur) {
                throw new GecersizDegerException(basvuru.getOgrenci().tamAdGetir()
                        + " zaten bir " + basvuru.basvuruTuruGetir() + " basvurusu yapmis!");
            }
        }
        universiteBasvurulari.get(universite.getAd()).add(basvuru);
        islemKaydet("Basvuru alindi: #" + basvuru.getBasvuruKodu() + " " + basvuru.basvuruTuruGetir());
    }

    // Tum universitelerdeki basvurulari tek bir listede toplar
    public synchronized List<Basvuru> tumBasvurular() {
        List<Basvuru> hepsi = new ArrayList<>();
        for (List<Basvuru> liste : universiteBasvurulari.values()) {
            hepsi.addAll(liste);
        }
        return hepsi;
    }

    // Bir universiteye yapilan basvurularin kopyasini dondurur
    public synchronized List<Basvuru> universiteBasvurulariniGetir(String universiteAdi) {
        List<Basvuru> liste = universiteBasvurulari.get(universiteAdi);
        return (liste == null) ? new ArrayList<>() : new ArrayList<>(liste);
    }

    // ---------- siralama (Comparator) ----------

    // 1. Comparator: anonim sinif ile, basvurulari puana gore buyukten kucuge siralar
    public static final Comparator<Basvuru> PUANA_GORE = new Comparator<Basvuru>() {
        @Override
        public int compare(Basvuru b1, Basvuru b2) {
            return Double.compare(b2.genelPuanHesapla(), b1.genelPuanHesapla());
        }
    };

    // 2. Comparator: static ic sinif ile, basvurulari tarihe gore eskiden yeniye siralar
    private static class TariheGoreKarsilastirici implements Comparator<Basvuru> {
        @Override
        public int compare(Basvuru b1, Basvuru b2) {
            return b1.getBasvuruTarihi().compareTo(b2.getBasvuruTarihi());
        }
    }

    public static final Comparator<Basvuru> TARIHE_GORE = new TariheGoreKarsilastirici();

    // Kullanicinin menuden sectigi olcute gore sirali basvuru listesi dondurur (1: puan, 2: tarih)
    public synchronized List<Basvuru> siraliBasvurular(int olcut) {
        List<Basvuru> liste = tumBasvurular();
        switch (olcut) {
            case 1:
                liste.sort(PUANA_GORE);
                break;
            case 2:
                Collections.sort(liste, TARIHE_GORE);
                break;
            default:
                throw new GecersizDegerException("Gecersiz siralama olcutu: " + olcut);
        }
        return liste;
    }

    // Ogrencileri Arda'nin Comparable tanimina (GANO, buyukten kucuge) gore siralar
    public List<Ogrenci> ganoyaGoreOgrenciler() {
        List<Ogrenci> liste = ogrencileriGetir();
        Collections.sort(liste);
        return liste;
    }

    // BONUS: Stream API ile GANO'su verilen sinirin uzerindeki ogrencileri filtreler
    public List<Ogrenci> ganoUstundekiler(double sinir) {
        return ogrenciler.stream()
                .filter(o -> o.getGano() >= sinir)
                .collect(Collectors.toList());
    }

    // ---------- rapor ve islem gecmisi ----------

    // Her universitenin basvuru sayisini ve kontenjanini yazdirir (Map'i entrySet ile dolasir)
    public synchronized void universiteRaporuYazdir() {
        Formatlayici.baslikYazdir("Universite Raporu");
        for (Map.Entry<String, List<Basvuru>> giris : universiteBasvurulari.entrySet()) {
            String ad = giris.getKey();
            int basvuruSayisi = giris.getValue().size();
            Universite u = universiteBul(ad);
            int kontenjan = (u != null) ? u.getKontenjan() : 0;
            System.out.println(ad + " -> " + basvuruSayisi + " basvuru / " + kontenjan + " kontenjan");
        }
    }

    // Yapilan islemi tarih-saatiyle gecmise ekler; liste dolunca en eskisini siler
    private void islemKaydet(String aciklama) {
        islemGecmisi.addFirst(Formatlayici.tarihSaatFormatla(LocalDateTime.now()) + " - " + aciklama);
        if (islemGecmisi.size() > MAKS_ISLEM_GECMISI) {
            islemGecmisi.removeLast();
        }
        toplamIslemSayisi++;
    }

    // Islem gecmisinin kopyasini dondurur (en yeni en ustte)
    public List<String> islemGecmisiniGetir() {
        return new ArrayList<>(islemGecmisi);
    }

    // Program boyunca yapilan toplam islem sayisini dondurur (static metot)
    public static int getToplamIslemSayisi() {
        return toplamIslemSayisi;
    }
}
