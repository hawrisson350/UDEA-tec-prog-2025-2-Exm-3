
package app.repositorio;

import app.dto.EntradaRegistroDTO;
import app.interfaces.Contratos;
import app.modelo.RegistroTemperatura;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCsvTemperaturas implements Contratos.RepositorioTemperaturas {
    private final String ruta;
    private final DateTimeFormatter fmt;
    private final String delimitador;
    // Siempre asumimos que el CSV tiene encabezado y que está en UTF-8.

    public RepositorioCsvTemperaturas(String ruta, String patronFecha, String delimitador){
        this.ruta = ruta;
        this.fmt = DateTimeFormatter.ofPattern(patronFecha);
        this.delimitador = delimitador;
    }

    public List<RegistroTemperatura> obtenerTodos(){
        List<RegistroTemperatura> lista = new ArrayList<RegistroTemperatura>();
        // Leemos el archivo siempre en UTF-8 y asumimos que la primera línea es el encabezado.
        try(BufferedReader br = Files.newBufferedReader(Paths.get(ruta), StandardCharsets.UTF_8)){
            String linea;
            boolean primeraLinea = true;
            while((linea = br.readLine()) != null){
                String l = linea.trim();
                if (l.isEmpty()) continue;

                if (primeraLinea){
                    primeraLinea = false; // saltamos el encabezado
                    continue;
                }

                String[] p = l.split(delimitador);
                if (p.length < 3) continue; // línea inválida

                try{
                    EntradaRegistroDTO dto = new EntradaRegistroDTO(p[0], p[1], p[2]);
                    String ciudad = dto.getCiudad().trim();
                    LocalDate fecha = LocalDate.parse(dto.getFecha().trim(), fmt);
                    double temp = Double.parseDouble(dto.getTemperatura().trim().replace(',', '.'));
                    lista.add(new RegistroTemperatura(ciudad, fecha, temp));
                } catch(RuntimeException ex){
                    // ignorar línea inválida (fecha o número mal formados)
                }
            }
        } catch(IOException e){
            System.err.println("Error leyendo CSV: " + e.getMessage());
        }
        return lista;
    }
}
