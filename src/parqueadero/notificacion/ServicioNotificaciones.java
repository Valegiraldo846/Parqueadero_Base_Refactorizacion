package parqueadero.notificacion;

import parqueadero.modelo.Registro;

public class ServicioNotificaciones {

    private final Notificador notificador;

    public ServicioNotificaciones(Notificador notificador) {
        this.notificador = notificador;
    }

    public void notificarSalida(Registro registro) {

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(
                    registro.cliente.getCorreo(),
                    "Salida registrada",
                    "Su vehiculo " + registro.identificador
                            + " salio a las "
                            + registro.horaSalida.toLocalTime() + ".");
        }
    }

    public void enviarPromocion(
            Iterable<Registro> registros, String mensaje) {

        for (Registro r : registros) {

            if (r.cliente.getCorreo() != null) {
                notificador.enviar(
                        r.cliente.getCorreo(),
                        "Promocion",
                        mensaje);
            }
        }

        System.out.println();
    }
}