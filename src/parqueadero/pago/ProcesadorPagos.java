package parqueadero.pago;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ProcesadorPagos {

    private final Map<String, MedioRegistrado> medios = new LinkedHashMap<>();

    public record ResultadoPago(double valor, String referencia) {
    }

    private static class MedioRegistrado {
        private final String etiqueta;
        private final MedioPago medioPago;
        private double total;

        private MedioRegistrado(String etiqueta, MedioPago medioPago) {
            this.etiqueta = etiqueta;
            this.medioPago = medioPago;
        }
    }

    public void registrarMedio(String codigo, String etiqueta, MedioPago medioPago) {
        medios.put(codigo, new MedioRegistrado(etiqueta, medioPago));
    }

    public ResultadoPago procesarPago(String medioPago, double valor) {
        MedioRegistrado medio = medios.get(Objects.requireNonNull(medioPago));

        if (medio == null) {
            return null;
        }

        ResultadoPago resultado = medio.medioPago.cobrar(valor);
        medio.total += resultado.valor();
        return resultado;
    }

    public void cerrarCaja() {
        double total = 0;

        System.out.println("======= CIERRE DE CAJA =======");

        for (MedioRegistrado medio : medios.values()) {
            System.out.printf("%-9s %s%n",
                    medio.etiqueta + ":", formatearValor(medio.total));
            total += medio.total;
        }

        System.out.printf("%-10s%s%n", "Total:", formatearValor(total));
        System.out.println("==============================");
        System.out.println();

        for (MedioRegistrado medio : medios.values()) {
            medio.total = 0;
        }
    }

    private String formatearValor(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}