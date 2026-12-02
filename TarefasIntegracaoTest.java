package br.com.curso.listadetarefas.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TarefasIntegracaoTest {
    @LocalServerPort
    private int porta;
    private final HttpClient cliente = HttpClient.newHttpClient();

    @Test
    void gerenciaTarefasPelaApiEPelaTela() throws Exception {
        var listaInicial = requisicao("GET", "/api/tarefas", null, null);
        assertThat(listaInicial.statusCode()).isEqualTo(200);
        assertThat(listaInicial.body()).isEqualTo("[]");

        var invalida = requisicao("POST", "/api/tarefas", "application/json", """
                {"descricao":" "}
                """);
        assertThat(invalida.statusCode()).isEqualTo(400);

        var criada = requisicao("POST", "/api/tarefas", "application/json", """
                {"descricao":"Estudar Spring Boot","concluida":true}
                """);
        assertThat(criada.statusCode()).isEqualTo(201);
        assertThat(criada.body()).contains("Estudar Spring Boot", "\"concluida\":false");
        String rota = URI.create(criada.headers().firstValue("Location").orElseThrow()).getPath();
        String rotaWeb = rota.replace("/api", "");

        assertThat(requisicao("GET", rota, null, null).statusCode()).isEqualTo(200);
        var tela = requisicao("GET", "/tarefas", null, null);
        assertThat(tela.statusCode()).isEqualTo(200);
        assertThat(tela.body()).contains("Estudar Spring Boot", "Pendente");

        var atualizada = requisicao("PUT", rota, "application/json", """
                {"concluida":true}
                """);
        assertThat(atualizada.statusCode()).isEqualTo(200);
        assertThat(atualizada.body()).contains("Estudar Spring Boot", "\"concluida\":true");

        var reaberta = requisicao("PATCH", rota + "/alternar", null, null);
        assertThat(reaberta.statusCode()).isEqualTo(200);
        assertThat(reaberta.body()).contains("\"concluida\":false");

        var editada = requisicao("POST", rotaWeb + "/editar", "application/x-www-form-urlencoded",
                "descricao=Revisar+REST");
        assertThat(editada.statusCode()).isEqualTo(302);
        assertThat(requisicao("GET", rota, null, null).body()).contains("Revisar REST");

        assertThat(requisicao("DELETE", rota, null, null).statusCode()).isEqualTo(204);
        assertThat(requisicao("GET", rota, null, null).statusCode()).isEqualTo(404);
        assertThat(requisicao("DELETE", rota, null, null).statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> requisicao(String metodo, String rota, String tipo, String corpo)
            throws Exception {
        var pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + rota));
        if (tipo != null) {
            pedido.header("Content-Type", tipo);
        }
        var conteudo = corpo == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(corpo, StandardCharsets.UTF_8);
        return cliente.send(pedido.method(metodo, conteudo).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
