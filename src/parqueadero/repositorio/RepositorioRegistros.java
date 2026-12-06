package parqueadero.repositorio;

import parqueadero.modelo.Registro;

import java.util.List;

public interface RepositorioRegistros {
    void guardar(Registro registro);
    Registro buscarActivo(String identificador);
    int contarActivosPorTipo(String tipo);
    List<Registro> listar();
}
