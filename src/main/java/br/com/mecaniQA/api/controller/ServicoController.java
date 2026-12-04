package br.com.mecaniQA.api.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mecaniQA.api.dto.ErroResponse;
import br.com.mecaniQA.api.dto.ServicoRequest;
import br.com.mecaniQA.api.dto.ServicoResponse;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.ServicoNaoEncontradoException;
import br.com.mecaniQA.api.exception.PersistenciaException;
import br.com.mecaniQA.api.service.ServicoService;

/**
 * Endpoints REST de Servico. So conversa com o ServicoService (nunca com o repositorio)
 * e trata as excecoes manualmente com try/catch, definindo o Status HTTP de cada caso.
 */
@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody ServicoRequest request) {
        try {
            ServicoResponse criado = service.cadastrar(request);
            URI local = URI.create("/servicos/" + criado.codigo());
            return ResponseEntity.created(local).body(criado);
        } catch (DadosInvalidosException e) {
            return erro(HttpStatus.BAD_REQUEST, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        try {
            return ResponseEntity.ok(service.listar());
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<?> buscarPorCodigo(@PathVariable Long codigo) {
        try {
            return ResponseEntity.ok(service.buscarPorCodigo(codigo));
        } catch (ServicoNaoEncontradoException e) {
            return erro(HttpStatus.NOT_FOUND, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<?> atualizar(@PathVariable Long codigo, @RequestBody ServicoRequest request) {
        try {
            return ResponseEntity.ok(service.atualizar(codigo, request));
        } catch (ServicoNaoEncontradoException e) {
            return erro(HttpStatus.NOT_FOUND, e);
        } catch (DadosInvalidosException e) {
            return erro(HttpStatus.BAD_REQUEST, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> excluir(@PathVariable Long codigo) {
        try {
            service.excluir(codigo);
            return ResponseEntity.noContent().build();
        } catch (ServicoNaoEncontradoException e) {
            return erro(HttpStatus.NOT_FOUND, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    private ResponseEntity<ErroResponse> erro(HttpStatus status, RuntimeException e) {
        return ResponseEntity.status(status)
                .body(ErroResponse.de(status.value(), status.getReasonPhrase(), e.getMessage()));
    }
}
