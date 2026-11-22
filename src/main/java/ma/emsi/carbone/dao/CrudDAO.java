
package ma.emsi.carbone.dao;

import java.util.List;
import java.util.Optional;

public interface CrudDAO<T> {

    T save(T entity) throws Exception;

    Optional<T> findById(int id) throws Exception;

    List<T> findAll() throws Exception;

    boolean update(T entity) throws Exception;

    boolean delete(int id) throws Exception;
}
