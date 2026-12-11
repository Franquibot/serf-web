package serf.modelo;

public enum Categoria {
    LAPTOP("Laptop"),
    SMARTPHONE("Smartphone"),
    ACCESORIO("Accesorio"),
    REDES("Equipos de redes");

    private final String etiqueta;

    Categoria(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
