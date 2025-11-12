
package app;

import app.interfaces.Contratos;
import app.repositorio.RepositorioCsvTemperaturas;
import app.servicio.ServicioAnalisisTemperaturasImpl;
import app.ui.VentanaPrincipal;

import javax.swing.*;

public class Main {

    private static final String PATRON_FECHA = "dd/MM/yyyy";
    private static final String RUTA_CSV = "data/temperaturas_app.csv";
    private static final String DELIMITADOR_CSV = ",";

    public static void main(String[] args) {
        Contratos.RepositorioTemperaturas repo = new RepositorioCsvTemperaturas(
            RUTA_CSV,
            PATRON_FECHA,
            DELIMITADOR_CSV
        );
        final Contratos.ServicioAnalisisTemperaturas servicio = new ServicioAnalisisTemperaturasImpl(repo);

        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                new VentanaPrincipal(servicio).setVisible(true);
            }
        });
    }
}
