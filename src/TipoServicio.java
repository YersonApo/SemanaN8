public enum TipoServicio {
    LAVADO_BASICO("Lavado Básico"),
    LAVADO_ESPECIAL("Lavado Especial"),
    DESINFECCION_BASICA("Desinfección Básica"),
    DESINFECCION_AVANZADA("Desinfección Avanzada"),
    COMBO_1("Combo 1"),
    COMBO_2("Combo 2"),
    COMBO_3("Combo 3");

    private final String nombre;

    TipoServicio(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
