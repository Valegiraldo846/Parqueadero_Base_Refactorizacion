package parqueadero.roles;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;

import java.time.LocalDateTime;

public interface OperacionesTaquilla {
    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);
    void registrarSalida(String identificador, LocalDateTime hora, String medioPago);
}
