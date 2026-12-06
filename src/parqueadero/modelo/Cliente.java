package parqueadero.modelo;

public class Cliente {

    protected String nombre;
    protected String correo;
    protected boolean estudiante;
    protected double totalPagado;

    public Cliente(String nombre, String correo, boolean estudiante) {
        this.nombre = nombre;
        this.correo = correo;
        this.estudiante = estudiante;
    }

    public void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isEstudiante() {
        return estudiante;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public double calcularCobro(double valorBase){
        if(estudiante){
            return valorBase - (valorBase * 0.10);
        }
        return valorBase;
    }

    public String describirCobro(double valor){
        return String.format(java.util.Locale.ROOT,
                "$%,.0f", valor).replace(',','.');
    }
}
