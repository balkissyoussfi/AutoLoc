package tn.esprit.autoloc.service;

public interface IGenericService<T, K>
        extends IReadGenericService<T, K>, ICheckGenericService<T>, IWriteGenericService<T, K> {
}