package parqueadero.reporte;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import parqueadero.modelo.Registro;

public class GeneradorReporteMensual {

    private final Map<String, String> etiquetasPorTipo;

    public GeneradorReporteMensual(Map<String, String> etiquetasPorTipo) {
        this.etiquetasPorTipo = new LinkedHashMap<>(etiquetasPorTipo);
    }

    public void generar(Iterable<Registro> registros) {
        Map<String, Integer> cantidadesPorTipo = new LinkedHashMap<>();

        for (String tipo : etiquetasPorTipo.keySet()) {
            cantidadesPorTipo.put(tipo, 0);
        }

        double ingresos = 0;

        for (Registro registro : registros) {
            if (cantidadesPorTipo.containsKey(registro.tipo)) {
                int cantidad = cantidadesPorTipo.get(registro.tipo);
                cantidadesPorTipo.put(registro.tipo, cantidad + 1);
            }

            if (!registro.activo) {
                ingresos += registro.valor;
            }
        }

        System.out.println("====== REPORTE MENSUAL =======");

        for (Map.Entry<String, String> entrada : etiquetasPorTipo.entrySet()) {
            String etiqueta = entrada.getValue();
            int cantidad = cantidadesPorTipo.get(entrada.getKey());
            System.out.printf("%-12s%d%n", etiqueta + ":", cantidad);
        }

        System.out.println("Ingresos:   "
                + String.format(Locale.ROOT, "$%,.0f", ingresos).replace(',', '.'));
        System.out.println("==============================");
        System.out.println();
    }
}