package dao;

import model.Cliente;
import model.ReservaFoto;

import java.util.List;

public class FotoLumenRepository {
    private final ClienteDAO clienteDAO;
    private final ReservaFotoDAO reservaDAO;

    public FotoLumenRepository() {
        this.clienteDAO = new ClienteMySQLDAO();
        this.reservaDAO = new ReservaFotoMySQLDAO();
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente){
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()) != null){
            throw new IllegalArgumentException("Ya existe un cliente con ese codigo");
        }
        clienteDAO.insertar(cliente);
    }

    public List<ReservaFoto> listarReservas(){
        return reservaDAO.listarTodas();
    }

    public void registrarReserva(ReservaFoto reserva){
        if (reservaDAO.buscarPorCodigo(reserva.getCodigo()) != null){
            throw new IllegalArgumentException("Ya existe una reserva con ese codigo");
        }
        reservaDAO.insertar(reserva);
    }

    public void registrarReservaClienteNuevo(Cliente cliente, ReservaFoto reserva){
        registrarCliente(cliente);
        registrarReserva(reserva);
    }

    public void cambiarEstadoReserva(String codigo, String nuevoEstado){
        reservaDAO.actualizarEstado(codigo, nuevoEstado);
    }

    public void eliminarReserva(String codigo){
        reservaDAO.eliminar(codigo);
    }
}
