package parqueadero.pago;

import java.util.Locale;

public class ProcesadorPagos {

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

    public record ResultadoPago(double valor, String referencia) {
    }

    public ResultadoPago procesarPago(String medioPago, double valor) {

        String referencia = "";

        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo = totalEfectivo + valor;
                break;

            case "TARJETA":
                valor = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + valor;
                break;

            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                totalNequi = totalNequi + valor;
                break;

            default:
                return null;
        }

        return new ResultadoPago(valor, referencia);
    }

    public void cerrarCaja() {

        double total = totalEfectivo + totalTarjeta + totalNequi;

        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + String.format(Locale.ROOT, "$%,.0f", totalEfectivo).replace(',', '.'));
        System.out.println("Tarjeta:  " + String.format(Locale.ROOT, "$%,.0f", totalTarjeta).replace(',', '.'));
        System.out.println("Nequi:    " + String.format(Locale.ROOT, "$%,.0f", totalNequi).replace(',', '.'));
        System.out.println("Total:    " + String.format(Locale.ROOT, "$%,.0f", total).replace(',', '.'));
        System.out.println("==============================");
        System.out.println();

        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }
}