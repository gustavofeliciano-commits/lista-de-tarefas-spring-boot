package br.com.curso.listadetarefas.api.tarefa;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class TarefaService {
    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public List<Tarefa> listarTodas() {
        return repository.findAll(Sort.by("id"));
    }

    public Tarefa buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(TarefaService::tarefaNaoEncontrada);
    }

    @Transactional
    public Tarefa criar(String descricao) {
        return repository.save(new Tarefa(validarDescricao(descricao)));
    }

    @Transactional
    public Tarefa atualizar(Long id, String descricao, Boolean concluida) {
        Tarefa tarefa = buscarParaAlteracao(id);
        if (descricao == null && concluida == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a descrição ou o status de conclusão.");
        }
        if (descricao != null) {
            tarefa.alterarDescricao(validarDescricao(descricao));
        }
        if (concluida != null) {
            tarefa.definirConclusao(concluida);
        }
        return tarefa;
    }

    @Transactional
    public Tarefa alternarStatus(Long id) {
        Tarefa tarefa = buscarParaAlteracao(id);
        tarefa.definirConclusao(!tarefa.isConcluida());
        return tarefa;
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(buscarParaAlteracao(id));
    }

    private Tarefa buscarParaAlteracao(Long id) {
        return repository.buscarParaAlteracao(id).orElseThrow(TarefaService::tarefaNaoEncontrada);
    }

    private static ResponseStatusException tarefaNaoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarefa não encontrada.");
    }

    private static String validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma descrição.");
        }
        String texto = descricao.strip();
        if (texto.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use até 255 caracteres na descrição.");
        }
        return texto;
    }
}
