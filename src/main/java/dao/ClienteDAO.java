package dao;

import database.ConexionBD;
import model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM cliente";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        }
        return lista;
    }

    public Cliente buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM cliente WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
        }
        return null;
    }
}