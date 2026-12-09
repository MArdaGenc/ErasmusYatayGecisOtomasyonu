package exception;

// Kontenjani dolmus bir universiteye basvuru veya yerlestirme yapilirken firlatilir
public class KontenjanDoluException extends Exception {

    public KontenjanDoluException(String mesaj) {
        super(mesaj);
    }
}