package model.dao;

import model.entities.Emprestimo;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoDao {
    void insert(Emprestimo emprestimo);
    void renewDueDate(Long id, LocalDate newDueDate);
    void updateReturnDate(Long id, LocalDate returnDate);
    Emprestimo findById(Long id);
    List<Emprestimo> findAll();
}
