package serf.reporte;

/** COMPOSITE - Hoja: texto. */
public class Parrafo implements ComponenteReporte {

    private final String texto;

    public Parrafo(String texto) {
        this.texto = texto;
    }

    @Override
    public String render(int nivel) {
        return "  ".repeat(Math.max(0, nivel)) + texto + "\n";
    }

    @Override
    public Parrafo copiar() {
        return new Parrafo(texto);
    }
}
