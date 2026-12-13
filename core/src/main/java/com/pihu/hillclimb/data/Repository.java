package com.pihu.hillclimb.data;

import java.util.List;

public interface Repository<T> {
    void save(T item) throws GameDataException;

    List<T> findAll() throws GameDataException;

    void clear() throws GameDataException;
}