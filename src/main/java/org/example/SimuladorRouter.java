package org.example;

/**
 * Clase principal que simula el funcionamiento de un router.
 * Inicializa la tabla y procesa un lote de paquetes.
 * @author Noe Josue Cruz Rodriguez - 00000267239
 */
public class SimuladorRouter {

    private TablaRuteo tablaRuteo;

    public SimuladorRouter() {
        this.tablaRuteo = new TablaRuteo();
        inicializarRutas();
    }

    /**
     * Inicializa la tabla con rutas típicas de un router empresarial.
     */
    private void inicializarRutas() {
        // Ruta por defecto (Internet)
        tablaRuteo.agregarRuta(new Ruta(
                "0.0.0.0/0", "0.0.0.0",
                "200.100.50.1", "eth0", 10, "STATIC"
        ));

        // Red local directamente conectada
        tablaRuteo.agregarRuta(new Ruta(
                "192.168.1.0/24", "255.255.255.0",
                "0.0.0.0", "eth1", 0, "CONNECTED"
        ));

        // Red remota aprendida por OSPF
        tablaRuteo.agregarRuta(new Ruta(
                "10.0.0.0/8", "255.0.0.0",
                "192.168.1.254", "eth1", 20, "OSPF"
        ));

        // Red DMZ
        tablaRuteo.agregarRuta(new Ruta(
                "172.16.0.0/16", "255.255.0.0",
                "192.168.1.253", "eth2", 5, "STATIC"
        ));
    }

    /**
     * Simula el procesamiento de paquetes entrantes.
     */
    public void procesarPaquetes() {
        String[] paquetesEntrantes = {
                "192.168.1.50",  // Red local
                "10.5.3.2",      // Red OSPF /8
                "172.16.10.5",   // DMZ /16
                "8.8.8.8",       // Internet (Default Gateway)
                "192.168.2.1",   // No match específico -> Default Gateway
                "10.0.0.1"       // Red OSPF
        };

        System.out.println("\n===== SIMULADOR DE ROUTER FORWARDING =========\n");

        for (String ipDestino : paquetesEntrantes) {
            System.out.printf("Paquete -> %s%n", ipDestino);
            Ruta ruta = tablaRuteo.buscarRuta(ipDestino);

            if (ruta != null) {
                System.out.printf("  Ruta encontrada: %s%n", ruta.getRedDestino());
                System.out.printf("  Next Hop: %s%n", ruta.getNextHop());
                System.out.printf("  Interfaz salida: %s%n", ruta.getInterfaz());
                System.out.printf("  Protocolo: %s (metrica: %d)%n", ruta.getProtocolo(), ruta.getMetrica());
                System.out.println("  ACCION: FORWARD\n");
            } else {
                System.out.println("  ACCION: DROP (No route to host)\n");
            }
        }

        tablaRuteo.imprimirEstadisticas();
    }

    public static void main(String[] args) {
        SimuladorRouter simulador = new SimuladorRouter();
        simulador.procesarPaquetes();
    }
}