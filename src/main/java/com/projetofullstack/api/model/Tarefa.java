package com.projetofullstack.api.model;

import com.projetofullstack.api.dto.TarefaDTO;
import com.projetofullstack.api.model.enums.Prioridade;
import com.projetofullstack.api.model.enums.StatusTarefa;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade Tarefa, conforme diagrama de classes.
 * Relacionamento: * Tarefa -> 1 Projeto.
 */
@Entity
@Table(name = "tarefas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 500)
    private String descricao;

    @Column(name = "data_criacao", nullable = false)
    @Builder.Default
    private LocalDate dataCriacao = LocalDate.now();

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Prioridade prioridade = Prioridade.MEDIA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusTarefa status = StatusTarefa.PENDENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id", nullable = false)
    private Projeto projeto;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    /**
     * Converte a entidade para um DTO (TarefaDTO).
     */
    public TarefaDTO toDTO() {
        return new TarefaDTO(
                this.id,
                this.titulo,
                this.descricao,
                this.dataCriacao,
                this.dataConclusao,
                this.prioridade != null ? this.prioridade.name() : null,
                this.status != null ? this.status.name() : null,
                this.projeto != null ? this.projeto.getId() : null
        );
    }
}
