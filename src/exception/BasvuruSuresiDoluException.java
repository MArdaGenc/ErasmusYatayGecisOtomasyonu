package exception;
// Son basvuru tarihi gecmis bir ilana basvuru yapildiginda firlatilir
public class BasvuruSuresiDoluException extends Exception {
    public BasvuruSuresiDoluException(String mesaj) {
        super(mesaj);
    }
}