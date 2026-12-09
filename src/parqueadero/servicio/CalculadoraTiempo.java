package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

public class CalculadoraTiempo {
    public long calcularHoras(LocalDateTime entrada,
                              LocalDateTime salida){
        long minutos = Duration.between(entrada,salida).toMinutes();
        long horas = minutos / 60;
        if(minutos % 60 != 0){
            horas = horas +1;
        }
        return horas;
    }
}
