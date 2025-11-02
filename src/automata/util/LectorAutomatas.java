package automata.util;

import automata.model.Automata;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class LectorAutomatas {//almacena los automatas
    private final Map<String, Automata> automatas;
    
    public LectorAutomatas() {
        this.automatas = new HashMap<>();
    }
    
    public List<Automata> cargarAutomatas(String rutaArchivo) throws IOException {
        automatas.clear(); // Limpia automatas previos
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = br.readLine()) != null) {//lee el archivo
                numeroLinea++;
                try {
                    procesarLinea(linea.trim(), numeroLinea);
                } catch (Exception e) {
                    throw new IOException("Error en línea " + numeroLinea + ": " + e.getMessage(), e);
                }
            }
        }
        return new ArrayList<>(automatas.values());
    }
    
    private void procesarLinea(String linea, int numeroLinea) {// con esto hago que se ignora lineas vacias
        if (linea.isEmpty() || linea.startsWith("#")) {
            return; 
        }
        // aca divido los datos cmo el numero de linea el nombre y la info
        String[] partes = linea.split(":", 3);
        if (partes.length < 3) {
            throw new IllegalArgumentException("Formato de línea inválido. " +
                                             "Formato esperado: ID:Nombre:Información");
        }
        
        // Validar que el ID sea un numero
        int idInfo;
        try {
            idInfo = Integer.parseInt(partes[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID debe ser numérico: " + partes[0]);
        }
        
        // Valida que el nombre no este vacio
        String nombreAutomata = partes[1].trim();
        if (nombreAutomata.isEmpty()) {
            throw new IllegalArgumentException("Nombre del autómata no puede estar vacío");
        }
        
        String informacion = partes[2].trim();
        
        // Obtiene o crea automata
        Automata automata = automatas.get(nombreAutomata);
        if (automata == null) {
            automata = new Automata(nombreAutomata);
        }
        
        // Actualiza automata segun el ID
        switch (idInfo) {
            case 1 -> {
                Set<String> estados = procesarEstados(informacion);
                automata = automata.conEstados(estados);
            }
            case 2 -> {
                Set<Character> alfabeto = procesarAlfabeto(informacion);
                automata = automata.conAlfabeto(alfabeto);
            }
            case 3 -> automata = automata.conEstadoInicial(informacion);
            case 4 -> {
                Set<String> estadosFinales = procesarEstados(informacion);
                automata = automata.conEstadosFinales(estadosFinales);
            }
            case 5 -> {
                procesarTransiciones(automata, informacion);
                automatas.put(nombreAutomata, automata);
                return;
            }
            default -> throw new IllegalArgumentException("ID de información desconocido: " + idInfo);
        }
        
        automatas.put(nombreAutomata, automata);
    }
    // aca procesa los estados que van separados por comas
    private Set<String> procesarEstados(String informacion) {
        Set<String> estados = new HashSet<>();
        if (informacion != null && !informacion.isEmpty()) {
            String[] estadosArray = informacion.split(",");
            for (String estado : estadosArray) {
                String estadoLimpio = estado.trim();
                if (!estadoLimpio.isEmpty()) {
                    estados.add(estadoLimpio);
                }
            }
        }
        return estados;
    }
    //procesa ñps simbolos del alfabero que estan separadospor comas
    private Set<Character> procesarAlfabeto(String informacion) {
        Set<Character> alfabeto = new HashSet<>();
        if (informacion != null && !informacion.isEmpty()) {//obtiene los simbolos individual
            String[] simbolosArray = informacion.split(",");
            for (String simbolo : simbolosArray) {
                String simboloLimpio = simbolo.trim();
                if (!simboloLimpio.isEmpty()) {
                    if (simboloLimpio.length() != 1) {
                        throw new IllegalArgumentException("Símbolo debe ser un único carácter: " + simboloLimpio);
                    }
                    alfabeto.add(simboloLimpio.charAt(0));
                }
            }
        }
        return alfabeto;
    }
    //verifica las transiciones del automata
    private void procesarTransiciones(Automata automata, String informacion) {
        if (informacion == null || informacion.trim().isEmpty()) {
            return;
        }
        //divide las transiciones 
        String[] transicionesArray = informacion.split(";");
        for (String transicion : transicionesArray) {
            transicion = transicion.trim();
            if (transicion.isEmpty()) continue;
            // mira que cada transicion tenga el origen, simbolo y destino
            String[] partes = transicion.split(",");
            if (partes.length != 3) {
                throw new IllegalArgumentException(
                    "Formato de transición inválido: " + transicion + 
                    "\nFormato esperado: estadoOrigen,símbolo,estadoDestino");
            }
            
            String estadoOrigen = partes[0].trim();
            String simboloStr = partes[1].trim();
            String estadoDestino = partes[2].trim();
            
            if (simboloStr.length() != 1) {
                throw new IllegalArgumentException("Símbolo debe ser un único carácter: " + simboloStr);
            }
            
            char simbolo = simboloStr.charAt(0);
            automata.agregarTransicion(estadoOrigen, simbolo, estadoDestino);
        }
    }
}