package automata.model;

import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public class Automata {
    private final String nombre;
    private final Set<String> estados;  //estados del automata
    private final Set<Character> alfabeto; // simbolos del automata
    private final String estadoInicial;  // estado inicial del automata
    private final Set<String> estadosFinales; // estados finales
    private final Map<String, Map<Character, Set<String>>> transiciones; //transiciones
    
    // crea el automata
    public Automata(String nombre) {
        this.nombre = nombre;
        this.estados = new HashSet<>();
        this.alfabeto = new HashSet<>();
        this.estadoInicial = null;
        this.estadosFinales = new HashSet<>();
        this.transiciones = new HashMap<>();
    }
    
    private Automata(String nombre, Set<String> estados, Set<Character> alfabeto, 
                    String estadoInicial, Set<String> estadosFinales, 
                    Map<String, Map<Character, Set<String>>> transiciones) {
        this.nombre = nombre;
        this.estados = new HashSet<>(estados);
        this.alfabeto = new HashSet<>(alfabeto);
        this.estadoInicial = estadoInicial;
        this.estadosFinales = new HashSet<>(estadosFinales);
        this.transiciones = copiarTransiciones(transiciones);
    }
    
    private Map<String, Map<Character, Set<String>>> copiarTransiciones(Map<String, Map<Character, Set<String>>> original) {
        Map<String, Map<Character, Set<String>>> copia = new HashMap<>();
        for (Map.Entry<String, Map<Character, Set<String>>> entrada : original.entrySet()) {
            Map<Character, Set<String>> transicionesEstado = new HashMap<>();
            for (Map.Entry<Character, Set<String>> transicion : entrada.getValue().entrySet()) {
                transicionesEstado.put(transicion.getKey(), new HashSet<>(transicion.getValue()));
            }
            copia.put(entrada.getKey(), transicionesEstado);
        }
        return copia;
    }
    
    public Automata conEstados(Set<String> nuevosEstados) {
        Set<String> todosEstados = new HashSet<>(this.estados);
        todosEstados.addAll(nuevosEstados);
        
        return new Automata(nombre, todosEstados, alfabeto, estadoInicial, estadosFinales, transiciones);
    }
    
    public Automata conAlfabeto(Set<Character> nuevosSimbolos) {
        Set<Character> todoAlfabeto = new HashSet<>(this.alfabeto);
        todoAlfabeto.addAll(nuevosSimbolos);
        
        return new Automata(nombre, estados, todoAlfabeto, estadoInicial, estadosFinales, transiciones);
    }
    
    public Automata conEstadoInicial(String estadoInicial) {
        if (estadoInicial != null && !estados.contains(estadoInicial)) {
            throw new IllegalArgumentException("Estado inicial '" + estadoInicial + "' no existe en los estados");
        }
        return new Automata(nombre, estados, alfabeto, estadoInicial, estadosFinales, transiciones);
    }
    
    public Automata conEstadosFinales(Set<String> nuevosEstadosFinales) {
        Set<String> todosEstadosFinales = new HashSet<>(this.estadosFinales);
        todosEstadosFinales.addAll(nuevosEstadosFinales);
        
        // Validar que todos los estados finales existen
        for (String estado : todosEstadosFinales) {
            if (!estados.contains(estado)) {
                throw new IllegalArgumentException("Estado final '" + estado + "' no existe en los estados");
            }
        }
        
        return new Automata(nombre, estados, alfabeto, estadoInicial, todosEstadosFinales, transiciones);
    }
    
    public List<String> obtenerTransicionesFaltantes() {
        List<String> faltantes = new ArrayList<>();
        
        for (String estado : estados) {
            Map<Character, Set<String>> transicionesEstado = transiciones.get(estado);
            
            if (transicionesEstado == null) {
                // indica las transiciones del estado faltan
                for (Character simbolo : alfabeto) {
                    faltantes.add(estado + " --" + simbolo + "--> ?");
                }
            } else {
                // Verifica simbolos faltantes para el estado
                for (Character simbolo : alfabeto) {
                    if (!transicionesEstado.containsKey(simbolo)) {
                        faltantes.add(estado + " --" + simbolo + "--> ?");
                    }
                }
            }
        }
        
        return faltantes;
    }
    
    // Para obtener las transiciones del automata
    public List<String> obtenerTodasLasTransiciones() {
        List<String> todasLasTransiciones = new ArrayList<>();
        
        for (Map.Entry<String, Map<Character, Set<String>>> estadoEntry : transiciones.entrySet()) {
            String estadoOrigen = estadoEntry.getKey();
            Map<Character, Set<String>> transicionesDelEstado = estadoEntry.getValue();
            
            for (Map.Entry<Character, Set<String>> transicionEntry : transicionesDelEstado.entrySet()) {
                Character simbolo = transicionEntry.getKey();
                Set<String> estadosDestino = transicionEntry.getValue();
                
                for (String estadoDestino : estadosDestino) {
                    String transicion = estadoOrigen + " --" + simbolo + "--> " + estadoDestino;
                    todasLasTransiciones.add(transicion);
                }
            }
        }
        
        // Ordena las transiciones
        todasLasTransiciones.sort(String::compareTo);
        return todasLasTransiciones;
    }
    
    // Getters
    public String getNombre() { return nombre; }
    public Set<String> getEstados() { return Collections.unmodifiableSet(estados); }
    public Set<Character> getAlfabeto() { return Collections.unmodifiableSet(alfabeto); }
    public String getEstadoInicial() { return estadoInicial; }
    public Set<String> getEstadosFinales() { return Collections.unmodifiableSet(estadosFinales); }
    
    public void agregarTransicion(String estadoOrigen, char simbolo, String estadoDestino) {
        validarTransicion(estadoOrigen, simbolo, estadoDestino);
        
        transiciones.putIfAbsent(estadoOrigen, new HashMap<>());
        transiciones.get(estadoOrigen).putIfAbsent(simbolo, new HashSet<>());
        transiciones.get(estadoOrigen).get(simbolo).add(estadoDestino);
    }
    
    private void validarTransicion(String estadoOrigen, char simbolo, String estadoDestino) {
        if (!estados.contains(estadoOrigen)) {
            throw new IllegalArgumentException("Estado origen '" + estadoOrigen + "' no existe");
        }
        if (!estados.contains(estadoDestino)) {
            throw new IllegalArgumentException("Estado destino '" + estadoDestino + "' no existe");
        }
        if (!alfabeto.contains(simbolo)) {
            throw new IllegalArgumentException("Símbolo '" + simbolo + "' no está en el alfabeto");
        }
    }
    // metodo para ver y el automata reconoce o no reconoce la palabra
    public boolean reconocerPalabra(String palabra) {
        if (estadoInicial == null) {
            throw new IllegalStateException("No se ha definido estado inicial para el autómata '" + nombre + "'");
        }
        // ve cadena vacias
        if (palabra == null) {
            palabra = "";
        }
        // empieza del estado inicial
        Set<String> estadosActuales = new HashSet<>();
        estadosActuales.add(estadoInicial);
        
        for (char simbolo : palabra.toCharArray()) {
            Set<String> nuevosEstados = new HashSet<>();
            
            for (String estado : estadosActuales) {
                Map<Character, Set<String>> transicionesEstado = transiciones.get(estado);
                if (transicionesEstado != null && transicionesEstado.containsKey(simbolo)) {
                    nuevosEstados.addAll(transicionesEstado.get(simbolo));
                }
            }
            
            if (nuevosEstados.isEmpty()) {
                return false; // No hay transicion para este símbolo
            }
            
            estadosActuales = nuevosEstados;
        }
        
        // Verifica si alfun estado final esta en los estados actuales
        for (String estado : estadosActuales) {
            if (estadosFinales.contains(estado)) {
                return true;
            }
        }
        
        return false;
    }
        
    // verifica si los automatas estan correctos con transiciones, estados
    public boolean estaCompleto() {
        // Verifica los elementos basicos
        if (estadoInicial == null || estados.isEmpty() || 
            alfabeto.isEmpty() || estadosFinales.isEmpty()) {
            return false;
        }
        
        // Verifica que las combinaciones estado simbolo tengan transiciones
        for (String estado : estados) {
            Map<Character, Set<String>> transicionesEstado = transiciones.get(estado);
            
            // Si el estado no tiene ninguna transicion
            if (transicionesEstado == null) {
                return false;
            }
            
            // Verificaa que tenga transicion para los simbolo
            for (Character simbolo : alfabeto) {
                if (!transicionesEstado.containsKey(simbolo)) {
                    return false; // Falta transicion para algun simbolo
                }
            }
        }
        
        return true;
    }
    
    // para verificar si un automata es afnd
    public boolean esAFND() {
        for (Map.Entry<String, Map<Character, Set<String>>> estadoEntry : transiciones.entrySet()) {
            for (Map.Entry<Character, Set<String>> transicionEntry : estadoEntry.getValue().entrySet()) {
                if (transicionEntry.getValue().size() > 1) {
                    return true; // varios destinos para el mismo simbolo es AFND
                }
            }
        }
        return false;
    }

    public List<String> obtenerTransicionesAFND() {
        List<String> transicionesAFND = new ArrayList<>();
        
        for (Map.Entry<String, Map<Character, Set<String>>> estadoEntry : transiciones.entrySet()) {
            String estado = estadoEntry.getKey();
            for (Map.Entry<Character, Set<String>> transicionEntry : estadoEntry.getValue().entrySet()) {
                Character simbolo = transicionEntry.getKey();
                Set<String> destinos = transicionEntry.getValue();
                
                if (destinos.size() > 1) {
                    String conflicto = estado + " --" + simbolo + "--> " + destinos;
                    transicionesAFND.add(conflicto);
                }
            }
        }
        
        return transicionesAFND;
    }    
    // valida la estructura del automata
    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        
        if (estadoInicial == null) {
            errores.add("No tiene estado inicial definido");
        } else if (!estados.contains(estadoInicial)) {
            errores.add("Estado inicial '" + estadoInicial + "' no está en la lista de estados");
        }
        
        if (estadosFinales.isEmpty()) {
            errores.add("No tiene estados finales definidos");
        } else {
            for (String estadoFinal : estadosFinales) {
                if (!estados.contains(estadoFinal)) {
                    errores.add("Estado final '" + estadoFinal + "' no está en la lista de estados");
                }
            }
        }
        
        if (estados.isEmpty()) {
            errores.add("No tiene estados definidos");
        }
        
        if (alfabeto.isEmpty()) {
            errores.add("No tiene alfabeto definido");
        }
        
        return errores;
    }
    
    @Override
    public String toString() {
        return String.format("Automata '%s': %d estados, %d símbolos, %s", 
                           nombre, estados.size(), alfabeto.size(),
                           estaCompleto() ? "COMPLETO" : "INCOMPLETO");
    }
}