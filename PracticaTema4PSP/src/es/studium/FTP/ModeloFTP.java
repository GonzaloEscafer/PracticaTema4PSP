package es.studium.FTP;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import java.io.IOException;

public class ModeloFTP {
    public FTPClient cliente = new FTPClient();
    public String servidor = "127.0.0.1";
    public String user = "Gonzalo";
    public String pasw = "Studium";
    public String direcInicial = "/";
    public String direcSelec = direcInicial;
    public String ficheroSelec = "";

    public boolean conectar() throws IOException {
        cliente.connect(servidor);
        cliente.enterLocalPassiveMode();
        return cliente.login(user, pasw);
    }

    public FTPFile[] obtenerFicheros(String directorio) throws IOException {
        return cliente.listFiles(directorio);
    }
}