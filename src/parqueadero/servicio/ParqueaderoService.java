package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.ServicioNotificaciones;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.pago.ProcesadorPagos;
import parqueadero.reporte.GeneradorReporteMensual;

public class ParqueaderoService {

    private final RepositorioRegistros repositorio;
    private final ServicioNotificaciones servicioNotificaciones;
    private final CalculadoraTiempo calculadoraTiempo;
    private final ImpresoraTiquetes impresoraTiquetes;
    private final CalculadoraTarifa calculadoraTarifa;
    private final ProcesadorPagos procesadorPagos;
    private final GeneradorReporteMensual generadorReporteMensual;

    public ParqueaderoService(
            RepositorioRegistros repositorio,
            ServicioNotificaciones servicioNotificaciones,
            CalculadoraTiempo calculadoraTiempo,
            ImpresoraTiquetes impresora,
            CalculadoraTarifa calculadoraTarifa,
            ProcesadorPagos procesadorPagos,
            GeneradorReporteMensual generadorReporteMensual) {

        this.repositorio = repositorio;
        this.servicioNotificaciones = servicioNotificaciones;
        this.calculadoraTiempo = calculadoraTiempo;
        this.impresoraTiquetes = impresora;
        this.calculadoraTarifa = calculadoraTarifa;
        this.procesadorPagos = procesadorPagos;
        this.generadorReporteMensual = generadorReporteMensual;
    }

    public void registrarEntrada(
            Vehiculo vehiculo,
            Cliente cliente,
            LocalDateTime hora) {

        String identificador = vehiculo.getIdentificador();

        int cupos;

        switch (vehiculo.getTipo()) {
            case "CARRO":
                cupos = 2;
                break;

            case "MOTO":
                cupos = 3;
                break;

            case "BICICLETA":
                cupos = 5;
                break;

            default:
                System.out.println("Tipo de vehiculo no soportado: "
                        + vehiculo.getTipo());
                return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {

            System.out.println("No hay cupo para "
                    + vehiculo.getTipo() + " (" + identificador + ")");

            System.out.println();
            return;
        }

        Registro registro = new Registro();

        registro.identificador = identificador;
        registro.tipo = vehiculo.getTipo();
        registro.cliente = cliente;
        registro.horaEntrada = hora;
        registro.activo = true;

        repositorio.guardar(registro);

        impresoraTiquetes.imprimirEntrada(registro);
    }

    public void registrarSalida(
            String identificador,
            LocalDateTime hora,
            String medioPago) {

        Registro registro = repositorio.buscarActivo(identificador);

        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = calculadoraTiempo.calcularHoras(
                registro.horaEntrada, hora);

        double valor = calculadoraTarifa.calcularTarifa(
                registro.tipo, horas);

        valor = registro.cliente.calcularCobro(valor);

        ProcesadorPagos.ResultadoPago resultado =
                procesadorPagos.procesarPago(medioPago, valor);

        if (resultado == null) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }

        valor = resultado.valor();

        String referencia = resultado.referencia();

        registro.cliente.pagar(valor);
        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medioPago;
        registro.activo = false;

        impresoraTiquetes.imprimirSalida(
                registro, horas, referencia);

        servicioNotificaciones.notificarSalida(registro);

        System.out.println();
    }

    public void cerrarCaja() {
        procesadorPagos.cerrarCaja();
    }

    public void generarReporteMensual() {
        generadorReporteMensual.generar(repositorio.listar());
    }

    public void enviarCorreoPromocional(String mensaje) {
        servicioNotificaciones.enviarPromocion(
                repositorio.listar(), mensaje);
    }
}