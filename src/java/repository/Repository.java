package repository;

import java.util.List;

public interface Repository<T> {
    List<T> findAll();
    void save(T item);
    void delete(String id);
}