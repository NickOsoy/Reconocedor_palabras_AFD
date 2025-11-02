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