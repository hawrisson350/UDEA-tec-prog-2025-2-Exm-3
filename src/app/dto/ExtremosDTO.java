
package app.dto;
public class ExtremosDTO {
    private final String ciudadMax;
    private final double tempMax;
    private final String ciudadMin;
    private final double tempMin;
    public ExtremosDTO(String ciudadMax, double tempMax, String ciudadMin, double tempMin){
        this.ciudadMax = ciudadMax; this.tempMax = tempMax; this.ciudadMin = ciudadMin; this.tempMin = tempMin;
    }
    public String getCiudadMax(){ return ciudadMax; }
    public double getTempMax(){ return tempMax; }
    public String getCiudadMin(){ return ciudadMin; }
    public double getTempMin(){ return tempMin; }
}
