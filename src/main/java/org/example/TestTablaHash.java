package org.example;

public class TestTablaHash {
    public static void main(String[] args) {
        System.out.println("----- Pruebas de TablaHash -----");
        TablaHash<String, Integer> mapa = new TablaHash<>();
        // 1. Prueba de inserción
        System.out.println("Insertando elementos...");
        mapa.put("gato", 1);
        mapa.put("perro", 2);
        mapa.put("sol", 3);

        // Colisión intencional (según ejemplo del PDF capacity=11, pero probamos lógica general)
        // put("gato") debe devolver 1
        System.out.println("Valor de 'gato': " + mapa.get("gato")); // Esperado: 1

        // 2. Prueba de actualización
        System.out.println("Actualizando 'gato' a 10...");
        mapa.put("gato", 10);
        System.out.println("Nuevo valor de 'gato': " + mapa.get("gato")); // Esperado: 10

        // 3. Prueba de eliminación
        System.out.println("Eliminando 'perro'...");
        mapa.remove("perro");
        System.out.println("¿Existe 'perro'? " + mapa.containsKey("perro")); // Esperado: false

        // 4. Prueba de Resize (Forzar llenado)
        System.out.println("Llenando tabla para forzar resize...");
        for(int i=0; i<15; i++) {
            mapa.put("clave" + i, i);
        }
        System.out.println("Tamaño actual: " + mapa.size());
        // Si el resize funciona, no debería lanzar error y debería contener los datos
        System.out.println("Valor de 'clave5': " + mapa.get("clave5"));

        System.out.println("--- Pruebas Finalizadas ---");
    }
}
/*
* Hola
* mi name is
* */