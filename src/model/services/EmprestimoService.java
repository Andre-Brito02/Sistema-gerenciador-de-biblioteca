package model.services;

import db.DbException;
import model.dao.EmprestimoDao;
import model.entities.Emprestimo;
import model.entities.Leitor;
import model.entities.Livro;
import model.entities.enums.StatusEmprestimo;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EmprestimoService {
    private final EmprestimoDao emprestimoDao;
    private final LeitorService leitorService;
    private final LivroService livroService;
    private final Connection connection;

    public EmprestimoService(EmprestimoDao emprestimoDao, LeitorService leitorService, LivroService livroService, Connection connection) {
        this.emprestimoDao = emprestimoDao;
        this.leitorService = leitorService;
        this.livroService = livroService;
        this.connection = connection;
    }

    public void cadastrar(Emprestimo emprestimo){
        Leitor leitor = leitorService.buscarPorId(emprestimo.getLeitor().getId());
        Livro livro = livroService.buscarPorId(emprestimo.getLivro().getId());

        if (!leitor.getSituacaoCadastro()) {
            throw new IllegalStateException("O cadastro do leitor está inativo.");
        }

        if (!livro.getSituacao()) {
            throw new IllegalStateException("O livro está inativo.");
        }

        if (!livro.temCopiasDisponiveis()) {
            throw new IllegalStateException("Não existem cópias disponíveis deste livro.");
        }

        emprestimo.setLeitor(leitor);
        emprestimo.setLivro(livro);

        int copiasOriginais = livro.getCopiasDisponiveis();

        try{
            boolean autoCommitOriginal = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try{
                emprestimoDao.insert(emprestimo);
                livro.registrarEmprestimo();
                livroService.atualizarCopiasDisponiveis(livro);
                connection.commit();
            }catch(SQLException | RuntimeException e){
                try{
                    connection.rollback();
                }catch (SQLException rollbackError){
                    e.addSuppressed(rollbackError);
                }

                livro.setCopiasDisponiveis(copiasOriginais);
                emprestimo.setId(null);

                if (e instanceof SQLException) {
                    throw new DbException("Erro ao registrar o empréstimo." + e);
                }

                throw (RuntimeException) e;
            }finally {
                connection.setAutoCommit(autoCommitOriginal);
            }
        }catch (SQLException e){
            throw new DbException("Erro ao controlar a transação: " + e.getMessage());
        }
    }

    public void renovaDataDeVencimento(Long id, LocalDate newDueDate){
        Emprestimo emprestimo = buscarPorId(id);

        if(emprestimo == null){
            throw new IllegalArgumentException("Não foi encontrado empréstimo com id: %d!".formatted(id));
        }

        LocalDate dataDeVencimentoAtual = emprestimo.getDataVencimento();

        if (!newDueDate.isAfter(dataDeVencimentoAtual)) {
            throw new IllegalArgumentException("A nova data deve ser posterior ao vencimento atual!");
        }

        if (emprestimo.getStatus() != StatusEmprestimo.ACTIVE) {
            throw new IllegalStateException("Somente empréstimos ativos podem ser renovados.");
        }

        emprestimoDao.renewDueDate(id, newDueDate);
    }

    public Emprestimo buscarPorId(Long id){
        Emprestimo emprestimo = emprestimoDao.findById(id);

        if(emprestimo == null){
            throw new IllegalArgumentException("Não foi encontrado registro com id %d!".formatted(id));
        }

        return emprestimo;
    }

    public List<Emprestimo> listarTodos(){return emprestimoDao.findAll();}

    public void devolucao(Long id) {
        Emprestimo emprestimo = buscarPorId(id);

        if (emprestimo.getStatus() == StatusEmprestimo.RETURNED) {
            throw new IllegalStateException("A devolução já foi realizada anteriormente!");
        }

        Livro livro = emprestimo.getLivro();

        // Guardamos o estado original para uma possível restauração.
        int copiasOriginais = livro.getCopiasDisponiveis();

        LocalDate dataDevolucao = LocalDate.now();

        boolean autoCommitOriginal;

        try {
            autoCommitOriginal = connection.getAutoCommit();
            connection.setAutoCommit(false);
        }
        catch (SQLException e) {
            throw new DbException("Erro ao iniciar a transação." + e);
        }

        try {
            // Atualizações em memória.
            emprestimo.setDataLivroRetornou(dataDevolucao);
            livro.registrarDevolucao();

            // Atualizações no banco.
            emprestimoDao.updateReturnDate(id, dataDevolucao);

            livroService.atualizarCopiasDisponiveis(livro);

            connection.commit();
        }
        catch (SQLException | RuntimeException e) {

            try {
                connection.rollback();
            }
            catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }

            // Restauramos os objetos em memória.
            emprestimo.setDataLivroRetornou(null);
            livro.setCopiasDisponiveis(copiasOriginais);

            if (e instanceof SQLException) {
                throw new DbException("Erro ao registrar a devolução." + e);
            }

            throw (RuntimeException) e;
        }
        finally {
            try {
                connection.setAutoCommit(autoCommitOriginal);
            }
            catch (SQLException e) {
                throw new DbException("Erro ao restaurar o AutoCommit." + e);
            }
        }
    }
}
