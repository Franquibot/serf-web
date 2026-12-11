package serf.reporte;

/** DECORATOR concreto: añade marca de agua textual al documento. */
public class MarcaDeAgua extends DecoradorReporte {

    private final String texto;

    public MarcaDeAgua(DocumentoReporte envuelto, String texto) {
        super(envuelto);
        this.texto = texto;
    }

    @Override
    public String contenido() {
        String marca = "*** " + texto + " ***";
        return marca + "\n" + envuelto.contenido() + marca + "\n";
    }
}
