package org.example;

import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de tabla hash con encadenamiento separado.
 * @param <K> Tipo de las claves
 * @param <V> Tipo de los valores
 * @author Noe Josue Cruz Rodriguez - 00000267239
 */
public class TablaHash<K, V> implements Diccionario<K, V> {

    private class Nodo<K, V> {
        K key;
        V value;

        public Nodo(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private LinkedList<Nodo<K, V>>[] tabla;
    private int size;
    private int capacidad;
    private static final double FACTOR_CARGA_MAX = 0.75;

    @SuppressWarnings("unchecked")
    public TablaHash() {
        this.capacidad = 11;
        this.tabla = new LinkedList[capacidad];
        this.size = 0;
        for (int i = 0; i < capacidad; i++) {
            tabla[i] = new LinkedList<>();
        }
    }

    private int hash(K key) {
        return (key.hashCode() & 0x7fffffff) % capacidad;
    }

    @Override
    public void put(K key, V value) {
        if (key == null) throw new NullPointerException("La clave no puede ser nula");
        int indice = hash(key);
        LinkedList<Nodo<K, V>> lista = tabla[indice];

        for (Nodo<K, V> nodo : lista) {
            if (nodo.key.equals(key)) {
                nodo.value = value;
                return;
            }
        }

        lista.add(new Nodo<>(key, value));
        size++;

        if ((double) size / capacidad >= FACTOR_CARGA_MAX) {
            resize();
        }
    }

    @Override
    public V get(K key) {
        int indice = hash(key);
        LinkedList<Nodo<K, V>> lista = tabla[indice];
        for (Nodo<K, V> nodo : lista) {
            if (nodo.key.equals(key)) {
                return nodo.value;
            }
        }
        return null;
    }

    @Override
    public V remove(K key) {
        int indice = hash(key);
        LinkedList<Nodo<K, V>> lista = tabla[indice];
        for (int i = 0; i < lista.size(); i++) {
            Nodo<K, V> nodo = lista.get(i);
            if (nodo.key.equals(key)) {
                V valorEliminado = nodo.value;
                lista.remove(i);
                size--;
                return valorEliminado;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    /**
     * Retorna la capacidad actual del arreglo (bucket array).
     * Necesario para calcular estadísticas de factor de carga.
     */
    public int getCapacidad() {
        return capacidad;
    }

    /**
     * Retorna una lista con todas las claves almacenadas.
     * Necesario para iterar sobre las redes en la tabla de ruteo.
     */
    public List<K> keySet() {
        List<K> keys = new ArrayList<>();
        for (LinkedList<Nodo<K, V>> bucket : tabla) {
            for (Nodo<K, V> nodo : bucket) {
                keys.add(nodo.key);
            }
        }
        return keys;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Nodo<K, V>>[] tablaVieja = tabla;
        capacidad = capacidad * 2;
        tabla = new LinkedList[capacidad];
        for (int i = 0; i < capacidad; i++) {
            tabla[i] = new LinkedList<>();
        }
        size = 0;
        for (LinkedList<Nodo<K, V>> bucket : tablaVieja) {
            for (Nodo<K, V> nodo : bucket) {
                put(nodo.key, nodo.value);
            }
        }
    }
}