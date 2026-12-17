package studiofoto.exception;

/** Pembungkus SQLException agar lapisan atas tidak perlu mengenal JDBC. */
public class DataAksesException extends RuntimeException {
    public DataAksesException(String pesan) { super(pesan); }
    public DataAksesException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
