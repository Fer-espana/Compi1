/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author ferna
 */


import servicios.AnalizadorService;
import Clases.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.nio.file.*;
import java.io.IOException;
import java.util.List;

public class EditorFrame extends JFrame {

  // UI
  private final JTextArea areaEntrada = new JTextArea();
  private final JTextArea areaReporte = new JTextArea();
  private final JLabel imagenSalida = new JLabel("", SwingConstants.CENTER);
  private final JComboBox<String> cbAutomatas = new JComboBox<>();
  private final JTextField tfCadena = new JTextField(20);

  // estado
  private Path archivoActual = null;
  private final AnalizadorService service = new AnalizadorService();

  public EditorFrame(){
    super("AUTOMATALAB");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1150, 750);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    // ==== Top bar (Archivo | Reportes | Ejecutar) ====
    var top = new JPanel(new BorderLayout());
    top.add(new JLabel("  AUTOMATALAB", SwingConstants.LEFT), BorderLayout.WEST);

    var barra = new JToolBar();
    barra.setFloatable(false);
    JButton bArchivo = new JButton("ARCHIVO");
    JButton bReportes = new JButton("REPORTES");
    JButton bEjecutar = new JButton("EJECUTAR");
    barra.add(bArchivo); barra.add(bReportes); barra.add(bEjecutar);
    top.add(barra, BorderLayout.CENTER);
    add(top, BorderLayout.NORTH);

    // ==== Panel izquierdo (Nuevo / Abrir / Guardar) ====
    var lateral = new JPanel();
    lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
    lateral.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    JButton btnNuevo  = new JButton("Nuevo");
    JButton btnAbrir  = new JButton("Abrir");
    JButton btnGuardar= new JButton("Guardar");
    lateral.add(btnNuevo); lateral.add(Box.createVerticalStrut(6));
    lateral.add(btnAbrir); lateral.add(Box.createVerticalStrut(6));
    lateral.add(btnGuardar);
    add(lateral, BorderLayout.WEST);

    // ==== Centro: Entrada | Reporte ====
    var centro = new JPanel(new GridLayout(1,2,10,10));
    var pEntrada = withTitled(new JScrollPane(areaEntrada), "ENTRADA");
    var pReporte = withTitled(new JScrollPane(areaReporte), "REPORTE");
    areaEntrada.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
    areaReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
    centro.add(pEntrada); centro.add(pReporte);
    centro.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    add(centro, BorderLayout.CENTER);

    // ==== Abajo: Salida (imagen Graphviz) + Ejecutar ====
    var abajo = new JPanel(new BorderLayout());
    // barra de ejecutar con combo + cadena
    var ejecutarBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    ejecutarBar.add(new JLabel("Automata:"));
    ejecutarBar.add(cbAutomatas);
    ejecutarBar.add(new JLabel("Cadena:"));
    ejecutarBar.add(tfCadena);
    JButton btnValidar = new JButton("Validar");
    ejecutarBar.add(btnValidar);
    abajo.add(ejecutarBar, BorderLayout.NORTH);

    var salidaPanel = withTitled(new JScrollPane(imagenSalida), "SALIDA");
    abajo.add(salidaPanel, BorderLayout.CENTER);
    add(abajo, BorderLayout.SOUTH);
    ((BorderLayout)getLayout()).setVgap(8);

    // ==== Acciones ====
    btnNuevo.addActionListener(this::doNuevo);
    btnAbrir.addActionListener(this::doAbrir);
    btnGuardar.addActionListener(this::doGuardar);
    bEjecutar.addActionListener(e -> doEjecutarParse());
    btnValidar.addActionListener(e -> doValidarSeleccionado());
    bReportes.addActionListener(e -> mostrarTokensYErroresEnReporte());

    // shortcut: Ctrl+E para ejecutar
    areaEntrada.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control E"), "RUN");
    areaEntrada.getActionMap().put("RUN", new AbstractAction(){ public void actionPerformed(ActionEvent e){ doEjecutarParse(); }});
  }

  private JPanel withTitled(JComponent comp, String title){
    var p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(comp, BorderLayout.CENTER);
    return p;
  }

  private void doNuevo(ActionEvent e){
    areaEntrada.setText("");
    areaReporte.setText("");
    imagenSalida.setIcon(null);
    archivoActual = null;
    cbAutomatas.removeAllItems();
    Registro.clear();
  }

  private void doAbrir(ActionEvent e){
    JFileChooser ch = new JFileChooser();
    ch.setFileFilter(new FileNameExtensionFilter("Archivos ATM (*.atm, *.txt)", "atm", "txt"));
    if (ch.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
      try{
        archivoActual = ch.getSelectedFile().toPath();
        String texto = Files.readString(archivoActual);
        areaEntrada.setText(texto);
        setTitle("AUTOMATALAB - " + archivoActual.getFileName());
      }catch(IOException ex){ showErr("No se pudo abrir: "+ex.getMessage()); }
    }
  }

  private void doGuardar(ActionEvent e){
    try{
      if (archivoActual==null){
        JFileChooser ch = new JFileChooser();
        ch.setFileFilter(new FileNameExtensionFilter("Archivo ATM (*.atm)","atm"));
        if (ch.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        Path p = ch.getSelectedFile().toPath();
        if (!p.toString().toLowerCase().endsWith(".atm")) p = p.resolveSibling(p.getFileName()+".atm");
        archivoActual = p;
      }
      Files.writeString(archivoActual, areaEntrada.getText());
      setTitle("AUTOMATALAB - " + archivoActual.getFileName());
    }catch(IOException ex){ showErr("No se pudo guardar: "+ex.getMessage()); }
  }

  /** Ejecuta análisis (scanner+parser), llena Registro y ComboBox. */
  private void doEjecutarParse(){
    try{
      service.parsear(areaEntrada.getText());
      // llenar combo
      cbAutomatas.removeAllItems();
      for (String n : Registro.nombres()) cbAutomatas.addItem(n);
      areaReporte.setText("Cargados: " + Registro.nombres());
      // si hay AFD/AP, renderiza el primero por defecto
      if (cbAutomatas.getItemCount()>0) {
        cbAutomatas.setSelectedIndex(0);
        imagenSalida.setIcon(null);
      }
    }catch(Exception ex){
      showErr("Error al ejecutar: "+ex.getMessage());
    }
  }

  /** Ejecuta sobre el automata seleccionado y muestra la imagen generada. */
  private void doValidarSeleccionado(){
    String nombre = (String) cbAutomatas.getSelectedItem();
    if (nombre==null){ showErr("No hay autómatas cargados."); return; }
    String cad = tfCadena.getText();
    Automata a = Registro.get(nombre);
    Path out = Paths.get("reportes");
    try {
      Path img;
      if (a instanceof AFD afd){
        // imagen AFD con panel izquierdo
        img = service.renderAFD(afd, out);
      } else if (a instanceof AP ap){
        // imagen de EJECUCIÓN (con tabla Entrada/Pila y camino resaltado)
        if (cad==null || cad.isEmpty()){ showErr("Ingresa una cadena para el AP."); return; }
        img = service.renderAPRun(ap, cad, out);
      } else {
        showErr("Tipo de autómata no soportado: "+a.tipo());
        return;
      }
      setImage(img);
    } catch (Exception ex) {
      showErr("No se pudo generar la imagen: "+ex.getMessage());
    }
  }

  private void mostrarTokensYErroresEnReporte(){
    // Si generaste reportes en HTML puedes abrirlos; aquí mostramos un recordatorio rápido
    areaReporte.append("\n-- Reportes --\nTokens: reportes/tokens.html\nErrores: reportes/errores.html\n");
  }

  private void setImage(Path img){
    ImageIcon ic = new ImageIcon(img.toString());
    // opcional: escalar a ancho del panel
    Image scaled = ic.getImage().getScaledInstance(imagenSalida.getWidth(), -1, Image.SCALE_SMOOTH);
    imagenSalida.setIcon(new ImageIcon(scaled));
  }

  private void showErr(String s){ JOptionPane.showMessageDialog(this, s, "Error", JOptionPane.ERROR_MESSAGE); }

  // Main
  public static void main(String[] args){ SwingUtilities.invokeLater(() -> new EditorFrame().setVisible(true)); }
}
