package parqueadero.pago;

import parqueadero.pago.ProcesadorPagos.ResultadoPago;

public interface MedioPago {
    ResultadoPago cobrar(double valor);
}