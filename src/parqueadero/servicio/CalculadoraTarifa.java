package parqueadero.servicio;

import java.util.Map;

public class CalculadoraTarifa {

    private final Map<String, Integer> tarifasPorTipo;

    public CalculadoraTarifa(Map<String, Integer> tarifasPorTipo) {
        this.tarifasPorTipo = Map.copyOf(tarifasPorTipo);
    }

    public double calcularTarifa(String tipo, long horas) {
        int tarifaPorHora = tarifasPorTipo.getOrDefault(tipo, 0);
        return horas * tarifaPorHora;
    }
}