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
import br.com.mecaniQA.api.dto.PecaRequest;
import br.com.mecaniQA.api.dto.PecaResponse;
import br.com.mecaniQA.api.exception.CodigoBarrasDuplicadoException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.PecaNaoEncontradaException;
import br.com.mecaniQA.api.exception.PersistenciaException;
import br.com.mecaniQA.api.service.PecaService;

/**
 * Endpoints REST de Peca. So conversa com o PecaService (nunca com o repositorio)
 * e trata as excecoes manualmente com try/catch, definindo o Status HTTP de cada caso.
 */
@RestController
@RequestMapping("/pecas")
public class PecaController {

    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody PecaRequest request) {
        try {
            PecaResponse criado = service.cadastrar(request);
            URI local = URI.create("/pecas/" + criado.codigo());
            return ResponseEntity.created(local).body(criado);
        } catch (DadosInvalidosException e) {
            return erro(HttpStatus.BAD_REQUEST, e);
        } catch (CodigoBarrasDuplicadoException e) {
            return erro(HttpStatus.CONFLICT, e);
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
        } catch (PecaNaoEncontradaException e) {
            return erro(HttpStatus.NOT_FOUND, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<?> atualizar(@PathVariable Long codigo, @RequestBody PecaRequest request) {
        try {
            return ResponseEntity.ok(service.atualizar(codigo, request));
        } catch (PecaNaoEncontradaException e) {
            return erro(HttpStatus.NOT_FOUND, e);
        } catch (DadosInvalidosException e) {
            return erro(HttpStatus.BAD_REQUEST, e);
        } catch (CodigoBarrasDuplicadoException e) {
            return erro(HttpStatus.CONFLICT, e);
        } catch (PersistenciaException e) {
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> excluir(@PathVariable Long codigo) {
        try {
            service.excluir(codigo);
            return ResponseEntity.noContent().build();
        } catch (PecaNaoEncontradaException e) {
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
