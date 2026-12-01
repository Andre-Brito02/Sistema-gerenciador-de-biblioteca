package model.entities;

import java.util.Objects;

public class Livro {
    private Long id;
    private String titulo;
    private String autor;
    private String codigoISBN;
    private String categoria;
    private Integer anoPublicacao;
    private Integer totalCopias = 0;
    private Integer copiasDisponiveis = 0;
    private boolean situacao = true;

    public Livro() {
    }

    public Livro(Long id, String titulo, String autor, String codigoISBN,
            String categoria, Integer anoPublicacao) {

        if (titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("O título do livro deve ser informado.");
        }

        if (autor == null || autor.isBlank()){
            throw new IllegalArgumentException("O nome do autor deve ser informado.");
        }

        if (codigoISBN == null || codigoISBN.isBlank()){
            throw new IllegalArgumentException("O código ISBN deve ser informado.");
        }

        if (categoria == null || categoria.isBlank()){
            throw new IllegalArgumentException("A categoria do livro deve ser informada.");
        }

        if(anoPublicacao == null || anoPublicacao <= 0){
            throw new IllegalArgumentException("O ano de publicação deve ser maior que zero.");
        }

        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.codigoISBN = codigoISBN;
        this.categoria = categoria;
        this.anoPublicacao = anoPublicacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getCodigoISBN() {
        return codigoISBN;
    }

    public void setCodigoISBN(String codigoISBN) {
        this.codigoISBN = codigoISBN;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(Integer anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public Integer getTotalCopias() {
        return totalCopias;
    }

    public void setTotalCopias(Integer totalCopias) {
        if (totalCopias == null || totalCopias < 0) {
            throw new IllegalArgumentException("A quantidade total de cópias não pode ser negativa.");
        }

        if (totalCopias < copiasDisponiveis) {
            throw new IllegalArgumentException("A quantidade total não pode ser menor que a quantidade disponível.");
        }

        this.totalCopias = totalCopias;
    }

    public Integer getCopiasDisponiveis() {
        return copiasDisponiveis;
    }

    public void setCopiasDisponiveis(Integer copiasDisponiveis) {
        if (copiasDisponiveis == null || copiasDisponiveis < 0) {
            throw new IllegalArgumentException("A quantidade disponível deve ser maior ou igual a zero.");
        }

        if (copiasDisponiveis > totalCopias) {
            throw new IllegalArgumentException("A quantidade disponível não pode superar o total de cópias.");
        }

        this.copiasDisponiveis = copiasDisponiveis;
    }

    public boolean getSituacao() {
        return situacao;
    }

    public void setSituacao(boolean situacao) {
        this.situacao = situacao;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Livro livro = (Livro) o;
        return Objects.equals(id, livro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public boolean temCopiasDisponiveis() {
        return copiasDisponiveis > 0;
    }

    public void registrarEmprestimo() {
        if (copiasDisponiveis <= 0) {
            throw new IllegalStateException("Não existem cópias disponíveis para empréstimo.");
        }

        setCopiasDisponiveis(copiasDisponiveis - 1);
    }

    public void registrarDevolucao() {
        if (copiasDisponiveis >= totalCopias) {
            throw new IllegalStateException("Todas as cópias já estão disponíveis.");
        }

        setCopiasDisponiveis(copiasDisponiveis + 1);
    }

    @Override
    public String toString() {
        return """
            ===== LIVRO =====
            ID: %d
            Título: %s
            Autor: %s
            ISBN: %s
            Categoria: %s
            Ano de publicação: %d
            Total de cópias: %d
            Cópias disponíveis: %d
            Situação: %s
            =================
            """.formatted(
                id,
                titulo,
                autor,
                codigoISBN,
                categoria,
                anoPublicacao,
                totalCopias,
                copiasDisponiveis,
                situacao ? "Ativo" : "Inativo"
        );
    }
}
