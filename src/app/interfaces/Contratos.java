
package app.interfaces;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import app.dto.ExtremosDTO;
import app.dto.PromedioCiudadDTO;
import app.modelo.RegistroTemperatura;

public interface Contratos {
    interface RepositorioTemperaturas {
        List<RegistroTemperatura> obtenerTodos();
    }
    interface ServicioAnalisisTemperaturas {
        Map<String, Double> procesar();
        List<RegistroTemperatura> filtrar(LocalDate inicio, LocalDate fin);
        Map<String, Double> mapear(List<RegistroTemperatura> filtrados);
        List<PromedioCiudadDTO> ordenar(Map<String, Double> promedios);
        List<PromedioCiudadDTO> colectar(List<PromedioCiudadDTO> ordenados);
        ExtremosDTO extremosPorFecha(LocalDate fecha);
    }
}
