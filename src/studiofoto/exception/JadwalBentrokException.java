package studiofoto.exception;

/** Dilempar bila fotografer atau studio sudah terpakai pada rentang waktu yang sama. */
public class JadwalBentrokException extends RuntimeException {
    public JadwalBentrokException(String pesan) { super(pesan); }
}
