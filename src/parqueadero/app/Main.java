package parqueadero.app;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Moto;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.notificacion.ServicioNotificaciones;
import parqueadero.pago.PagoDaviplata;
import parqueadero.pago.PagoNequi;
import parqueadero.pago.ProcesadorPagos;
import parqueadero.pago.ProcesadorPagos.ResultadoPago;
import parqueadero.reporte.GeneradorReporteMensual;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.CalculadoraTarifa;
import parqueadero.servicio.CalculadoraTiempo;
import parqueadero.servicio.ParqueaderoService;

public class Main {

    public static void main(String[] args) {
        ProcesadorPagos procesadorPagos = new ProcesadorPagos();

        procesadorPagos.registrarMedio("EFECTIVO", "Efectivo",
                valor -> new ResultadoPago(valor, ""));
        procesadorPagos.registrarMedio("TARJETA", "Tarjeta",
                valor -> new ResultadoPago(valor + (valor * 0.03), ""));
        procesadorPagos.registrarMedio("NEQUI", "Nequi", new PagoNequi());
        procesadorPagos.registrarMedio("DAVIPLATA", "Daviplata", new PagoDaviplata());

        Map<String, Integer> cuposPorTipo = Map.of(
                "CARRO", 2,
                "MOTO", 3,
                "BICICLETA", 5,
                "CAMIONETA", 1
        );

        Map<String, Integer> tarifasPorTipo = Map.of(
                "CARRO", 4000,
                "MOTO", 2000,
                "BICICLETA", 500,
                "CAMIONETA", 5000
        );

        Map<String, String> etiquetasReporte = new LinkedHashMap<>();
        etiquetasReporte.put("CARRO", "Carros");
        etiquetasReporte.put("MOTO", "Motos");
        etiquetasReporte.put("BICICLETA", "Bicicletas");
        etiquetasReporte.put("CAMIONETA", "Camionetas");

        ParqueaderoService servicio = new ParqueaderoService(
                new RepositorioMemoria(),
                new ServicioNotificaciones(new NotificadorCorreo()),
                new CalculadoraTiempo(),
                new ImpresoraTiquetes(),
                new CalculadoraTarifa(tarifasPorTipo),
                procesadorPagos,
                new GeneradorReporteMensual(etiquetasReporte),
                cuposPorTipo
        );

        Taquillero taquillero = new Taquillero("Pedro", servicio);
        Administrador administrador = new Administrador("Laura", servicio);

        Cliente ana = new Cliente("Ana Gomez", "ana@correo.com", false);
        Cliente luis = new Cliente("Luis Rios", null, true);
        Cliente marta = new ClienteMensualidad("Marta Lopez", "marta@correo.com");
        Cliente jorge = new Cliente("Jorge Perez", null, false);

        taquillero.registrarEntrada(new Carro("ABC123"), ana,
                LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(new Moto("XYZ98F"), luis,
                LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(new Bicicleta("B-07"), luis,
                LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(new Carro("DEF456"), marta,
                LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(new Carro("GHI789"), jorge,
                LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123",
                LocalDateTime.of(2026, 11, 27, 10, 20), "EFECTIVO");
        taquillero.registrarSalida("XYZ98F",
                LocalDateTime.of(2026, 11, 27, 9, 0), "NEQUI");
        taquillero.registrarSalida("B-07",
                LocalDateTime.of(2026, 11, 27, 12, 0), "TARJETA");
        taquillero.registrarSalida("DEF456",
                LocalDateTime.of(2026, 11, 27, 17, 0), "EFECTIVO");
        taquillero.registrarSalida("ZZZ000",
                LocalDateTime.of(2026, 11, 27, 17, 5), "EFECTIVO");

        taquillero.registrarEntrada(new Camioneta("JKL321"), jorge,
                LocalDateTime.of(2026, 11, 27, 13, 0));
        taquillero.registrarSalida("JKL321",
                LocalDateTime.of(2026, 11, 27, 15, 30), "DAVIPLATA");

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional(
                "Este fin de semana la primera hora es gratis.");
    }
}