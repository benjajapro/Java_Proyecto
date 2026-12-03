package dao;

import database.ConexionBD;
import model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements ClienteDAO {

    public boolean insertar(Cliente cliente) {
        String query = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente", e);
        }
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String query = "SELECT codigo, nombre, correo FROM cliente ORDER BY codigo";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                    String codigo = rs.getString("codigo");
                    String nombre = rs.getString("nombre");
                    String correo = rs.getString("correo");

                    Cliente c = new Cliente(codigo, nombre, correo);
                    lista.add(c);
            }
        } catch (SQLException e){
            throw new PersistenciaException("Error al listar clientes", e);
        }
        return lista;
    }

    public Cliente buscarPorCodigo(String codigo) {
        String query = "SELECT codigo, nombre, correo FROM cliente WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String codigoBus = rs.getString("codigo");
                    String nombre = rs.getString("nombre");
                    String correo = rs.getString("correo");
                    return new Cliente(codigoBus, nombre, correo);
                }
            }
        } catch (SQLException e){
            throw new PersistenciaException("Error al buscar el cliente", e);
        }
        return null;
    }
}