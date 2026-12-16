package co.edu.clase.microservicio_plazoleta.dominio.modelo;

public class ConfiguracionPin {

    private final int duracionMinutos;
    private final int maximoIntentos;
    private final boolean permitirRegeneracionVigente;

    public ConfiguracionPin(
            int duracionMinutos,
            int maximoIntentos) {

        this(
                duracionMinutos,
                maximoIntentos,
                false
        );
    }

    public ConfiguracionPin(
            int duracionMinutos,
            int maximoIntentos,
            boolean permitirRegeneracionVigente) {

        this.duracionMinutos = duracionMinutos;
        this.maximoIntentos = maximoIntentos;
        this.permitirRegeneracionVigente = permitirRegeneracionVigente;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public int getMaximoIntentos() {
        return maximoIntentos;
    }

    public boolean isPermitirRegeneracionVigente() {
        return permitirRegeneracionVigente;
    }
}