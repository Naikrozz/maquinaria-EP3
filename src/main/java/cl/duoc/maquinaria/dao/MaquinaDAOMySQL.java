package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.conexion.ConexionBD;
import cl.duoc.maquinaria.model.Excavadora;
import cl.duoc.maquinaria.model.CargadorFrontal;
import cl.duoc.maquinaria.model.Maquina;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import cl.duoc.maquinaria.conexion.InicializadorBD;




public class MaquinaDAOMySQL implements MaquinaDAO {

    private final PersistenciaException errorInicializacion;

    public MaquinaDAOMySQL() {
        PersistenciaException error = null;

        try {
            InicializadorBD.inicializar();
        } catch (SQLException e) {
            error = new PersistenciaException(
                    "No se pudo inicializar la base de datos.",
                    e
            );
        }

        this.errorInicializacion = error;
    }


    @Override
    public List<Maquina> obtenerTodos() throws PersistenciaException {
        if (errorInicializacion != null) {
            throw errorInicializacion;
        }

        List<Maquina> maquinas = new ArrayList<>();

        String sql = "SELECT * FROM maquina";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                int id = resultado.getInt("id");
                int idTipo = resultado.getInt("id_tipo");
                String codigo = resultado.getString("codigo");
                int horasUso = resultado.getInt("horas_uso");
                double potencia = resultado.getDouble("potencia");

                Maquina maquina;

                if (idTipo == 1) {

                    double pesoToneladas =
                            resultado.getDouble("peso_toneladas");

                    boolean mantencionAlDia =
                            resultado.getBoolean("mantencion_al_dia");

                    boolean certificacion =
                            resultado.getBoolean("certificacion");

                    maquina = new Excavadora(
                            codigo,
                            horasUso,
                            potencia,
                            pesoToneladas,
                            mantencionAlDia,
                            certificacion
                    );

                } else if (idTipo == 2) {

                    double capacidadBalde =
                            resultado.getDouble("capacidad_balde");

                    maquina = new CargadorFrontal(
                            codigo,
                            horasUso,
                            potencia,
                            capacidadBalde
                    );

                } else {
                    continue;
                }

                maquina.setId(id);
                maquinas.add(maquina);
            }

            return maquinas;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al obtener las máquinas desde MySQL.", e
            );
        }
    }

    @Override
    public void insertar(Maquina maquina) throws PersistenciaException {

        String sql = "INSERT INTO maquina "
                + "(id_tipo, codigo, horas_uso, potencia, peso_toneladas, "
                + "mantencion_al_dia, certificacion, capacidad_balde) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            int idTipo;

            if (maquina instanceof Excavadora) {
                idTipo = 1;
            } else if (maquina instanceof CargadorFrontal) {
                idTipo = 2;
            } else {
                throw new PersistenciaException("Tipo de máquina no válido.");
            }

            sentencia.setInt(1, idTipo);
            sentencia.setString(2, maquina.getCodigo());
            sentencia.setInt(3, maquina.getHorasUso());
            sentencia.setDouble(4, maquina.getPotencia());

            if (maquina instanceof Excavadora) {

                Excavadora excavadora = (Excavadora) maquina;

                sentencia.setDouble(5, excavadora.getPesoToneladas());
                sentencia.setBoolean(6, excavadora.isMantencionAlDia());
                sentencia.setBoolean(7, excavadora.isCertificacion());
                sentencia.setNull(8, java.sql.Types.DECIMAL);

            } else {

                CargadorFrontal cargador = (CargadorFrontal) maquina;

                sentencia.setNull(5, java.sql.Types.DECIMAL);
                sentencia.setNull(6, java.sql.Types.BOOLEAN);
                sentencia.setNull(7, java.sql.Types.BOOLEAN);
                sentencia.setDouble(8, cargador.getCapacidadBalde());
            }

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al insertar la máquina en MySQL.", e
            );
        }
    }

    @Override
    public void actualizar(Maquina maquina) throws PersistenciaException {

        String sql = "UPDATE maquina SET "
                + "id_tipo = ?, codigo = ?, horas_uso = ?, potencia = ?, "
                + "peso_toneladas = ?, mantencion_al_dia = ?, "
                + "certificacion = ?, capacidad_balde = ? "
                + "WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            int idTipo;

            if (maquina instanceof Excavadora) {
                idTipo = 1;
            } else if (maquina instanceof CargadorFrontal) {
                idTipo = 2;
            } else {
                throw new PersistenciaException("Tipo de máquina no válido.");
            }

            sentencia.setInt(1, idTipo);
            sentencia.setString(2, maquina.getCodigo());
            sentencia.setInt(3, maquina.getHorasUso());
            sentencia.setDouble(4, maquina.getPotencia());

            if (maquina instanceof Excavadora) {

                Excavadora excavadora = (Excavadora) maquina;

                sentencia.setDouble(5, excavadora.getPesoToneladas());
                sentencia.setBoolean(6, excavadora.isMantencionAlDia());
                sentencia.setBoolean(7, excavadora.isCertificacion());
                sentencia.setNull(8, java.sql.Types.DECIMAL);

            } else {

                CargadorFrontal cargador = (CargadorFrontal) maquina;

                sentencia.setNull(5, java.sql.Types.DECIMAL);
                sentencia.setNull(6, java.sql.Types.BOOLEAN);
                sentencia.setNull(7, java.sql.Types.BOOLEAN);
                sentencia.setDouble(8, cargador.getCapacidadBalde());
            }

            sentencia.setInt(9, maquina.getId());

            int filasActualizadas = sentencia.executeUpdate();

            if (filasActualizadas == 0) {
                throw new PersistenciaException(
                        "No se encontró la máquina con ID " + maquina.getId()
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar la máquina en MySQL.", e
            );
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM maquina WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            int filasEliminadas = sentencia.executeUpdate();

            if (filasEliminadas == 0) {
                throw new PersistenciaException(
                        "No se encontró la máquina con ID " + id
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar la máquina desde MySQL.", e
            );
        }
    }
}