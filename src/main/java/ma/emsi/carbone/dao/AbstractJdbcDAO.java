
package ma.emsi.carbone.dao;

import ma.emsi.carbone.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractJdbcDAO<T> implements CrudDAO<T> {

    protected abstract String getTableName();

    protected abstract String getIdColumn();

    protected abstract String getInsertSQL();

    protected abstract String getUpdateSQL();

    protected abstract void bindInsert(PreparedStatement ps, T entity)
            throws SQLException;

    protected abstract void bindUpdate(PreparedStatement ps, T entity)
            throws SQLException;

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected abstract int getId(T entity);

    protected abstract void setId(T entity, int id);

    @Override
    public T save(T entity) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     getInsertSQL(), Statement.RETURN_GENERATED_KEYS)) {

            bindInsert(ps, entity);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    setId(entity, keys.getInt(1));
                }
            }

            return entity;
        }
    }

    @Override
    public Optional<T> findById(int id) throws SQLException {

        String sql = "SELECT * FROM " + getTableName()
                + " WHERE " + getIdColumn() + " = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public List<T> findAll() throws SQLException {

        String sql = "SELECT * FROM " + getTableName();
        List<T> entities = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                entities.add(mapRow(rs));
            }
        }

        return entities;
    }

    @Override
    public boolean update(T entity) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(getUpdateSQL())) {

            bindUpdate(ps, entity);
            ps.setInt(ps.getParameterMetaData().getParameterCount(), getId(entity));

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM " + getTableName()
                + " WHERE " + getIdColumn() + " = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
