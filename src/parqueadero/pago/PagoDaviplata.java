package parqueadero.pago;

import parqueadero.pago.ProcesadorPagos.ResultadoPago;

public class PagoDaviplata implements MedioPago {

    private int consecutivo = 2000;

    @Override
    public ResultadoPago cobrar(double valor) {
        consecutivo++;
        return new ResultadoPago(valor, "DAVIPLATA-" + consecutivo);
    }
}