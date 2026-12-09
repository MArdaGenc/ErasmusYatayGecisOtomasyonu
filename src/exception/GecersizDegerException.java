package exception;

// Setter dogrulamalarinda gecersiz veya bos deger girildiginde firlatilir
public class GecersizDegerException extends RuntimeException {

    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}