package serf.reporte;

import java.util.ArrayList;
import java.util.List;

/** COMPOSITE - Compuesto: sección que contiene hojas y/o subsecciones. */
public class Seccion implements ComponenteReporte {

    private final String titulo;
    private final List<ComponenteReporte> hijos = new ArrayList<>();

    public Seccion(String titulo) {
        this.titulo = titulo;
    }

    public Seccion agregar(ComponenteReporte c) {
        hijos.add(c);
        return this;
    }

    public String titulo() {
        return titulo;
    }

    public boolean estaVacia() {
        return hijos.isEmpty();
    }

    @Override
    public String render(int nivel) {
        StringBuilder sb = new StringBuilder();
        String sangria = "  ".repeat(Math.max(0, nivel));
        sb.append(sangria).append(nivel == 0 ? "== " : "-- ").append(titulo).append("\n");
        for (ComponenteReporte h : hijos) {
            sb.append(h.render(nivel + 1));
        }
        return sb.append("\n").toString();
    }

    @Override
    public Seccion copiar() {
        Seccion copia = new Seccion(titulo);
        hijos.forEach(h -> copia.agregar(h.copiar()));
        return copia;
    }
}
