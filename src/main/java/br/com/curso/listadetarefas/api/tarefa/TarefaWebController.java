package br.com.curso.listadetarefas.api.tarefa;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TarefaWebController {
    private final TarefaService service;

    public TarefaWebController(TarefaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/tarefas";
    }

    @GetMapping("/tarefas")
    public String listar(Model model) {
        model.addAttribute("tarefas", service.listarTodas());
        return "tarefas";
    }

    @PostMapping("/tarefas")
    public String criar(@RequestParam String descricao, RedirectAttributes redirect) {
        try {
            service.criar(descricao);
        } catch (ResponseStatusException erro) {
            mostrarErroDeDescricao(redirect, erro);
            redirect.addFlashAttribute("descricaoNova", descricao);
        }
        return "redirect:/tarefas";
    }

    @PostMapping("/tarefas/{id}/editar")
    public String editar(@PathVariable Long id, @RequestParam String descricao, RedirectAttributes redirect) {
        try {
            service.atualizar(id, descricao, null);
        } catch (ResponseStatusException erro) {
            mostrarErroDeDescricao(redirect, erro);
        }
        return "redirect:/tarefas";
    }

    @PostMapping("/tarefas/{id}/alternar")
    public String alternar(@PathVariable Long id) {
        service.alternarStatus(id);
        return "redirect:/tarefas";
    }

    @PostMapping("/tarefas/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        service.deletar(id);
        return "redirect:/tarefas";
    }

    private void mostrarErroDeDescricao(RedirectAttributes redirect, ResponseStatusException erro) {
        if (erro.getStatusCode() != HttpStatus.BAD_REQUEST) {
            throw erro;
        }
        redirect.addFlashAttribute("erro", erro.getReason());
    }
}
