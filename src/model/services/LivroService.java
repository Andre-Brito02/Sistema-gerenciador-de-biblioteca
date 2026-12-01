package model.services;

import model.dao.LivroDao;
import model.entities.Livro;

import java.util.List;

public class LivroService {

    private final LivroDao livroDao;

    public LivroService(LivroDao livroDao) {
        this.livroDao = livroDao;
    }

    public void cadastrar(Livro livro) {
        if (livroDao.existsByIsbn(livro.getCodigoISBN())) {
            throw new IllegalStateException("Já existe um livro cadastrado com esse ISBN.");
        }

        livroDao.insert(livro);
    }

    public void atualizar(Livro livro) {
        buscarPorId(livro.getId());
        livroDao.update(livro);
    }

    public void desativar(Long id){
        buscarPorId(id);
        livroDao.updateSituacao(id, false);
    }

    public void ativar(Long id){
        buscarPorId(id);
        livroDao.updateSituacao(id, true);
    }

    public void atualizarCopiasDisponiveis(Livro livro){
        livroDao.updateCopiaDisponiveis(livro.getId(), livro.getCopiasDisponiveis());
    }

    public Livro buscarPorId(Long id) {
        Livro livro = livroDao.findById(id);

        if (livro == null) {
            throw new IllegalArgumentException("Não foi encontrado registro com id %d!".formatted(id));
        }

        return livro;
    }

    public List<Livro> listarTodos(){
        return livroDao.findAll();
    }
}