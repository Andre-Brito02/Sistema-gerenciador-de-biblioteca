package model.dao;

import model.entities.Livro;

import java.util.List;

public interface LivroDao {
    void insert(Livro livro);
    void update(Livro livro);
    void updateSituacao(Long id, boolean ativo);
    void updateCopiaDisponiveis(Long id, int qtd);
    boolean existsByIsbn(String isbn);
    Livro findById(Long id);
    List<Livro> findAll();
}
