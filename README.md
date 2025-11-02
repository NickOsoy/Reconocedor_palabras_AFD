Codigo completo para programa que reconoce palabras para automatas finitos deterministicos, Se puede descargar unicamente el documento llamado: Reconocedor_Palabras_Automata.jar y ejecutar en cualquier equipo
y este funcionara.

Los automatas deben subirse desde un documento txt siguiendo la siguiente estructura:
Cada línea del archivo seguirá lo siguiente:

IdInfo>:<NombreAutomata>:<Información1>;<Información2>;...;<InformaciónN>
puede contener los siguientes valores:

1: Conjunto de estados

2: Símbolos del alfabeto

3: Estado inicial

4: Estados finales

5: Transiciones

---------------------------------------------------------------------------------------
Clase AutomataApp:
package automata;

import automata.util.LectorAutomatas;
import automata.model.Automata;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.io.File;
import java.io.PrintWriter;

public class AutomataApp extends JFrame {
    private LectorAutomatas lector;
    private List<Automata> automatas;
    private JTextArea textoResultado;
    private JComboBox<String> comboAutomatas;
    private JTextField campoPalabra;
    private boolean cargandoAutomatas = false;
    
    public AutomataApp() {
        super("Reconocedor de Palabras con Autómata Finito Deterministicos");
        lector = new LectorAutomatas();
        configurarInterfaz();
        cargarArchivoInicial(); 
    }
    
    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // panel superior 
        JPanel panelSuperior = new JPanel(new GridLayout(0, 2, 10, 10));
        
        // Boton cargar archivo
        JButton btnCargar = new JButton("Cargar Archivo de Autómatas");
        btnCargar.addActionListener(e -> cargarArchivo());
        
        // Para seleccionar automata
        panelSuperior.add(new JLabel("Autómata:"));
        comboAutomatas = new JComboBox<>();
        //panelSuperior.add(comboAutomatas);
        comboAutomatas.addActionListener(e -> {
            if (!cargandoAutomatas) {
                mostrarInfoAutomataSeleccionado();
            }
        });
        
        panelSuperior.add(comboAutomatas);
        // Para la palabra
        panelSuperior.add(new JLabel("Palabra a probar:"));
        campoPalabra = new JTextField();
        panelSuperior.add(campoPalabra);
        
        // Botones 
        JButton btnProbar = new JButton("Probar Palabra");
        btnProbar.addActionListener(e -> probarPalabra());
        
        JButton btnDetalles = new JButton("Ver Detalles");
        btnDetalles.addActionListener(e -> mostrarDetalles());
        
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarResultado());
        
        JButton btnExportar = new JButton("Exportar Resultados");
        btnExportar.addActionListener(e -> exportarResultados());
        
        panelSuperior.add(btnProbar);
        panelSuperior.add(btnDetalles);
        panelSuperior.add(btnLimpiar);
        panelSuperior.add(btnCargar);
        panelSuperior.add(btnExportar);
        
        // Para que se muestren los resultados
        textoResultado = new JTextArea();
        textoResultado.setEditable(false);
        textoResultado.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollResultado = new JScrollPane(textoResultado);
        
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(scrollResultado, BorderLayout.CENTER);
        
        add(panelPrincipal);
    }
    
    private void cargarArchivoInicial() {
        cargarArchivo();
    }
    
    private void cargarArchivo() {
    	cargandoAutomatas = true;
    	
        while (true) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Seleccionar archivo de autómatas (mínimo 2 autómatas)");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos TXT", "txt"));
            fileChooser.setCurrentDirectory(new File("."));
            
            int resultado = fileChooser.showOpenDialog(this);
            
            if (resultado == JFileChooser.APPROVE_OPTION) {
                try {
                    File archivo = fileChooser.getSelectedFile();
                    automatas = lector.cargarAutomatas(archivo.getAbsolutePath());
                    
                    // Verifica que el txt tenga al menos 2 automatas
                    if (automatas.size() < 2) {
                        JOptionPane.showMessageDialog(this,
                            "El archivo debe contener al menos 2 autómatas.\n" +
                            "Autómatas encontrados: " + automatas.size(),
                            "Error - Mínimo 2 autómatas requeridos",
                            JOptionPane.ERROR_MESSAGE);
                        continue; 
                    }
                    
                    // Validaa cada automata
                    boolean todosValidos = true;
                    StringBuilder errores = new StringBuilder();
                    for (Automata automata : automatas) {
                        List<String> validaciones = automata.validar();
                        if (!validaciones.isEmpty()) {
                            todosValidos = false;
                            errores.append("\n• ").append(automata.getNombre()).append(": ")
                                  .append(String.join(", ", validaciones));
                        }
                    }
                    //manejo de errores
                    if (!todosValidos) {
                        int respuesta = JOptionPane.showConfirmDialog(this,
                            "Se encontraron problemas en los autómatas:" + errores.toString() + 
                            "\n\n¿Desea continuar de todos modos?",
                            "Problemas de validación",
                            JOptionPane.YES_NO_OPTION);
                        if (respuesta != JOptionPane.YES_OPTION) {
                            continue;
                        }
                    }
                    
                    actualizarInterfaz();
                    agregarResultado("ARCHIVO CARGADO EXITOSAMENTE");
                    agregarResultado("Archivo: " + archivo.getName());
                    agregarResultado("Total de autómatas: " + automatas.size());
                    agregarResultado("");
                    
                    // Mostrar resumen de los automatas cargados
                    agregarResultado("AUTÓMATAS CARGADOS");
                    for (Automata automata : automatas) {
                        agregarResultado("• " + automata.getNombre() + 
                                       " - Estados: " + automata.getEstados().size() +
                                       ", Alfabeto: " + automata.getAlfabeto());
                    }
                    agregarResultado("");
                    cargandoAutomatas = false;
                    break; // Salir del loop cuando sea exitoso
                    
                } catch (Exception e) {// muestro como debe ir la estructura del automata
                    int respuesta = JOptionPane.showConfirmDialog(this,
                        "Error al cargar archivo: " + e.getMessage() +
                        "\n\nAsegúrese de que el archivo tenga el formato correcto:\n" +
                        "1:Nombre del Automata:Estados \n" +
                        "2:Nombre del Automata:Simbolos del alfabeto\n" +
                        "3:Nombre del Automata:Estado Inicial\n" +
                        "4:Nombre del Automata:Estados finales\n" +
                        "5:Nombre del Automata:transiciones\n\n" +
                        "¿Desea intentar con otro archivo?",
                        "Error de formato",
                        JOptionPane.YES_NO_OPTION);
                    if (respuesta != JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                }
            } else {
                // Si cancelan se sale del programa
                int confirmacion = JOptionPane.showConfirmDialog(this,
                    "No se seleccionó ningún archivo. ¿Desea salir del programa?",
                    "Salir",
                    JOptionPane.YES_NO_OPTION);
                    
                if (confirmacion == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
                // Si elige NO, continuaa el loop
            }
        }
    }
    
    private void actualizarInterfaz() {
        comboAutomatas.removeAllItems();
        if (automatas != null) {
            for (Automata automata : automatas) {
                comboAutomatas.addItem(automata.getNombre());
            }
            if (!automatas.isEmpty()) {
                comboAutomatas.setSelectedIndex(0);
                mostrarInfoAutomataSeleccionado();
            }
        }
    }
    
    //Muestra la informacion del automata seleccionado
    private void mostrarInfoAutomataSeleccionado() {
        if (automatas == null || automatas.isEmpty() || cargandoAutomatas) {
            return;
        }
        
        String nombreAutomata = (String) comboAutomatas.getSelectedItem();
        if (nombreAutomata == null) return;
        
        Automata automata = automatas.stream()
            .filter(a -> a.getNombre().equals(nombreAutomata))
            .findFirst()
            .orElse(null);
            
        if (automata != null) {
            // Limpiar cualquier informacion anterior de automata
            String textoActual = textoResultado.getText();
            String[] lineas = textoActual.split("\n");
            StringBuilder nuevoTexto = new StringBuilder();
            
            for (String linea : lineas) {
                if (!linea.trim().startsWith("---") && 
                    !linea.trim().startsWith("Estado inicial:") &&
                    !linea.trim().startsWith("Estados finales:") &&
                    !linea.trim().startsWith("Tipo:") &&
                    !linea.trim().startsWith("Transiciones:") &&
                    !linea.contains("--") && 
                    !linea.trim().startsWith("•")) {
                    nuevoTexto.append(linea).append("\n");
                }
            }
            textoResultado.setText(nuevoTexto.toString().trim());
            
            // Mostrar la información
            agregarResultado("\n--- " + automata.getNombre() + " ---");
            agregarResultado("Estado inicial: " + automata.getEstadoInicial());
            agregarResultado("Estados finales: " + automata.getEstadosFinales());
            agregarResultado("Tipo: " + (automata.esAFND() ? "AFND" : "AFD"));
            
            // Mostrar todas las transiciones
            List<String> transiciones = automata.obtenerTodasLasTransiciones();
            if (!transiciones.isEmpty()) {
                agregarResultado("Transiciones:");
                for (String transicion : transiciones) {
                    agregarResultado("  • " + transicion);
                }
            } else {
                agregarResultado("Transiciones: Ninguna definida");
            }
        }
    }
    
    private void probarPalabra() {
        if (automatas == null || automatas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hay autómatas cargados. Por favor, cargue un archivo primero.",
                "Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String palabra = campoPalabra.getText().trim();
        if (palabra.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Por favor, ingrese una palabra para probar.",
                "Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nombreAutomata = (String) comboAutomatas.getSelectedItem();
        Automata automata = automatas.stream()
            .filter(a -> a.getNombre().equals(nombreAutomata))
            .findFirst()
            .orElse(null);
            
        if (automata == null) {
            agregarResultado("ERROR: Autómata no encontrado: " + nombreAutomata);
            return;
        }
        
        try {
            // Verifica que la palabra use solo simbolos del alfabeto
            for (char c : palabra.toCharArray()) {
                if (!automata.getAlfabeto().contains(c)) {
                    agregarResultado("ERROR: La palabra '" + palabra + "' contiene símbolos no válidos.");
                    agregarResultado("Alfabeto válido para " + automata.getNombre() + ": " + automata.getAlfabeto());
                    return;
                }
            }
            
            boolean reconocida = automata.reconocerPalabra(palabra);
            String resultado = reconocida ? "PALABRA RECONOCIDA" : "PALABRA NO RECONOCIDA";
            
            agregarResultado(" " + automata.getNombre() + " - '" + palabra + "' -> " + resultado);
            
            // Limpia el campo despues de probar
            campoPalabra.setText("");
            
        } catch (Exception e) {
            agregarResultado("ERROR probando palabra: " + e.getMessage());
        }
    }
    
    private void mostrarDetalles() {
        if (automatas == null || automatas.isEmpty()) {
            agregarResultado("No hay autómatas cargados.");
            return;
        }
        
        agregarResultado("\nDETALLE COMPLETO DE LOS AUTÓMATAS");
        for (Automata automata : automatas) {
            agregarResultado("\n*--- " + automata.getNombre() + " ---*");
            agregarResultado("Estados: " + automata.getEstados());
            agregarResultado("Alfabeto: " + automata.getAlfabeto());
            agregarResultado("Estado inicial: " + automata.getEstadoInicial());
            agregarResultado("Estados finales: " + automata.getEstadosFinales());
           
            // verifica si es afd o afnd
            if (automata.esAFND()) {
                agregarResultado("Tipo: AFND (Autómata Finito No Determinista)");
                List<String> transicionesAFND = automata.obtenerTransicionesAFND();
                if (!transicionesAFND.isEmpty()) {
                    agregarResultado("Transiciones no deterministas:");
                    for (String transicion : transicionesAFND) {
                        agregarResultado("  • " + transicion);
                    }
                }
            } else {
                agregarResultado("Tipo: AFD (Autómata Finito Determinista)");
            }
            
            // muestra las transiciones
            List<String> todasTransiciones = automata.obtenerTodasLasTransiciones();
            if (!todasTransiciones.isEmpty()) {
                agregarResultado("Transiciones:");
                for (String transicion : todasTransiciones) {
                    agregarResultado("  • " + transicion);
                }
            } else {
                agregarResultado("Transiciones: Ninguna");
            }
            
            // Mostrar transiciones faltantes si no esta completo
            if (!automata.estaCompleto()) {
                List<String> transicionesFaltantes = automata.obtenerTransicionesFaltantes();
                if (!transicionesFaltantes.isEmpty()) {
                    agregarResultado("Transiciones faltantes:");
                    for (String transicion : transicionesFaltantes) {
                        agregarResultado("  • " + transicion);
                    }
                }
            }
            
            // Mostrar validaciones
            List<String> validaciones = automata.validar();
            if (!validaciones.isEmpty()) {
                agregarResultado("Problemas: " + String.join(", ", validaciones));
            }
        }
        agregarResultado("\n" + "=".repeat(50));
    }
    
    private void limpiarResultado() {
        textoResultado.setText("");
    }
    
    //para exportar los resultados
    private void exportarResultados() {
        if (textoResultado.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hay resultados para exportar.",
                "Exportar",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar resultados");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos TXT", "txt"));
        fileChooser.setCurrentDirectory(new File("."));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = fileChooser.getSelectedFile();
                // Asegurar extensión .txt
                if (!archivo.getName().toLowerCase().endsWith(".txt")) {
                    archivo = new File(archivo.getAbsolutePath() + ".txt");
                }
                
                try (PrintWriter writer = new PrintWriter(archivo)) {
                    writer.write(textoResultado.getText());
                    agregarResultado("\nResultados exportados a: " + archivo.getName());
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error exportando resultados: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void agregarResultado(String mensaje) {
        textoResultado.append(mensaje + "\n");
        textoResultado.setCaretPosition(textoResultado.getDocument().getLength());
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new AutomataApp().setVisible(true);
        });
    }
}
-------------------------------------------------------------------------------------------
Clase Automata:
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

----------------------------------------------------------------------------------
Clase LectorAutomata:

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
