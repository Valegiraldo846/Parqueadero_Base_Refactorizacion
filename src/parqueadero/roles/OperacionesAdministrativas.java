package parqueadero.roles;

public interface OperacionesAdministrativas {
    void cerrarCaja();
    void generarReporteMensual();
    void enviarCorreoPromocional(String mensaje);
}
