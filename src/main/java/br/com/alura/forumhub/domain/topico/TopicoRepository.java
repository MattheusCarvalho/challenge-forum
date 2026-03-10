package br.com.alura.forumhub.domain.topico;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    boolean existsByTituloAndMensagem(String titulo, String mensagem);

    Page<Topico> findAllByOrderByDataCriacaoAsc(Pageable pageable);

    @Query("SELECT t FROM Topico t WHERE LOWER(t.curso.nome) = LOWER(:nomeCurso) AND YEAR(t.dataCriacao) = :ano")
    Page<Topico> findByCursoNomeAndAno(@Param("nomeCurso") String nomeCurso, @Param("ano") int ano, Pageable pageable);
}
