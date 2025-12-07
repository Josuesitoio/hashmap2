package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tabla de ruteo implementada con HashMap personalizado.
 * Maneja la lógica de inserción y búsqueda de rutas IP.
 * @author Noe Josue Cruz Rodriguez - 00000267239
 */
public class TablaRuteo {

    private TablaHash<String, Ruta> tabla;
    private int consultasExitosas;
    private int consultasFallidas;

    public TablaRuteo() {
        this.tabla = new TablaHash<>();
        this.consultasExitosas = 0;
        this.consultasFallidas = 0;
    }

    /**
     * Agrega o actualiza una ruta en la tabla.
     * Aplica lógica de menor métrica (si ya existe, solo reemplaza si la nueva es mejor).
     * @param ruta La ruta a agregar
     */
    public void agregarRuta(Ruta ruta) {
        String clave = ruta.getRedDestino();
        if (tabla.containsKey(clave)) {
            Ruta rutaExistente = tabla.get(clave);
            // Solo actualizar si la nueva ruta tiene menor métrica (es más rápida/corta)
            if (ruta.getMetrica() < rutaExistente.getMetrica()) {
                System.out.println("[UPDATE] Ruta mejorada: " + clave);
                tabla.put(clave, ruta);
            }
        } else {
            System.out.println("[ADD] Nueva ruta: " + clave);
            tabla.put(clave, ruta);
        }
    }

    /**
     * Elimina una ruta de la tabla.
     * @param redDestino La red de la ruta a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminarRuta(String redDestino) {
        if (tabla.containsKey(redDestino)) {
            tabla.remove(redDestino);
            System.out.println("[DELETE] Ruta eliminada: " + redDestino);
            return true;
        }
        return false;
    }

    /**
     * Busca la ruta apropiada para una IP destino.
     * Implementa búsqueda "Longest Prefix Match" simplificada.
     * @param ipDestino IP del destino (ej: "192.168.1.50")
     * @return La ruta encontrada, o null si no hay ruta (Drop)
     */
    public Ruta buscarRuta(String ipDestino) {
        // 1. Obtener todas las redes conocidas y ordenarlas por longitud (prefijo más largo primero)
        List<String> redes = tabla.keySet();

        // Orden inverso por longitud: las redes más específicas (/24) suelen ser strings más largos
        // o tener prefijos numéricos mayores que las generales (/8).
        // Para simplificar, priorizamos las redes específicas antes que la default.
        redes.sort((a, b) -> Integer.compare(b.length(), a.length()));

        for (String redCidr : redes) {
            // Ignorar la ruta por defecto en este bucle, se revisa al final
            if (redCidr.equals("0.0.0.0/0")) continue;

            if (ipPerteneceARedSimplificado(ipDestino, redCidr)) {
                consultasExitosas++;
                return tabla.get(redCidr);
            }
        }

        // 2. Si no hubo coincidencia específica, buscar Gateway por defecto
        if (tabla.containsKey("0.0.0.0/0")) {
            consultasExitosas++;
            return tabla.get("0.0.0.0/0");
        }

        consultasFallidas++;
        return null; // No hay ruta, paquete se descarta (DROP)
    }

    /**
     * Método auxiliar simplificado para determinar si una IP pertenece a una red CIDR.
     * Funciona comparando los prefijos de cadena.
     */
    private boolean ipPerteneceARedSimplificado(String ip, String redCidr) {
        // Ejemplo redCidr: "192.168.1.0/24" -> Base: "192.168.1."
        // Ejemplo IP: "192.168.1.50" -> Empieza con "192.168.1."? Sí.

        String[] partes = redCidr.split("/");
        String ipRed = partes[0]; // "192.168.1.0"

        // Lógica simplificada basada en octetos
        if (redCidr.endsWith("/24")) {
            String prefijo = ipRed.substring(0, ipRed.lastIndexOf('.')); // "192.168.1"
            return ip.startsWith(prefijo);
        } else if (redCidr.endsWith("/16")) {
            // "172.16.0.0" -> tomar primeros dos octetos "172.16"
            String[] octetos = ipRed.split("\\.");
            String prefijo = octetos[0] + "." + octetos[1];
            return ip.startsWith(prefijo);
        } else if (redCidr.endsWith("/8")) {
            // "10.0.0.0" -> tomar primer octeto "10."
            String[] octetos = ipRed.split("\\.");
            String prefijo = octetos[0] + ".";
            return ip.startsWith(prefijo);
        }

        return false;
    }

    public void imprimirEstadisticas() {
        System.out.println("============ ESTADISTICAS DE LA TABLA DE RUTEO: ============");
        System.out.println("Total de rutas activas: " + tabla.size());
        System.out.println("Consultas exitosas: " + consultasExitosas);
        System.out.println("Consultas fallidas: " + consultasFallidas);
        double tasa = (consultasExitosas + consultasFallidas) == 0 ? 0 :
                (double) consultasExitosas / (consultasExitosas + consultasFallidas) * 100;
        System.out.printf("Tasa de exito: %.1f%%%n", tasa);

        // Cálculo del factor de carga usando el método getCapacidad() agregado a TablaHash
        double factorCarga = (double) tabla.size() / tabla.getCapacidad();
        System.out.printf("Factor de carga del HashMap: %.2f%n", factorCarga);
        System.out.println("============================================================");
    }
}