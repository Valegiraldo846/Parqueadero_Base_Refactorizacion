package parqueadero.pago;

import parqueadero.pago.ProcesadorPagos.ResultadoPago;

public class PagoNequi implements MedioPago {

    private int consecutivo = 1000;

    @Override
    public ResultadoPago cobrar(double valor) {
        consecutivo++;
        return new ResultadoPago(valor, "NEQUI-" + consecutivo);
    }
}