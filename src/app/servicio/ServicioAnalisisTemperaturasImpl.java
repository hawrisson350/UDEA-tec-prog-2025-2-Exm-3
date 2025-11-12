
package app.servicio;

import app.dto.ExtremosDTO;
import app.dto.PromedioCiudadDTO;
import app.interfaces.Contratos;
import app.modelo.RegistroTemperatura;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ServicioAnalisisTemperaturasImpl implements Contratos.ServicioAnalisisTemperaturas {
    private final List<RegistroTemperatura> registros;

    public ServicioAnalisisTemperaturasImpl(Contratos.RepositorioTemperaturas repo){
        this.registros = new ArrayList<RegistroTemperatura>(repo.obtenerTodos());
    }

    public Map<String, Double> procesar(){
        return registros.stream()
                .collect(Collectors.groupingBy(RegistroTemperatura::getCiudad,
                        Collectors.averagingDouble(RegistroTemperatura::getTemperatura)));
    }

    public List<RegistroTemperatura> filtrar(LocalDate inicio, LocalDate fin){
        return registros.stream()
                .filter(r -> !r.getFecha().isBefore(inicio) && !r.getFecha().isAfter(fin)) // filter()
                .collect(Collectors.<RegistroTemperatura>toList()); // collect()
    }

    public Map<String, Double> mapear(List<RegistroTemperatura> filtrados){
        return filtrados.stream() // procesar()
                .collect(Collectors.groupingBy(RegistroTemperatura::getCiudad, // collect()
                        Collectors.averagingDouble(RegistroTemperatura::getTemperatura)));
    }

    public List<PromedioCiudadDTO> ordenar(Map<String, Double> promedios){
        List<PromedioCiudadDTO> lista = new ArrayList<PromedioCiudadDTO>();
        for (Map.Entry<String, Double> e : promedios.entrySet()){
            lista.add(new PromedioCiudadDTO(e.getKey(), e.getValue()));
        }
        Collections.sort(lista, new Comparator<PromedioCiudadDTO>(){
            public int compare(PromedioCiudadDTO a, PromedioCiudadDTO b){
                return Double.compare(b.getPromedio(), a.getPromedio());
            }
        });
        return lista; // sorted()
    }

    public List<PromedioCiudadDTO> colectar(List<PromedioCiudadDTO> ordenados){
        return new ArrayList<PromedioCiudadDTO>(ordenados); // collect()
    }

    public ExtremosDTO extremosPorFecha(LocalDate fecha){
        Optional<RegistroTemperatura> max = registros.stream()
                .filter(r -> r.getFecha().equals(fecha))
                .max(Comparator.comparingDouble(RegistroTemperatura::getTemperatura));
        Optional<RegistroTemperatura> min = registros.stream()
                .filter(r -> r.getFecha().equals(fecha))
                .min(Comparator.comparingDouble(RegistroTemperatura::getTemperatura));
        if (max.isPresent() && min.isPresent()){
            return new ExtremosDTO(max.get().getCiudad(), max.get().getTemperatura(),
                    min.get().getCiudad(), min.get().getTemperatura());
        }
        return new ExtremosDTO(null, Double.NaN, null, Double.NaN);
    }
}
