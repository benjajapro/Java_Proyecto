package dao;

import database.ConexionBD;
import model.Cliente;
import model.Producto;
import model.ReservaFoto;
import model.Retrato;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaFotoMySQLDAO implements ReservaFotoDAO{

    public boolean insertar(ReservaFoto reserva)  {
        String query = "INSERT INTO reserva_foto (codigo, tipo, descripcion, cant_sesiones, estado, cliente_codigo, " +
                "locacion, cant_personas, cant_productos, requiere_edicion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setString(3, reserva.getDescripcion());
            ps.setInt(4, reserva.getCantSesiones());
            ps.setString(5, reserva.getEstado());
            ps.setString(6, reserva.getCliente().getCodigo());

            if (reserva instanceof Retrato) {
                Retrato r =(Retrato) reserva;
                ps.setString(7, r.getLocacion());
                ps.setInt(8, r.getCantPersona());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
            } else if (reserva instanceof Producto) {
                Producto p = (Producto) reserva;
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setInt(9, p.getCantProductos());
                ps.setBoolean(10, p.isRequiereEdicion());
            } else {
                throw new PersistenciaException("Tipo de reserva no válida" + reserva.getTipo());
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar ReservaFoto" + reserva.getCodigo() + ".", e);
        }
    }

    public List<ReservaFoto> listarTodas() {
        List<ReservaFoto> lista = new ArrayList<>();
        String query = "SELECT r.*, c.nombre AS cliente_nombre, c.correo AS cliente_correo " +
                "FROM reserva_foto r " +
                "INNER JOIN cliente c ON r.cliente_codigo = c.codigo";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query);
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
        }  catch (SQLException e) {
            throw new PersistenciaException("Error al listar reservas", e);
        }
        return lista;
    }

    @Override
    public ReservaFoto buscarPorCodigo(String codigo) {
        String query = "SELECT r.*, c.nombre AS cliente_nombre, c.correo AS cliente_correo "+
                "FROM reserva_foto r " +
                "INNER JOIN cliente c on r.cliente_codigo = c.codigo "+
                "WHERE r.codigo = ?";

        try (Connection conn = ConexionBD.getConexion();
            PreparedStatement ps = conn.prepareStatement(query)){
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()){
                    if (rs.next()){
                        Cliente cliente = new Cliente(
                                rs.getString("cliente_codigo"),
                                rs.getString("cliente_nombre"),
                                rs.getString("cliente_correo")
                        );
                        String tipo = rs.getString("tipo");
                        String descripcion = rs.getString("descripcion");
                        int cantSesiones = rs.getInt("cant_sesiones");
                        String estado = rs.getString("estado");

                        if (tipo.equalsIgnoreCase("Retrato")) {
                            String locacion = rs.getString("locacion");
                            int cantPersonas = rs.getInt("cant_personas");
                            return new Retrato(codigo, descripcion, cantSesiones, estado, cliente, locacion, cantPersonas);
                        } else if (tipo.equalsIgnoreCase("Producto")) {
                            int cantProductos = rs.getInt("cant_productos");
                            boolean requiereEdicion = rs.getBoolean("requiere_edicion");
                            return new Producto(codigo, descripcion, cantSesiones, estado, cliente, cantProductos, requiereEdicion);
                        }
                    }
                }
        } catch (SQLException e){
            throw new PersistenciaException("Error al buscar la reserva" + codigo, e);
        }
        return null;
    }

    public boolean actualizarEstado(String codigo, String nuevoEstado) {
        String query = "UPDATE reserva_foto SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar estado" + codigo, e);
        }
    }

    public boolean eliminar(String codigo) {
        String query = "DELETE FROM reserva_foto WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar reserva" + codigo, e);
        }
    }
}