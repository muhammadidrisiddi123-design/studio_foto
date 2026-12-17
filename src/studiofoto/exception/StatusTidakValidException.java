package studiofoto.exception;

/** Dilempar bila perubahan status booking melanggar aturan alur pesanan. */
public class StatusTidakValidException extends RuntimeException {
    public StatusTidakValidException(String pesan) { super(pesan); }
}
