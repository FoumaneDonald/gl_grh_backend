package com.tericcabrel.authapi.contrats.repository;

import com.tericcabrel.authapi.contrats.entity.Contrat;
import com.tericcabrel.authapi.employe.entity.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findByOperantIdAndStatutNot(Long operantId, Contrat.StatutContrat statut);
    Optional<Contrat> findByOperantAndStatutNot(Employe operant, Contrat.StatutContrat statut);
    List<Contrat> findByOperantId(Long operantId);
}
