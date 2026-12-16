package com.ifrn.chamados.interaction;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    @EntityGraph(attributePaths = "user")
    List<Interaction> findByTicketIdOrderByDateTimeAscIdAsc(Long ticketId);
}
