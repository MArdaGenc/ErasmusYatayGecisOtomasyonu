package service;

import util.DosyaIslemleri;
import util.Formatlayici;
import exception.BasvuruSuresiDoluException;
import exception.GecersizDegerException;
import exception.GecersizGanoException;
import exception.KontenjanDoluException;
import model.Basvuru;
import model.Koordinator;
import model.BasvuruDurumu;
import model.Degerlendirilebilir;
import model.ErasmusBasvurusu;
import model.Ogrenci;
import model.Universite;
import model.YabanciDil;
import model.YatayGecisBasvurusu;

import java.io.IOException;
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

    // Sistemdeki koordinatorler
    private final List<Koordinator> koordinatorler = new ArrayList<>();

    // Koordinatorlerin kaydedildigi dosya (DosyaIslemleri'ndeki diger dosyalarla ayni klasorde)
    private static final String KOORDINATOR_DOSYASI = DosyaIslemleri.dosyaYolu("koordinatorler.txt");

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

    // ---------- koordinator islemleri ----------

    // Yeni koordinator ekler; ayni e-postayla kayitli koordinator varsa eklemez
    public boolean koordinatorEkle(Koordinator koordinator) {
        for (Koordinator k : koordinatorler) {
            if (k.getEmail().equalsIgnoreCase(koordinator.getEmail())) {
                Formatlayici.uyariYazdir(koordinator.getEmail() + " e-postasiyla kayitli koordinator zaten var.");
                return false;
            }
        }
        koordinatorler.add(koordinator);
        islemKaydet("Koordinator eklendi: " + koordinator.tamAdGetir());
        return true;
    }

    // Koordinator listesinin kopyasini dondurur
    public List<Koordinator> koordinatorleriGetir() {
        return new ArrayList<>(koordinatorler);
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

    // ---------- dosyaya kaydetme ----------

    // Tum ogrenci, universite ve basvurulari veriler/ klasorundeki .txt dosyalarina yazar.
    // Basarili olursa true dondurur. finally blogu hata olsa da olmasa da calisir.
    public synchronized boolean kaydet() {
        List<String> ogrenciSatirlari = new ArrayList<>();
        for (Ogrenci o : ogrenciler) {
            ogrenciSatirlari.add(ogrenciSatiri(o));
        }
        List<String> universiteSatirlari = new ArrayList<>();
        for (Universite u : universiteler) {
            universiteSatirlari.add(universiteSatiri(u));
        }
        List<String> koordinatorSatirlari = new ArrayList<>();
        for (Koordinator k : koordinatorler) {
            koordinatorSatirlari.add(koordinatorSatiri(k));
        }
        List<String> basvuruSatirlari = new ArrayList<>();
        for (Basvuru b : tumBasvurular()) {
            basvuruSatirlari.add(basvuruSatiri(b));
        }
        try {
            DosyaIslemleri.satirlariYaz(DosyaIslemleri.OGRENCI_DOSYASI, ogrenciSatirlari);
            DosyaIslemleri.satirlariYaz(DosyaIslemleri.UNIVERSITE_DOSYASI, universiteSatirlari);
            DosyaIslemleri.satirlariYaz(DosyaIslemleri.BASVURU_DOSYASI, basvuruSatirlari);
            DosyaIslemleri.satirlariYaz(KOORDINATOR_DOSYASI, koordinatorSatirlari);
            Formatlayici.basariYazdir(ogrenciSatirlari.size() + " ogrenci, " + koordinatorSatirlari.size()
                    + " koordinator, " + universiteSatirlari.size()
                    + " universite ve " + basvuruSatirlari.size() + " basvuru kaydedildi.");
            return true;
        } catch (IOException e) {
            Formatlayici.hataYazdir("Kayit yapilamadi: " + e.getMessage());
            return false;
        } finally {
            islemKaydet("Kayit denemesi yapildi");
        }
    }

    // Ogrenciyi dosya satirina cevirir:
    // ogrenciNo;ad;soyad;email;gano;yksSiralamasi;sinifDuzeyi;yabanciDil;dilPuani
    private String ogrenciSatiri(Ogrenci o) {
        return Formatlayici.alanTemizle(o.getOgrenciNo()) + ";"
                + Formatlayici.alanTemizle(o.getAd()) + ";"
                + Formatlayici.alanTemizle(o.getSoyad()) + ";"
                + Formatlayici.alanTemizle(o.getEmail()) + ";"
                + o.getGano() + ";"
                + o.getYksSiralamasi() + ";"
                + o.getSinifDuzeyi() + ";"
                + o.getYabanciDil().name() + ";"
                + o.getDilPuani();
    }

    // Universiteyi dosya satirina cevirir: ad;ulke;yurtDisiMi;kontenjan;sonBasvuruTarihi
    private String universiteSatiri(Universite u) {
        return Formatlayici.alanTemizle(u.getAd()) + ";"
                + Formatlayici.alanTemizle(u.getUlke()) + ";"
                + u.isYurtDisiMi() + ";"
                + u.getKontenjan() + ";"
                + u.getSonBasvuruTarihi();
    }

    // Basvuruyu dosya satirina cevirir:
    // tur;ogrenciNo;universite;sonBasvuruTarihi;donemKodu;durum;ek alanlar
    // Ek alanlar basvurunun turune gore degisir; tur instanceof ile anlasilir ve
    // alt sinifin kendi metotlarina erisebilmek icin downcast yapilir.
    private String basvuruSatiri(Basvuru b) {
        String ortak = Formatlayici.alanTemizle(b.getOgrenci().getOgrenciNo()) + ";"
                + Formatlayici.alanTemizle(b.getHedefUniversite()) + ";"
                + b.getSonBasvuruTarihi() + ";"
                + b.getDonemKodu() + ";"
                + b.getDurum().name();
        if (b instanceof ErasmusBasvurusu) {
            ErasmusBasvurusu e = (ErasmusBasvurusu) b; // guvenli downcast
            return "ERASMUS;" + ortak + ";" + Formatlayici.alanTemizle(e.getHedefUlke()) + ";"
                    + e.getAylikHibeEuro() + ";" + e.isIlkKezMi();
        } else if (b instanceof YatayGecisBasvurusu) {
            YatayGecisBasvurusu y = (YatayGecisBasvurusu) b; // guvenli downcast
            return "YATAY;" + ortak + ";" + Formatlayici.alanTemizle(y.getHedefBolum()) + ";"
                    + y.getYksBarajSiralamasi();
        }
        return "DIGER;" + ortak;
    }

    // Koordinatoru dosya satirina cevirir: ad;soyad;email;bolum;unvan;ofisNo;yetkiliMi
    private String koordinatorSatiri(Koordinator k) {
        return Formatlayici.alanTemizle(k.getAd()) + ";"
                + Formatlayici.alanTemizle(k.getSoyad()) + ";"
                + Formatlayici.alanTemizle(k.getEmail()) + ";"
                + Formatlayici.alanTemizle(k.getBolum()) + ";"
                + Formatlayici.alanTemizle(k.getUnvan()) + ";"
                + Formatlayici.alanTemizle(k.getOfisNo()) + ";"
                + k.isYetkiliMi();
    }

    // koordinatorler.txt dosyasini okur; her satirdan bir Koordinator olusturur
    private int koordinatorleriYukle() throws IOException {
        int sayac = 0;
        for (String satir : DosyaIslemleri.satirlariOku(KOORDINATOR_DOSYASI)) {
            // -1: sondaki bos alanlar (ornegin bos ofis no) da diziye alinsin
            String[] p = satir.split(";", -1);
            if (p.length < 7) {
                Formatlayici.uyariYazdir("Eksik koordinator satiri atlandi: " + satir);
                continue;
            }
            try {
                koordinatorler.add(new Koordinator(p[0], p[1], p[2], p[3], p[4], p[5],
                        Boolean.parseBoolean(p[6])));
                sayac++;
            } catch (GecersizDegerException e) {
                Formatlayici.uyariYazdir("Koordinator satiri gecersiz, atlandi: " + e.getMessage());
            }
        }
        return sayac;
    }

    // ---------- dosyadan yukleme ----------

    // Program acilirken veriler/ klasorundeki dosyalari okuyup kayitlari olusturur.
    // Bozuk bir satir butun yuklemeyi durdurmaz: o satir atlanir (continue) ve devam edilir.
    // Yuklenen toplam kayit sayisini dondurur.
    public synchronized int yukle() {
        int toplam = 0;
        try {
            toplam += ogrencileriYukle();
            toplam += universiteleriYukle();
            toplam += basvurulariYukle();
            toplam += koordinatorleriYukle();
            Formatlayici.bilgiYazdir(toplam + " kayit dosyadan yuklendi.");
        } catch (IOException e) {
            Formatlayici.hataYazdir("Dosyalar okunamadi: " + e.getMessage());
        }
        return toplam;
    }

    // ogrenciler.txt dosyasini okur; her satirdan bir Ogrenci olusturur
    private int ogrencileriYukle() throws IOException {
        int sayac = 0;
        for (String satir : DosyaIslemleri.satirlariOku(DosyaIslemleri.OGRENCI_DOSYASI)) {
            String[] p = satir.split(";");
            if (p.length < 9) {
                Formatlayici.uyariYazdir("Eksik ogrenci satiri atlandi: " + satir);
                continue;
            }
            try {
                Ogrenci o = new Ogrenci(p[1], p[2], p[3], p[0],
                        Double.parseDouble(p[4]),   // wrapper: Double
                        Integer.parseInt(p[5]),     // wrapper: Integer
                        Byte.parseByte(p[6]),       // wrapper: Byte
                        YabanciDil.valueOf(p[7]),
                        Short.parseShort(p[8]));    // wrapper: Short
                if (!noIleOgrenci.containsKey(o.getOgrenciNo())) {
                    ogrenciler.add(o);
                    noIleOgrenci.put(o.getOgrenciNo(), o);
                    sayac++;
                }
            } catch (NumberFormatException e) {
                // coklu catch: once ozel, sonra genel hatalar
                Formatlayici.uyariYazdir("Sayi alani hatali, satir atlandi: " + satir);
            } catch (GecersizGanoException e) {
                Formatlayici.uyariYazdir("GANO gecersiz, satir atlandi: " + e.getMessage());
            } catch (Exception e) {
                Formatlayici.uyariYazdir("Ogrenci satiri okunamadi: " + e.getMessage());
            }
        }
        return sayac;
    }

    // universiteler.txt dosyasini okur; baslangicta zaten olan universiteleri tekrar eklemez
    private int universiteleriYukle() throws IOException {
        int sayac = 0;
        for (String satir : DosyaIslemleri.satirlariOku(DosyaIslemleri.UNIVERSITE_DOSYASI)) {
            String[] p = satir.split(";");
            if (p.length < 5) {
                Formatlayici.uyariYazdir("Eksik universite satiri atlandi: " + satir);
                continue;
            }
            try {
                Universite u = new Universite(p[0], p[1],
                        Boolean.parseBoolean(p[2]),   // wrapper: Boolean
                        Integer.parseInt(p[3]),
                        Formatlayici.tarihOku(p[4]));
                if (universiteler.add(u)) {           // HashSet: ayni universite tekrar eklenmez
                    universiteBasvurulari.putIfAbsent(u.getAd(), new ArrayList<>());
                    sayac++;
                }
            } catch (NumberFormatException e) {
                Formatlayici.uyariYazdir("Kontenjan hatali, satir atlandi: " + satir);
            } catch (Exception e) {
                Formatlayici.uyariYazdir("Universite satiri okunamadi: " + e.getMessage());
            }
        }
        return sayac;
    }

    // basvurular.txt dosyasini okur; turune gore Erasmus veya Yatay Gecis basvurusu olusturur.
    // Not: Basvuru'nun yapicisi son tarihi gecmis basvuruyu kabul etmedigi icin
    // suresi dolmus kayitlar yuklenemez ve basvuru kodlari her acilista yeniden verilir.
    private int basvurulariYukle() throws IOException {
        int sayac = 0;
        for (String satir : DosyaIslemleri.satirlariOku(DosyaIslemleri.BASVURU_DOSYASI)) {
            String[] p = satir.split(";");
            if (p.length < 8) {
                Formatlayici.uyariYazdir("Eksik basvuru satiri atlandi: " + satir);
                continue;
            }
            Ogrenci ogrenci = noIleOgrenci.get(p[1]);
            if (ogrenci == null) {
                Formatlayici.uyariYazdir("Basvurunun ogrencisi bulunamadi, satir atlandi: " + satir);
                continue;
            }
            try {
                LocalDate sonTarih = Formatlayici.tarihOku(p[3]);
                char donem = p[4].charAt(0);
                Basvuru b;
                if (p[0].equals("ERASMUS") && p.length >= 9) {
                    b = new ErasmusBasvurusu(ogrenci, p[2], sonTarih, donem, p[6],
                            Float.parseFloat(p[7]),        // wrapper: Float
                            Boolean.parseBoolean(p[8]));
                } else if (p[0].equals("YATAY")) {
                    b = new YatayGecisBasvurusu(ogrenci, p[2], sonTarih, donem, p[6],
                            Integer.parseInt(p[7]));
                } else {
                    Formatlayici.uyariYazdir("Bilinmeyen basvuru turu, satir atlandi: " + satir);
                    continue;
                }
                b.setDurum(BasvuruDurumu.valueOf(p[5]));
                universiteBasvurulari.computeIfAbsent(p[2], k -> new ArrayList<>()).add(b);
                sayac++;
            } catch (BasvuruSuresiDoluException e) {
                Formatlayici.uyariYazdir("Suresi dolmus basvuru yuklenmedi: " + e.getMessage());
            } catch (NumberFormatException e) {
                Formatlayici.uyariYazdir("Sayi alani hatali, satir atlandi: " + satir);
            } catch (Exception e) {
                Formatlayici.uyariYazdir("Basvuru satiri okunamadi: " + e.getMessage());
            }
        }
        return sayac;
    }

    // ---------- yerlestirme (asil / yedek / red) ----------

    // Tum universitelerin basvurularini degerlendirir:
    //  - Son tarihi gecmis universitede bekleyen basvuru -> REDDEDILDI
    //  - Barajı gecemeyen -> REDDEDILDI
    //  - Barajı gecenler puana gore siralanir; kontenjan kadari ONAYLANDI (asil), kalanlar YEDEK
    // Sonuclar sonuclar.txt dosyasina da yazilir.
    // Dondurdugu dizi: [0] asil sayisi, [1] yedek sayisi, [2] red sayisi
    public synchronized int[] yerlestir() {
        int[] sayilar = new int[3];
        for (Map.Entry<String, List<Basvuru>> giris : universiteBasvurulari.entrySet()) {
            Universite universite = universiteBul(giris.getKey());
            if (universite == null || giris.getValue().isEmpty()) {
                continue; // kayitli olmayan veya basvurusu olmayan universiteyi atla
            }
            universiteyiDegerlendir(universite, giris.getValue(), sayilar);
        }
        sonuclariDosyayaYaz();
        islemKaydet("Yerlestirme yapildi: " + sayilar[0] + " asil, " + sayilar[1] + " yedek, " + sayilar[2] + " red");
        return sayilar;
    }

    // Tek bir universitenin basvurularini degerlendirip durumlarini gunceller
    private void universiteyiDegerlendir(Universite universite, List<Basvuru> basvurular, int[] sayilar) {
        List<Basvuru> adaylar = new ArrayList<>();
        for (Basvuru b : basvurular) {
            // Son tarihi gecmis bir universitede hala bekleyen basvuru degerlendirmeye alinmaz
            if (universite.basvuruSuresiDolduMu() && b.getDurum() == BasvuruDurumu.BEKLEMEDE) {
                b.setDurum(BasvuruDurumu.REDDEDILDI);
                sayilar[2]++;
                continue;
            }
            // Baraj kontrolu Degerlendirilebilir arayuzunde; tur kontrolu yapip o arayuze ceviriyoruz
            if (!(b instanceof Degerlendirilebilir)) {
                continue;
            }
            Degerlendirilebilir degerlendirme = (Degerlendirilebilir) b;
            if (degerlendirme.barajiGectiMi()) {
                adaylar.add(b);
            } else {
                b.setDurum(BasvuruDurumu.REDDEDILDI);
                sayilar[2]++;
            }
        }

        // Barajı gecenleri puana gore buyukten kucuge sirala (anonim sinifla yazilan Comparator)
        adaylar.sort(PUANA_GORE);

        int verilenKontenjan = 0;
        for (Basvuru aday : adaylar) {
            try {
                kontenjanKontrolEt(universite, verilenKontenjan);
                aday.setDurum(BasvuruDurumu.ONAYLANDI);
                verilenKontenjan++;
                sayilar[0]++;
            } catch (KontenjanDoluException e) {
                // Kontenjan dolduysa aday yedek listesine alinir
                aday.setDurum(BasvuruDurumu.YEDEK);
                sayilar[1]++;
            }
        }
    }

    // Verilen kontenjan universitenin kontenjanina ulastiysa checked exception firlatir
    private void kontenjanKontrolEt(Universite universite, int verilenKontenjan) throws KontenjanDoluException {
        if (verilenKontenjan >= universite.getKontenjan()) {
            throw new KontenjanDoluException(universite.getAd() + " kontenjani ("
                    + universite.getKontenjan() + ") doldu.");
        }
    }

    // Her universite icin asil / yedek / red listesini okunabilir satirlar olarak hazirlar
    public synchronized List<String> sonucSatirlariOlustur() {
        List<String> satirlar = new ArrayList<>();
        BasvuruDurumu[] siralama = {BasvuruDurumu.ONAYLANDI, BasvuruDurumu.YEDEK,
                BasvuruDurumu.REDDEDILDI, BasvuruDurumu.BEKLEMEDE};
        for (Map.Entry<String, List<Basvuru>> giris : universiteBasvurulari.entrySet()) {
            if (giris.getValue().isEmpty()) {
                continue;
            }
            Universite u = universiteBul(giris.getKey());
            int kontenjan = (u != null) ? u.getKontenjan() : 0;
            satirlar.add("=== " + giris.getKey() + " (kontenjan: " + kontenjan + ") ===");

            List<Basvuru> sirali = new ArrayList<>(giris.getValue());
            sirali.sort(PUANA_GORE);
            for (BasvuruDurumu durum : siralama) {
                for (Basvuru b : sirali) {
                    if (b.getDurum() != durum) {
                        continue;
                    }
                    satirlar.add(String.format("  %-10s %-18s %-11s Puan: %.2f",
                            durum.name(), b.getOgrenci().tamAdGetir(), b.basvuruTuruGetir(),
                            b.genelPuanHesapla()));
                }
            }
        }
        return satirlar;
    }

    // Sonuc listesini sonuclar.txt dosyasina yazar
    private void sonuclariDosyayaYaz() {
        try {
            DosyaIslemleri.satirlariYaz(DosyaIslemleri.SONUC_DOSYASI, sonucSatirlariOlustur());
        } catch (IOException e) {
            Formatlayici.hataYazdir("Sonuclar dosyaya yazilamadi: " + e.getMessage());
        }
    }

    // ---------- arka plan sure kontrolu (SureKontrolThread kullanir) ----------

    // Son basvuru tarihi gecmis universitelerin BEKLEMEDE olan basvurularini REDDEDILDI yapar.
    // Kac basvurunun kapatildigini dondurur.
    // synchronized: Bu metot SureKontrolThread'den, basvuruEkle ve kaydet ise ana thread'den
    // (menuden) cagrilir. synchronized olmasaydi iki thread ayni listeyi ayni anda degistirebilir;
    // ornegin thread bir basvuruyu kapatirken menu ayni anda listeye yeni basvuru ekler,
    // liste tutarsiz kalir veya ConcurrentModificationException olusur (race condition).
    public synchronized int suresiGecenleriKapat() {
        int kapatilan = 0;
        for (Universite u : universiteler) {
            if (!u.basvuruSuresiDolduMu()) {
                continue; // suresi devam eden universiteyi atla
            }
            for (Basvuru b : universiteBasvurulari.getOrDefault(u.getAd(), new ArrayList<>())) {
                if (b.getDurum() == BasvuruDurumu.BEKLEMEDE) {
                    b.setDurum(BasvuruDurumu.REDDEDILDI);
                    kapatilan++;
                }
            }
        }
        if (kapatilan > 0) {
            islemKaydet("Suresi dolan " + kapatilan + " basvuru kapatildi");
        }
        return kapatilan;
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
