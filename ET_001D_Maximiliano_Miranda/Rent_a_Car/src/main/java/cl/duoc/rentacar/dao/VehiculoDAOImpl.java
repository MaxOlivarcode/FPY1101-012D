package cl.duoc.rentacar.dao;

import cl.duoc.rentacar.conexion.ConexionBD;
import cl.duoc.rentacar.model.Auto;
import cl.duoc.rentacar.model.Camioneta;
import cl.duoc.rentacar.model.Vehiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements VehiculoDAO {

    private static final int ID_TIPO_AUTO = 1;
    private static final int ID_TIPO_CAMIONETA = 2;

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, patente, anio_fabricacion, electrico,
                       todo_terreno, dias_arriendo, seguro_adicional, capacidad_carga
                FROM vehiculo
                ORDER BY id
                """;
        List<Vehiculo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String patente = rs.getString("patente");
                int anio = rs.getInt("anio_fabricacion");
                boolean electrico = rs.getBoolean("electrico");
                boolean todoTerreno = rs.getBoolean("todo_terreno");
                int dias = rs.getInt("dias_arriendo");

                if (idTipo == ID_TIPO_AUTO) {
                    boolean seguro = rs.getBoolean("seguro_adicional");
                    Auto auto = new Auto(patente, anio, electrico, todoTerreno, dias, seguro);
                    auto.setId(id);
                    lista.add(auto);
                } else if (idTipo == ID_TIPO_CAMIONETA) {
                    double carga = rs.getDouble("capacidad_carga");
                    Camioneta camioneta = new Camioneta(patente, anio, electrico, todoTerreno, dias, carga);
                    camioneta.setId(id);
                    lista.add(camioneta);
                }
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener los vehículos desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                INSERT INTO vehiculo (
                    id_tipo, patente, anio_fabricacion, electrico,
                    todo_terreno, dias_arriendo, seguro_adicional, capacidad_carga
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, vehiculo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                UPDATE vehiculo
                SET id_tipo = ?, patente = ?, anio_fabricacion = ?, electrico = ?,
                    todo_terreno = ?, dias_arriendo = ?, seguro_adicional = ?, capacidad_carga = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, vehiculo);
            ps.setInt(9, vehiculo.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el arriendo de la base de datos.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Vehiculo vehiculo) throws SQLException {
        if (vehiculo instanceof Auto auto) {
            ps.setInt(1, ID_TIPO_AUTO);
            ps.setString(2, auto.getPatente());
            ps.setInt(3, auto.getAnioFabricacion());
            ps.setBoolean(4, auto.isElectrico());
            ps.setBoolean(5, auto.isTodoTerreno());
            ps.setInt(6, auto.getDiasArriendo());
            ps.setBoolean(7, auto.isSeguroAdicional());
            ps.setNull(8, Types.DOUBLE);
        } else if (vehiculo instanceof Camioneta camioneta) {
            ps.setInt(1, ID_TIPO_CAMIONETA);
            ps.setString(2, camioneta.getPatente());
            ps.setInt(3, camioneta.getAnioFabricacion());
            ps.setBoolean(4, camioneta.isElectrico());
            ps.setBoolean(5, camioneta.isTodoTerreno());
            ps.setInt(6, camioneta.getDiasArriendo());
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, camioneta.getCapacidadCarga());
        } else {
            throw new SQLException("Tipo de vehículo no soportado.");
        }
    }
}