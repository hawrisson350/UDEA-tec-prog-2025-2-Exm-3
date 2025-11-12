
package app.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.*;

public class PanelGraficoBarras extends JPanel {
    // Datos: ciudad -> valor promedio
    private LinkedHashMap<String, Double> datos = new LinkedHashMap<String, Double>();
    private final int margen = 60;
    private final int altoEjes = 40;

    public PanelGraficoBarras(){
        setPreferredSize(new Dimension(1000, 600));
        setBackground(Color.WHITE);
    }

    public void setDatosPromedios(Map<String, Double> promedios){
        datos.clear();
        if (promedios != null){
            // Mantener orden alfabético por ciudad
            java.util.List<String> orden = new java.util.ArrayList<String>(promedios.keySet());
            java.util.Collections.sort(orden);
            for (String c : orden){
                datos.put(c, promedios.get(c));
            }
        }
        repaint();
    }

    private Color colorParaCiudad(String ciudad){
        // Color pseudo-aleatorio estable basado en hash del nombre de la ciudad
        int h = (ciudad == null ? 0 : ciudad.hashCode());
        java.util.Random rnd = new java.util.Random(h);
        int r = 60 + rnd.nextInt(171); // 60..230
        int g = 60 + rnd.nextInt(171);
        int b = 60 + rnd.nextInt(171);
        return new Color(r, g, b);
    }

    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        java.util.List<String> categorias = new java.util.ArrayList<String>(datos.keySet());
        double max = 0;
        for (Double v : datos.values()){
            if (v != null) max = Math.max(max, v.doubleValue());
        }
        if (max <= 0) max = 1;

        int width = getWidth();
        int height = getHeight();
        int ejeX0 = margen;
        int ejeY0 = height - margen;
        int anchoGraf = width - 2*margen;
        int altoGraf = height - margen - altoEjes;

        // Ejes
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(ejeX0, ejeY0, ejeX0 + anchoGraf, ejeY0); // X
        g2.drawLine(ejeX0, ejeY0, ejeX0, ejeY0 - altoGraf);  // Y
        g2.drawString("°C", ejeX0 - 20, ejeY0 - altoGraf - 5);

        int nCat = categorias.size();
        if (nCat == 0) return;

        int espacioCat = anchoGraf / nCat;
        int anchoBarra = Math.max(18, (int)(espacioCat * 0.5));

        // Líneas guía y etiquetas Y
        g2.setColor(new Color(200,200,200));
        for (int i=0; i<=5; i++){
            int y = (int)(ejeY0 - (altoGraf * (i/5.0)));
            g2.drawLine(ejeX0, y, ejeX0 + anchoGraf, y);
            String lab = String.format(java.util.Locale.ROOT, "%.1f", max * (i/5.0));
            g2.setColor(Color.GRAY);
            g2.drawString(lab, 10, y+5);
            g2.setColor(new Color(200,200,200));
        }

        // Barras
        for (int c=0; c<nCat; c++){
            String ciudad = categorias.get(c);
            Double val = datos.get(ciudad);
            if (val == null) continue;

            int xBase = ejeX0 + c * espacioCat + (int)(espacioCat*0.25);
            int hBar = (int) Math.round((val.doubleValue() / max) * (altoGraf-10));
            int x = xBase;
            int y = ejeY0 - hBar;

            g2.setColor(colorParaCiudad(ciudad));
            g2.fillRect(x, y, anchoBarra, hBar);

            // Borde y etiquetas
            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, anchoBarra, hBar);
            g2.drawString(ciudad, xBase - 5, ejeY0 + 15);
        }
    }
}
