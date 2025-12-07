package org.example;

/**
 * Representa una entrada en la tabla de ruteo.
 * Contiene información sobre destino, siguiente salto, interfaz y métricas.
 * @author Noe Josue Cruz Rodriguez - 00000267239
 */
public class Ruta {
    private String redDestino;
    private String mascaraSubred;
    private String nextHop;
    private String interfaz;
    private int metrica;
    private String protocolo;

    public Ruta(String redDestino, String mascaraSubred, String nextHop, String interfaz, int metrica, String protocolo) {
        this.redDestino = redDestino;
        this.mascaraSubred = mascaraSubred;
        this.nextHop = nextHop;
        this.interfaz = interfaz;
        this.metrica = metrica;
        this.protocolo = protocolo;
    }

    public String getRedDestino() { return redDestino; }
    public String getMascaraSubred() { return mascaraSubred; }
    public String getNextHop() { return nextHop; }
    public String getInterfaz() { return interfaz; }
    public int getMetrica() { return metrica; }
    public String getProtocolo() { return protocolo; }

    @Override
    public String toString() {
        return String.format("Ruta a %s via %s (%s) [%s]", redDestino, nextHop, interfaz, protocolo);
    }
}