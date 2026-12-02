package dao;

import database.ConexionBD;
import model.Cliente;
import model.Producto;
import model.ReservaFoto;
import model.Retrato;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaFotoDAO {

    public boolean insertar(ReservaFoto reserva) throws SQLException {
        String sql = "INSERT INTO reserva_foto (codigo, tipo, descripcion, cant_sesiones, estado, cliente_codigo, " +
                "locacion, cant_personas, cant_productos, requiere_edicion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setString(3, reserva.getDescripcion());
            ps.setInt(4, reserva.getCantSesiones());
            ps.setString(5, reserva.getEstado());
            ps.setString(6, reserva.getCliente().getCodigo());

            if (reserva instanceof Retrato retrato) {
                ps.setString(7, retrato.getLocacion());
                ps.setInt(8, retrato.getCantPersona());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
            } else if (reserva instanceof Producto producto) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setInt(9, producto.getCantProductos());
                ps.setBoolean(10, producto.isRequiereEdicion());
            }

            return ps.executeUpdate() > 0;
        }
    }

    public List<ReservaFoto> listarTodas() throws SQLException {
        List<ReservaFoto> lista = new ArrayList<>();
        String sql = "SELECT r.*, c.nombre AS cliente_nombre, c.correo AS cliente_correo " +
                "FROM reserva_foto r " +
                "INNER JOIN cliente c ON r.cliente_codigo = c.codigo";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("cliente_codigo"),
                        rs.getString("cliente_nombre"),
                        rs.getString("cliente_correo")
                );

                String tipo = rs.getString("tipo");
                if ("Retrato".equalsIgnoreCase(tipo)) {
                    lista.add(new Retrato(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cant_sesiones"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("locacion"),
                            rs.getInt("cant_personas")
                    ));
                } else if ("Producto".equalsIgnoreCase(tipo)) {
                    lista.add(new Producto(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cant_sesiones"),
                            rs.getString("estado"),
                            cliente,
                            rs.getInt("cant_productos"),
                            rs.getBoolean("requiere_edicion")
                    ));
                }
            }
        }
        return lista;
    }

    public boolean actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reserva_foto SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM reserva_foto WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }
}