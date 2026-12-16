import exception.BasvuruSuresiDoluException;
import exception.GecersizDegerException;
import exception.GecersizGanoException;
import model.*;
import org.junit.jupiter.api.Test;
import service.BasvuruDeposu;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Model, exception ve generic depo kurallarini dogrulayan JUnit 5 birim testleri (Bonus)
public class ModelTest {

    @Test
    public void testErasmusPuanVeBarajHesabi() throws BasvuruSuresiDoluException {
        // GANO: 3.20 (100'luk sistemde 80), Dil: 80 -> Puan: (80*0.5) + (80*0.5) = 80.0
        Ogrenci ogr = new Ogrenci("Arda", "Genc", "arda@gazi.edu.tr", "25181616040",
                3.20, 35000, (byte) 2, YabanciDil.INGILIZCE, (short) 80);
        ErasmusBasvurusu basvuru = new ErasmusBasvurusu(
                ogr, "TU Berlin", LocalDate.now().plusDays(10), 'G', "Almanya", 600.0f, true);

        assertTrue(basvuru.barajiGectiMi(), "GANO >= 3.00 ve dil >= 75 oldugu icin baraji gecmeli");
        assertEquals(80.0, basvuru.yerlestirmePuaniHesapla(), 0.01);
        assertEquals("ARDA GENC", ogr.tamAdGetir(true));
    }

    @Test
    public void testYatayGecisBarajKontrolu() throws BasvuruSuresiDoluException {
        // YKS siralamasi 45.000 (39.000 barajinin disinda) -> barajdan kalmali
        Ogrenci ogr = new Ogrenci("Yigit", "Karaca", "yigit@gazi.edu.tr", "25181616053",
                3.10, 45000, (byte) 2, YabanciDil.INGILIZCE, (short) 70);
        YatayGecisBasvurusu basvuru = new YatayGecisBasvurusu(
                ogr, "ITU", LocalDate.now().plusDays(10), 'G', "Bilgisayar Muhendisligi", 39000);

        assertFalse(basvuru.barajiGectiMi(), "YKS siralamasi 39.000'den buyuk oldugu icin barajdan kalmali");
    }

    @Test
    public void testGecersizGanoExceptionFirlatma() {
        // GANO 5.0 girildiginde GecersizGanoException firlatilmali
        assertThrows(GecersizGanoException.class, () -> {
            new Ogrenci("Test", "Ogrenci", "test@gazi.edu.tr", "25181600000",
                    5.0, 20000, (byte) 1, YabanciDil.ALMANCA, (short) 60);
        });
    }

    @Test
    public void testSuresiDolmusBasvuruExceptionFirlatma() {
        // Son basvuru tarihi gecmis bir ilana basvurulursa checked exception firlatilmali
        Ogrenci ogr = new Ogrenci("Arda", "Genc", "arda@gazi.edu.tr", "25181616040",
                3.40, 30000, (byte) 2, YabanciDil.INGILIZCE, (short) 85);

        assertThrows(BasvuruSuresiDoluException.class, () -> {
            new ErasmusBasvurusu(ogr, "TU Munich", LocalDate.now().minusDays(1),
                    'G', "Almanya", 600.0f, true);
        });
    }

    @Test
    public void testGecersizDegerExceptionSetterKontrolu() {
        // Sifir veya negatif kontenjanla universite olusturulursa GecersizDegerException firlatilmali
        assertThrows(GecersizDegerException.class, () -> {
            new Universite("TU Munich", "Almanya", true, 0);
        });
    }

    @Test
    public void testBasvuruDeposuVeWildcardOrtalama() throws BasvuruSuresiDoluException {
        // Generic depo ekleme/boyut kontrolu ve wildcard (? extends Number) ortalama hesabi
        Ogrenci ogr = new Ogrenci("Arda", "Genc", "arda@gazi.edu.tr", "25181616040",
                3.20, 35000, (byte) 2, YabanciDil.INGILIZCE, (short) 80);
        ErasmusBasvurusu basvuru = new ErasmusBasvurusu(
                ogr, "TU Munich", LocalDate.now().plusDays(15), 'G', "Almanya", 600.0f, false);

        BasvuruDeposu<ErasmusBasvurusu> depo = new BasvuruDeposu<>();
        depo.ekle(basvuru);

        List<Double> puanlar = Arrays.asList(70.0, 80.0, 90.0);
        assertEquals(1, depo.boyut());
        assertEquals(70.0, basvuru.yerlestirmePuaniHesapla(), 0.01); // daha once yararlandigi icin -10 puan
        assertEquals(80.0, BasvuruDeposu.ortalamaHesapla(puanlar), 0.01);
    }
}