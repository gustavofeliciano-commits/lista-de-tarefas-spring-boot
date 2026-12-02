package br.com.curso.listadetarefas.api.tarefa;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Tarefa t where t.id = :id")
    Optional<Tarefa> buscarParaAlteracao(@Param("id") Long id);
}
