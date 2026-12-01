package model.entities;

import java.time.LocalDate;
import java.util.Objects;

public class Leitor {
    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private LocalDate dataRegistro = LocalDate.now();
    private boolean situacaoCadastro = true;

    public Leitor(){}

    public Leitor(
            Long id, String nome, String email, String telefone) {

        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("O nome do leitor deve ser informado.");
        }

        if(email == null || email.isBlank()){
            throw new IllegalArgumentException("O email deve ser informado.");
        }

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("O nome do leitor deve ser informado.");
        }

        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if(email == null || email.isBlank()){
            throw new IllegalArgumentException("O email deve ser informado.");
        }

        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDate dataRegistro) {
        if (dataRegistro == null || dataRegistro.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de registro é inválida.");
        }

        this.dataRegistro = dataRegistro;
    }

    public boolean getSituacaoCadastro() {
        return situacaoCadastro;
    }

    public void setSituacaoCadastro(boolean situacaoCadastro) {
        this.situacaoCadastro = situacaoCadastro;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Leitor leitor = (Leitor) o;
        return Objects.equals(id, leitor.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return """
            ===== LEITOR =====
            ID: %d
            Nome: %s
            E-mail: %s
            Telefone: %s
            Data de registro: %s
            Situação: %s
            ==================
            """.formatted(
                id,
                nome,
                email,
                telefone,
                dataRegistro,
                situacaoCadastro ? "Ativo" : "Inativo"
        );
    }
}
