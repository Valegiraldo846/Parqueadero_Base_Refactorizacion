package parqueadero.servicio;

public class CalculadoraTarifa {

    public double calcularTarifa(String tipo, long horas) {

        double valor;

        if (tipo.equals("CARRO")) {
            valor = horas * 4000;
        } else if (tipo.equals("MOTO")) {
            valor = horas * 2000;
        } else if (tipo.equals("BICICLETA")) {
            valor = horas * 500;
        } else {
            valor = 0;
        }

        return valor;
    }
}