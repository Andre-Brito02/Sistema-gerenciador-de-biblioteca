package model.entities;

import model.entities.enums.StatusEmprestimo;

import java.time.LocalDate;

public class Emprestimo {
    private Long id;
    private Leitor leitor;
    private Livro livro;
    private LocalDate dataEmprestimo = LocalDate.now();
    private LocalDate dataVencimento = dataEmprestimo.plusDays(14);
    private LocalDate dataLivroRetornou = null;
    private StatusEmprestimo status;

    public Emprestimo(){}

    public Emprestimo(Long id, Leitor leitor, Livro livro) {
        this.id = id;
        this.leitor = leitor;
        this.livro = livro;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public void setLeitor(Leitor leitor) {
        this.leitor = leitor;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public LocalDate getDataLivroRetornou() {
        return dataLivroRetornou;
    }

    public void setDataLivroRetornou(LocalDate dataLivroRetornou) {
        this.dataLivroRetornou = dataLivroRetornou;
    }

    public StatusEmprestimo getStatus() {

        if (dataLivroRetornou != null) {
            return StatusEmprestimo.RETURNED;
        }

        if (LocalDate.now().isAfter(dataVencimento)) {
            return StatusEmprestimo.OVERDUE;
        }

        return StatusEmprestimo.ACTIVE;
    }

    @Override
    public String toString() {
        return """
            ===== EMPRÉSTIMO =====
            ID: %d
            Leitor: %s (ID: %d)
            Livro: %s (ID: %d)
            Data do empréstimo: %s
            Data de vencimento: %s
            Data de devolução: %s
            Status: %s
            =====================
            """.formatted(
                id,
                leitor.getNome(),
                leitor.getId(),
                livro.getTitulo(),
                livro.getId(),
                dataEmprestimo,
                dataVencimento,
                dataLivroRetornou != null ? dataLivroRetornou : "Não devolvido",
                getStatus()
        );
    }
}
