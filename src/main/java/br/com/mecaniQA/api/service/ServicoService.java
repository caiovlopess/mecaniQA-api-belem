package br.com.mecaniQA.api.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.mecaniQA.api.dto.ServicoRequest;
import br.com.mecaniQA.api.dto.ServicoResponse;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.ServicoNaoEncontradoException;
import br.com.mecaniQA.api.repository.ServicoRepository;
import br.com.mecaniQA.model.Servico;

/**
 * Regras de negocio, validacoes e calculos da entidade Servico.
 * Unica camada que conversa com o ServicoRepository.
 */
@Service
public class ServicoService {

    private final ServicoRepository repository;

    public ServicoService(ServicoRepository repository) {
        this.repository = repository;
    }

    public ServicoResponse cadastrar(ServicoRequest request) {
        validar(request);
        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Servico servico = new Servico();
        copiarDados(request, servico);
        servico.setDataCriacao(agora);
        servico.setUltimaAtualizacao(agora);
        return paraResponse(repository.save(servico));
    }

    public List<ServicoResponse> listar() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    public ServicoResponse buscarPorCodigo(Long codigo) {
        return paraResponse(buscarEntidade(codigo));
    }

    public ServicoResponse atualizar(Long codigo, ServicoRequest request) {
        Servico servico = buscarEntidade(codigo);
        validar(request);
        copiarDados(request, servico);
        servico.setUltimaAtualizacao(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return paraResponse(repository.update(servico));
    }

    public void excluir(Long codigo) {
        if (!repository.existsById(codigo)) {
            throw new ServicoNaoEncontradoException("Serviço com código " + codigo + " não encontrado");
        }
        repository.deleteById(codigo);
    }

    private Servico buscarEntidade(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new ServicoNaoEncontradoException("Serviço com código " + codigo + " não encontrado"));
    }

    private void validar(ServicoRequest r) {
        if (r == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        if (r.nome() == null || r.nome().trim().length() < 3 || r.nome().trim().length() > 100) {
            throw new DadosInvalidosException("O nome do serviço deve ter entre 3 e 100 caracteres");
        }
        if (r.tempoEstimadoMinutos() == null || r.tempoEstimadoMinutos() <= 0) {
            throw new DadosInvalidosException("O tempo estimado deve ser maior que zero minuto");
        }
        if (r.custo() == null || r.custo() < 0) {
            throw new DadosInvalidosException("O custo deve ser zero ou maior");
        }
    }

    private void copiarDados(ServicoRequest r, Servico servico) {
        servico.setNome(r.nome().trim());
        servico.setTempoEstimadoMinutos(r.tempoEstimadoMinutos());
        servico.setCusto(r.custo());
    }

    private ServicoResponse paraResponse(Servico s) {
        double custoPorHora = Math.round(s.getCusto() / (s.getTempoEstimadoMinutos() / 60.0) * 100.0) / 100.0;
        return new ServicoResponse(s.getCodigo(), s.getNome(), s.getTempoEstimadoMinutos(), s.getCusto(),
                custoPorHora, s.getDataCriacao(), s.getUltimaAtualizacao());
    }
}
