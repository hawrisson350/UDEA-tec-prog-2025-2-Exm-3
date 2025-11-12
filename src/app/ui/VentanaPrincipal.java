
package app.ui;

import app.interfaces.Contratos;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class VentanaPrincipal extends JFrame {
    private final JSpinner spInicio = new JSpinner(new SpinnerDateModel());
    private final JSpinner spFin = new JSpinner(new SpinnerDateModel());
    private final JSpinner spFechaEspecifica = new JSpinner(new SpinnerDateModel());

    private final PanelGraficoBarras panelGrafico = new PanelGraficoBarras();
    private final Contratos.ServicioAnalisisTemperaturas servicio;

    public VentanaPrincipal(Contratos.ServicioAnalisisTemperaturas servicio){
        super("Analizador de Temperaturas");
        this.servicio = servicio;

        spInicio.setEditor(new JSpinner.DateEditor(spInicio, "dd/MM/yyyy"));
        spFin.setEditor(new JSpinner.DateEditor(spFin, "dd/MM/yyyy"));
        spFechaEspecifica.setEditor(new JSpinner.DateEditor(spFechaEspecifica, "dd/MM/yyyy"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5,5,5,5);
        gc.gridx=0; gc.gridy=0; gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Fecha inicio:"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.LINE_START; form.add(spInicio, gc);
        gc.gridx=0; gc.gridy=1; gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Fecha fin:"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.LINE_START; form.add(spFin, gc);
        gc.gridx=0; gc.gridy=2; gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Fecha específica:"), gc);
        gc.gridx=1; gc.anchor=GridBagConstraints.LINE_START; form.add(spFechaEspecifica, gc);

        JButton btnGraficar = new JButton("Graficar Rango");
        btnGraficar.addActionListener(new AbstractAction(){
            public void actionPerformed(ActionEvent e){ onGraficar(); }
        });
        JButton btnExtremos = new JButton("Temp. extremas por Fecha");
        btnExtremos.addActionListener(new AbstractAction(){
            public void actionPerformed(ActionEvent e){ onExtremos(); }
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnGraficar);
        botones.add(btnExtremos);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(botones, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(panelGrafico, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private LocalDate toLocalDate(Date d){
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void onGraficar(){
        try {
            LocalDate inicio = toLocalDate((Date) spInicio.getValue());
            LocalDate fin = toLocalDate((Date) spFin.getValue());
            if (fin.isBefore(inicio)) { LocalDate t = inicio; inicio = fin; fin = t; }

            // Solo promedios por ciudad para el rango seleccionado
            java.util.List<app.modelo.RegistroTemperatura> filtrados = servicio.filtrar(inicio, fin);
            if (filtrados == null || filtrados.isEmpty()){
                // limpiar gráfico y avisar al usuario
                panelGrafico.setDatosPromedios(java.util.Collections.emptyMap());
                JOptionPane.showMessageDialog(this,
                        "No hay datos para el rango seleccionado.",
                        "Sin datos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            java.util.Map<String, Double> promedios = servicio.mapear(filtrados);
            panelGrafico.setDatosPromedios(promedios);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(this, "Error al graficar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExtremos(){
        try {
            LocalDate fecha = toLocalDate((Date) spFechaEspecifica.getValue());
            app.dto.ExtremosDTO extremos = servicio.extremosPorFecha(fecha);
            if (extremos.getCiudadMax() != null){
                JOptionPane.showMessageDialog(this,
                        String.format("Más calurosa: %s (%.2f°C)\nMás fría: %s (%.2f°C)",
                                extremos.getCiudadMax(), extremos.getTempMax(),
                                extremos.getCiudadMin(), extremos.getTempMin()),
                        "Extremos", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No hay datos para la fecha indicada.",
                        "Extremos", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(this, "Error al calcular extremos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
