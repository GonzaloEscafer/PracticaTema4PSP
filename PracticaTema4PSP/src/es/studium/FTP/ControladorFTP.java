package es.studium.FTP;

import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import org.apache.commons.net.ftp.*;

public class ControladorFTP {
    private VistaFTP vista;
    private ModeloFTP modelo;

    public ControladorFTP(VistaFTP vista, ModeloFTP modelo) {
        this.vista = vista;
        this.modelo = modelo;
        conectarYListar();
        asignarListeners();
    }

    private void conectarYListar() {
        try {
            if (modelo.conectar()) {
                vista.txtServidor.setText("Servidor FTP: " + modelo.servidor);
                vista.txtUsuario.setText("Usuario: " + modelo.user);
                refrescarLista(modelo.direcInicial);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al conectar con el servidor.");
        }
    }

    private void asignarListeners() {
        // doble click
        vista.listaDirec.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selec = vista.listaDirec.getSelectedValue();
                    if (selec != null && selec.startsWith("(DIR)")) {
                        try {
                            modelo.cliente.changeWorkingDirectory(selec.replace("(DIR) ", ""));
                            modelo.direcSelec = modelo.cliente.printWorkingDirectory();
                            refrescarLista(modelo.direcSelec);
                        } catch (IOException ex) { ex.printStackTrace(); }
                    }
                }
            }
        });

        // volver atrás
        vista.btnAtras.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    modelo.cliente.changeToParentDirectory();
                    modelo.direcSelec = modelo.cliente.printWorkingDirectory();
                    refrescarLista(modelo.direcSelec);
                } catch (IOException ex) { ex.printStackTrace(); }
            }
        });

        // renombrar ficheros
        vista.btnRenombrarFic.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selec = vista.listaDirec.getSelectedValue();
                if (selec != null && selec.startsWith("(DIR)")) {
                    JOptionPane.showMessageDialog(null, "Error: Seleccione una fichero'.");
                } else if (selec != null) {
                    ejecutarRenombrado(selec);
                }
            }
        });

        // renombrar carpetas
        vista.btnRenombrarDir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selec = vista.listaDirec.getSelectedValue();
                if (selec != null && !selec.startsWith("(DIR)")) {
                    JOptionPane.showMessageDialog(null, "Error: Seleccione una carpeta'.");
                } else if (selec != null) {
                    ejecutarRenombrado(selec.replace("(DIR) ", ""));
                }
            }
        });

     // eliminar carpeta
        vista.btnDelDir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //Obtenemos el elemento seleccionado 
                String seleccionado = vista.listaDirec.getSelectedValue();

                // Validar si no hay nada seleccionado
                if (seleccionado == null) {
                    JOptionPane.showMessageDialog(null, "ERROR: Debe seleccionar una carpeta.");
                } 
                // Seleccionar un fichero e intentar eliminar carpeta 
                else if (!seleccionado.startsWith("(DIR)")) {
                    JOptionPane.showMessageDialog(null, "ERROR: Debe seleccionar una carpeta..");
                } 
                else {
                    // Limpiamos el nombre para el servidor (quitamos el prefijo "(DIR) ")
                    String nombreCarpetaReal = seleccionado.replace("(DIR) ", "");

                    // Confirmación 
                    int confirmacion = JOptionPane.showConfirmDialog(null, 
                        "¿Está seguro de que desea eliminar la carpeta '" + nombreCarpetaReal + "'?\n" , 
                        "Confirmar borrado de carpeta", JOptionPane.YES_NO_OPTION);

                    if (confirmacion == JOptionPane.YES_OPTION) {
                        try {
                            // Intentamos borrar la carpeta en el servidor
                            if (modelo.cliente.removeDirectory(nombreCarpetaReal)) {
                                String msg = "Carpeta '" + nombreCarpetaReal + "' eliminada correctamente.";
                                vista.txtArbolDirectoriosConstruido.setText(msg);
                                
                                // Refrescamos la lista automáticamente
                                refrescarLista(modelo.direcSelec);
                            } else {
                                // El servidor FTP suele fallar si la carpeta tiene archivos dentro
                                JOptionPane.showMessageDialog(null, 
                                    "No se pudo eliminar la carpeta. Asegúrese de que está vacía y tiene permisos.");
                            }
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(null, "Error en el servidor: " + ex.getMessage());
                        }
                    }
                }
            }
        });

        // crear carpeta
        vista.btnCreaDir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombre = JOptionPane.showInputDialog(null, "Nombre del nuevo directorio:");
                if (nombre != null && !nombre.trim().isEmpty()) {
                    try {
                        if (modelo.cliente.makeDirectory(nombre.trim())) {
                            refrescarLista(modelo.direcSelec);
                        }
                    } catch (IOException ex) { ex.printStackTrace(); }
                }
            }
        });

        // subir fichero
        vista.btnCargar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser f = new JFileChooser();
                if (f.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    try (InputStream in = new FileInputStream(f.getSelectedFile())) {
                        modelo.cliente.setFileType(FTP.BINARY_FILE_TYPE);
                        if (modelo.cliente.storeFile(f.getSelectedFile().getName(), in)) {
                            refrescarLista(modelo.direcSelec);
                        }
                    } catch (IOException ex) { ex.printStackTrace(); }
                }
            }
        });
     // eliminar fichero
        vista.btnBorrarFic.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Obtenemos el elemento seleccionado
                String seleccionado = vista.listaDirec.getSelectedValue();

                // Validar si no hay nada seleccionado
                if (seleccionado == null) {
                    JOptionPane.showMessageDialog(null, "ERROR: Seleccione un fichero.");
                } 
                // Seleccionar un directorio e intentar eliminar fichero 
                else if (seleccionado.startsWith("(DIR)")) {
                    JOptionPane.showMessageDialog(null, "ERROR: Seleccione un fichero.");
                } 
                else {
                    // Confirmación
                    int confirmacion = JOptionPane.showConfirmDialog(null, 
                        "¿Está seguro de que desea eliminar el fichero '" + seleccionado + "'?", 
                        "Confirmar borrado", JOptionPane.YES_NO_OPTION);

                    if (confirmacion == JOptionPane.YES_OPTION) {
                        try {
                            // El método deleteFile de FTPClient solo borra ficheros, no carpetas
                            if (modelo.cliente.deleteFile(seleccionado)) {
                                String msg = "Fichero '" + seleccionado + "' eliminado correctamente.";
                                vista.txtArbolDirectoriosConstruido.setText(msg);
                                vista.txtActualizarArbol.setText("Refrescando lista...");
                                
                                // Actualizamos la vista
                                refrescarLista(modelo.direcSelec);
                            } else {
                                JOptionPane.showMessageDialog(null, "No se pudo eliminar el fichero. Compruebe los permisos.");
                            }
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        });
     // descargar fichero
        vista.btnDescargar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Obtenemos lo que el usuario ha seleccionado en la lista
                String seleccionado = vista.listaDirec.getSelectedValue();
                
                // Si no hay nada seleccionado o es un directorio
                if (seleccionado == null) {
                    JOptionPane.showMessageDialog(null, "Debe seleccionar un fichero para descargar.");
                } else if (seleccionado.startsWith("(DIR)")) {
                    JOptionPane.showMessageDialog(null, "Error: Seleccione un fichero.");
                } else {
                    // Si es un fichero válido, procedemos
                    JFileChooser f = new JFileChooser();
                    f.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                    f.setDialogTitle("Selecciona la carpeta donde descargar el fichero");
                    
                    int returnVal = f.showDialog(null, "Descargar aquí");
                    if (returnVal == JFileChooser.APPROVE_OPTION) {
                        File carpetaDestino = f.getSelectedFile();
                        // Construimos la ruta completa en el PC local
                        String rutaLocalCompleta = carpetaDestino.getAbsolutePath() + File.separator + seleccionado;
                        
                        try {
                            // Importante: Establecer tipo binario para que no se corrompan los archivos
                            modelo.cliente.setFileType(org.apache.commons.net.ftp.FTP.BINARY_FILE_TYPE);
                            
                            // salida hacia el disco duro
                            BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(rutaLocalCompleta));
                            
                            // El método retrieveFile hace la descarga
                            if (modelo.cliente.retrieveFile(seleccionado, out)) {
                                String msg = "Fichero '" + seleccionado + "' descargado con éxito.";
                                JOptionPane.showMessageDialog(null, msg);
                                vista.txtActualizarArbol.setText(msg);
                            } else {
                                JOptionPane.showMessageDialog(null, "No se pudo descargar el fichero.");
                            }
                            out.close(); // Cerramos el stream
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(null, "Error" + ex.getMessage());
                        }
                    }
                }
            }
        });

        // SALIR
        vista.btnSalir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try { modelo.cliente.disconnect(); } catch (IOException ex) {}
                System.exit(0);
            }
        });
    }

    private void ejecutarRenombrado(String antiguo) {
        String nuevo = JOptionPane.showInputDialog(null, "Introduzca nuevo nombre:", antiguo);
        if (nuevo != null && !nuevo.trim().isEmpty()) {
            try {
                if (modelo.cliente.rename(antiguo, nuevo.trim())) {
                    refrescarLista(modelo.direcSelec);
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void refrescarLista(String path) throws IOException {
        vista.modeloLista.clear();
        vista.txtDirectorioRaiz.setText("DIRECTORIO ACTUAL: " + path);
        FTPFile[] files = modelo.cliente.listFiles();
        for (FTPFile f : files) {
            String nom = f.getName();
            if (!nom.equals(".") && !nom.equals("..")) {
                if (f.isDirectory()) nom = "(DIR) " + nom;
                vista.modeloLista.addElement(nom);
            }
        }
        vista.txtActualizarArbol.setText("Lista actualizada.");
    }
}