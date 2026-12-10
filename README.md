# Parqueadero El Parque

Trabajo final del SENA sobre la refactorización de un sistema de parqueadero en Java mediante los cinco principios SOLID.

El sistema registra entradas y salidas, calcula tarifas, procesa pagos, imprime tiquetes, envía notificaciones y genera el cierre de caja y el reporte mensual. La refactorización se realizó por etapas para conservar el comportamiento del escenario original. Después se agregaron las camionetas y los pagos por Daviplata.

## Parte 1. Análisis del código base

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| SRP — Responsabilidad única | `ParqueaderoService` · `registrarSalida()`, `cerrarCaja()` y `generarReporteMensual()` | El servicio concentraba lógica del flujo del parqueadero, cobros, impresión, notificaciones y reportes. | Cambiar el formato de un tiquete o la lógica de cobro obligaba a intervenir en la clase que coordina las operaciones del parqueadero. |
| OCP — Abierto/cerrado | `ParqueaderoService` · `registrarEntrada()`. Durante el refactor también se identificaron `CalculadoraTarifa.calcularTarifa()`, `ProcesadorPagos.procesarPago()` y `GeneradorReporteMensual.generar()`. | Los tipos de vehículo y medios de pago se decidían con condicionales y acumuladores específicos. | Agregar una camioneta o un medio de pago obligaba a editar la lógica existente de cupos, tarifas, cobros o reportes. |
| LSP — Sustitución de Liskov | `Vehiculo` y `Cliente` · contratos de identificación y cobro | El código debía distinguir entre subtipos para decidir cómo identificar ciertos vehículos o cómo cobrarle a un cliente. | Usar un nuevo subtipo obligaba a revisar los lugares donde se trataba de manera especial a vehículos o clientes. |
| ISP — Segregación de interfaces | `Taquillero` y `Administrador` · operaciones de sus roles | Los roles dependían de un contrato con operaciones ajenas a sus funciones. | Agregar una operación administrativa podía afectar el contrato utilizado por la taquilla. |
| DIP — Inversión de dependencias | `ParqueaderoService` · constructor | El servicio dependía de implementaciones concretas de almacenamiento y notificación que creaba directamente. | Cambiar el repositorio en memoria o el mecanismo de notificación requería modificar el servicio. |

## Parte 2. Refactorización

- **ISP.** Se separaron los contratos de los roles de taquilla y administración según las operaciones que utiliza cada uno.
- **DIP.** El repositorio y el notificador se suministran desde el ensamblaje de la aplicación. El servicio recibe sus dependencias por constructor.
- **LSP.** Los vehículos exponen un identificador común. Cada cliente aplica sus reglas de cobro y pago mediante su propio comportamiento, incluida la mensualidad.
- **SRP.** Se separaron el cálculo de tiempo, el cálculo de tarifas, la impresión de tiquetes, los pagos, las notificaciones y el reporte mensual. `ParqueaderoService` coordina estas operaciones.
- **OCP.** Los cupos y las tarifas se configuran por tipo de vehículo. El reporte usa etiquetas configurables y conserva su orden de impresión. El procesador delega el cobro a los medios registrados y acumula los importes para el cierre de caja.

## Parte 3. Extensión

- **Camioneta.** Se agregó `Camioneta`, identificada por placa, con un cupo y una tarifa de $5.000 por hora o fracción.
- **Daviplata.** Se agregó `PagoDaviplata` como implementación de `MedioPago`. Aplica el valor recibido y genera referencias consecutivas desde `DAVIPLATA-2001`.
- En `Main` se registraron las nuevas configuraciones y se agregó la entrada y salida de la camioneta `JKL321` de Jorge Perez. La entrada fue a las 13:00 y la salida a las 15:30.

## Ejecución y verificación

El proyecto requiere Java 17 o superior. Para ejecutarlo en IntelliJ IDEA, abre el proyecto y ejecuta la clase `parqueadero.app.Main`.

Para comprobar el escenario original, ejecuta el último commit de la Parte 2 y compara su salida con `salida-esperada.txt`. El cierre de caja y el reporte mensual de esa versión muestran $15.654.

En la ejecución de la Parte 3 se obtuvieron estos resultados:

| Comprobación | Resultado |
|---|---|
| Tiempo facturado a la camioneta `JKL321` | 3 horas |
| Valor del tiquete | $15.000 |
| Referencia de pago | `DAVIPLATA-2001` |
| Daviplata en el cierre de caja | $15.000 |
| Total del cierre de caja | $30.654 |
| Camionetas en el reporte mensual | 1 |
| Ingresos del reporte mensual | $30.654 |