package db;

import java.util.Optional;

public interface Repositorio<T> {
    Optional<T> buscarPorId(long id);
}
