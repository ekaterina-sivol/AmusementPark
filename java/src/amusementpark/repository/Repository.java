package amusementpark.repository;

import java.sql.SQLException;
import java.util.List;

// Общий интерфейс репозиториев
public interface Repository<T> {

    List<T> findAll() throws SQLException;
}