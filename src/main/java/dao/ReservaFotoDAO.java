package dao;

import model.ReservaFoto;

import java.util.List;

public interface ReservaFotoDAO {
    boolean insertar(ReservaFoto reserva);
    List<ReservaFoto> listarTodas();
    ReservaFoto buscarPorCodigo(String codigo);
    boolean actualizarEstado(String codigo, String nuevoEstado);
    boolean eliminar(String codigo);
}
