package br.com.mecaniQA.api.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.mecaniQA.api.dto.PecaRequest;
import br.com.mecaniQA.api.dto.PecaResponse;
import br.com.mecaniQA.api.exception.CodigoBarrasDuplicadoException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.PecaNaoEncontradaException;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.model.CategoriaPeca;
import br.com.mecaniQA.model.Peca;

/**
 * Regras de negocio, validacoes e calculos da entidade Peca.
 * Unica camada que conversa com o PecaRepository.
 */
@Service
public class PecaService {

    private final PecaRepository repository;

    public PecaService(PecaRepository repository) {
        this.repository = repository;
    }

    public PecaResponse cadastrar(PecaRequest request) {
        validar(request);
        if (repository.existsByCodigoBarras(request.codigoBarras(), null)) {
            throw new CodigoBarrasDuplicadoException(
                    "Já existe uma peça com o código de barras "
                    + request.codigoBarras());
        }
        LocalDateTime agora = agora();
        Peca peca = new Peca();
        copiarDados(request, peca);
        peca.setDataCadastro(agora);
        peca.setUltimaAtualizacao(agora);
        return paraResponse(repository.save(peca));
    }

    public List<PecaResponse> listar() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    public PecaResponse buscarPorCodigo(Long codigo) {
        return paraResponse(buscarEntidade(codigo));
    }

    public PecaResponse atualizar(Long codigo, PecaRequest request) {
        Peca peca = buscarEntidade(codigo);
        validar(request);
        if (repository.existsByCodigoBarras(request.codigoBarras(), codigo)) {
            throw new CodigoBarrasDuplicadoException(
                    "Já existe outra peça com o código de barras " + request.codigoBarras());
        }
        copiarDados(request, peca);
        peca.setUltimaAtualizacao(agora());
        return paraResponse(repository.update(peca));
    }

    public void excluir(Long codigo) {
        if (!repository.existsById(codigo)) {
            throw new PecaNaoEncontradaException("Peça com código " + codigo + " não encontrada");
        }
        repository.deleteById(codigo);
    }

    private Peca buscarEntidade(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new PecaNaoEncontradaException("Peça com código " + codigo + " não encontrada"));
    }

    private void validar(PecaRequest r) {
        if (r == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        if (vazio(r.codigoBarras()) || !r.codigoBarras().matches("\\d{8,14}")) {
            throw new DadosInvalidosException("O código de barras deve ter de 8 a 14 dígitos numéricos");
        }
        if (vazio(r.fornecedor())) {
            throw new DadosInvalidosException("O fornecedor é obrigatório");
        }
        if (r.quantidadeEstoque() == null || r.quantidadeEstoque() < 0) {
            throw new DadosInvalidosException("A quantidade em estoque deve ser zero ou maior");
        }
        if (r.precoCusto() == null || r.precoCusto() <= 0) {
            throw new DadosInvalidosException("O preço de custo deve ser maior que zero");
        }
        if (r.precoVenda() == null || r.precoVenda() < r.precoCusto()) {
            throw new DadosInvalidosException(
                    "O preço de venda não pode ser menor que o preço de custo");
        }
        converterCategoria(r.categoria());
    }

    private CategoriaPeca converterCategoria(String categoria) {
        if (vazio(categoria)) {
            throw new DadosInvalidosException("A categoria é obrigatória");
        }
        try {
            return CategoriaPeca.valueOf(categoria.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException("Categoria inválida: " + categoria
                    + ". Valores aceitos: " + Arrays.toString(CategoriaPeca.values()));
        }
    }

    private void copiarDados(PecaRequest r, Peca peca) {
        peca.setCodigoBarras(r.codigoBarras());
        peca.setFornecedor(r.fornecedor().trim());
        peca.setQuantidadeEstoque(r.quantidadeEstoque());
        peca.setPrecoCusto(r.precoCusto());
        peca.setPrecoVenda(r.precoVenda());
        peca.setTamanho(r.tamanho());
        peca.setCor(r.cor());
        peca.setCategoria(converterCategoria(r.categoria()));
    }

    private PecaResponse paraResponse(Peca p) {
        double margem = (p.getPrecoVenda() - p.getPrecoCusto()) / p.getPrecoCusto() * 100;
        double valorEstoque = p.getPrecoCusto() * p.getQuantidadeEstoque();
        return new PecaResponse(p.getCodigo(), p.getCodigoBarras(), p.getFornecedor(), p.getQuantidadeEstoque(),
                p.getPrecoCusto(), p.getPrecoVenda(), arredondar(margem), arredondar(valorEstoque),
                p.getTamanho(), p.getCor(), p.getCategoria(), p.getDataCadastro(), p.getUltimaAtualizacao());
    }

    private static LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
