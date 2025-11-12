
package app.dto;
public class EntradaRegistroDTO {
    private final String ciudad;
    private final String fecha;
    private final String temperatura;
    public EntradaRegistroDTO(String ciudad, String fecha, String temperatura){
        this.ciudad = ciudad; this.fecha = fecha; this.temperatura = temperatura;
    }
    public String getCiudad(){ return ciudad; }
    public String getFecha(){ return fecha; }
    public String getTemperatura(){ return temperatura; }
}
