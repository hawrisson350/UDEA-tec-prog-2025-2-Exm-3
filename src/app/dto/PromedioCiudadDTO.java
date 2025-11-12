
package app.dto;
public class PromedioCiudadDTO {
    private final String ciudad;
    private final double promedio;
    public PromedioCiudadDTO(String ciudad, double promedio){
        this.ciudad = ciudad; this.promedio = promedio;
    }
    public String getCiudad(){ return ciudad; }
    public double getPromedio(){ return promedio; }
}
