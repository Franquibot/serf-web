package serf.reporte;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

/**
 * DECORATOR concreto: añade firma digital (huella SHA-256 del contenido + firmante + fecha).
 * Cualquier alteración posterior del contenido invalida la huella.
 */
public class FirmaDigital extends DecoradorReporte {

    private final String firmante;
    private final LocalDateTime fechaFirma;

    public FirmaDigital(DocumentoReporte envuelto, String firmante, LocalDateTime fechaFirma) {
        super(envuelto);
        this.firmante = firmante;
        this.fechaFirma = fechaFirma;
    }

    @Override
    public String contenido() {
        String cuerpo = envuelto.contenido();
        String fecha = fechaFirma.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String huella = sha256(cuerpo + "|" + firmante + "|" + fecha);
        return cuerpo + "\nFIRMA DIGITAL\n  Firmante : " + firmante + "\n  Fecha    : " + fecha
                + "\n  SHA-256  : " + huella + "\n";
    }

    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
