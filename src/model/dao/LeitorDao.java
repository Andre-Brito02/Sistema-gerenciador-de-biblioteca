package model.dao;

import model.entities.Leitor;

import java.util.List;

public interface LeitorDao {
    void insert(Leitor leitor);
    void update(Leitor leitor);
    void updateSituacao(Long id, boolean ativo);
    Leitor findById(Long id);
    List<Leitor> findAll();
}
