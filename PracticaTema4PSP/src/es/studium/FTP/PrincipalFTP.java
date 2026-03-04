package es.studium.FTP;

public class PrincipalFTP {
    public static void main(String[] args) {
        VistaFTP vista = new VistaFTP();
        ModeloFTP modelo = new ModeloFTP();
        new ControladorFTP(vista, modelo);
    }
}