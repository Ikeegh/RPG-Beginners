package db;

public interface RepositorioExcluivel<T> extends Repositorio<T> {
    void excluir(long id);
}