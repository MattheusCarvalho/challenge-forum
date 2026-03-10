package br.com.alura.forumhub.controller;

import br.com.alura.forumhub.domain.curso.Curso;
import br.com.alura.forumhub.domain.curso.CursoRepository;
import br.com.alura.forumhub.domain.topico.*;
import br.com.alura.forumhub.domain.usuario.Usuario;
import br.com.alura.forumhub.infra.exception.ValidacaoException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/topicos")
public class TopicosController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private CursoRepository cursoRepository;

    // POST /topicos - Criar tópico
    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoTopico> cadastrar(
            @RequestBody @Valid DadosCadastroTopico dados,
            @AuthenticationPrincipal Usuario usuarioLogado,
            UriComponentsBuilder uriBuilder) {

        // Regra de negócio: sem tópicos duplicados (mesmo título + mensagem)
        if (topicoRepository.existsByTituloAndMensagem(dados.titulo(), dados.mensagem())) {
            throw new ValidacaoException("Já existe um tópico com o mesmo título e mensagem.");
        }

        // Busca ou cria curso pelo nome
        Curso curso = cursoRepository.findByNomeIgnoreCase(dados.nomeCurso())
                .orElseGet(() -> {
                    var novoCurso = new Curso(null, dados.nomeCurso(), "Geral");
                    return cursoRepository.save(novoCurso);
                });

        var topico = new Topico(dados.titulo(), dados.mensagem(), usuarioLogado, curso);
        topicoRepository.save(topico);

        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoTopico(topico));
    }

    // GET /topicos - Listar todos os tópicos (paginado, ordenado por dataCriacao
    // ASC)
    @GetMapping
    public ResponseEntity<Page<DadosListagemTopico>> listar(
            @PageableDefault(size = 10, sort = "dataCriacao") Pageable pageable,
            @RequestParam(required = false) String nomeCurso,
            @RequestParam(required = false) Integer ano) {

        Page<Topico> topicos;

        if (nomeCurso != null && ano != null) {
            topicos = topicoRepository.findByCursoNomeAndAno(nomeCurso, ano, pageable);
        } else {
            topicos = topicoRepository.findAllByOrderByDataCriacaoAsc(pageable);
        }

        return ResponseEntity.ok(topicos.map(DadosListagemTopico::new));
    }

    // GET /topicos/{id} - Detalhar tópico específico
    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoTopico> detalhar(@PathVariable Long id) {
        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado com id: " + id));
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    // PUT /topicos/{id} - Atualizar tópico
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoTopico> atualizar(
            @PathVariable Long id,
            @RequestBody DadosAtualizacaoTopico dados,
            @AuthenticationPrincipal Usuario usuarioLogado) {

        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado com id: " + id));

        // Validar que o usuário logado é o autor
        if (!topico.getAutor().getId().equals(usuarioLogado.getId())) {
            throw new ValidacaoException("Você não tem permissão para alterar este tópico.");
        }

        topico.atualizar(dados);
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    // DELETE /topicos/{id} - Excluir tópico
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioLogado) {

        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado com id: " + id));

        // Validar que o usuário logado é o autor
        if (!topico.getAutor().getId().equals(usuarioLogado.getId())) {
            throw new ValidacaoException("Você não tem permissão para excluir este tópico.");
        }

        topicoRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
