package exception;
// GANO degeri 0.00 - 4.00 araliginin disinda girildiginde firlatilir
public class GecersizGanoException extends RuntimeException {
    public GecersizGanoException(String mesaj) {
        super(mesaj);
    }
}