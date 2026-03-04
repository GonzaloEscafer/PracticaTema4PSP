package es.studium.FTP;

import java.awt.*;
import javax.swing.*;

public class VistaFTP extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Campos de texto 
    public JTextField txtServidor = new JTextField();
    public JTextField txtUsuario = new JTextField();
    public JTextField txtDirectorioRaiz = new JTextField();
    public JTextField txtArbolDirectoriosConstruido = new JTextField();
    public JTextField txtActualizarArbol = new JTextField();

    // Botones
    public JButton btnCargar = new JButton("Subir fichero");
    public JButton btnDescargar = new JButton("Descargar fichero");
    public JButton btnBorrarFic = new JButton("Eliminar fichero");
    public JButton btnRenombrarFic = new JButton("Renombrar fichero");
    public JButton btnCreaDir = new JButton("Crear carpeta");
    public JButton btnDelDir = new JButton("Eliminar carpeta");
    public JButton btnRenombrarDir = new JButton("Renombrar carpeta");
    public JButton btnAtras = new JButton("Volver atrás");
    public JButton btnSalir = new JButton("Salir");

    // Lista y modelo
    public JList<String> listaDirec = new JList<String>();
    public DefaultListModel<String> modeloLista = new DefaultListModel<String>();

    public VistaFTP() {
        super("CLIENTE FTP");
        getContentPane().setLayout(null);
        listaDirec.setModel(modeloLista);

        // Configuración de campos
        txtServidor.setEditable(false);
        txtUsuario.setEditable(false);
        txtDirectorioRaiz.setEditable(false);
        txtArbolDirectoriosConstruido.setEditable(false);
        txtActualizarArbol.setEditable(false);

        
        JPanel panelBotones = new JPanel(new GridLayout(0, 1, 5, 5));
        panelBotones.add(btnCargar);
        panelBotones.add(btnDescargar);
        panelBotones.add(btnBorrarFic);
        panelBotones.add(btnRenombrarFic);
        panelBotones.add(btnCreaDir);
        panelBotones.add(btnDelDir);
        panelBotones.add(btnRenombrarDir);
        panelBotones.add(btnAtras);
        panelBotones.add(btnSalir);
        panelBotones.setBounds(10, 65, 160, 420);
        getContentPane().add(panelBotones);

        // lista de carpetas
        listaDirec.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaDirec.setForeground(Color.BLUE);
        JScrollPane scroll = new JScrollPane(listaDirec);
        scroll.setBounds(180, 65, 305, 420);
        getContentPane().add(scroll);

        // Posicionamiento de etiquetas y campos de texto
        txtServidor.setBounds(10, 5, 475, 25);
        txtUsuario.setBounds(10, 35, 230, 25);
        txtDirectorioRaiz.setBounds(255, 35, 230, 25);
        txtArbolDirectoriosConstruido.setBounds(10, 495, 475, 25);
        txtActualizarArbol.setBounds(10, 525, 475, 25);

        getContentPane().add(txtServidor);
        getContentPane().add(txtUsuario);
        getContentPane().add(txtDirectorioRaiz);
        getContentPane().add(txtArbolDirectoriosConstruido);
        getContentPane().add(txtActualizarArbol);

        setSize(515, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}