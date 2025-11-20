package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.RelatedQuestions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RelatedQuestionsRepository extends JpaRepository<RelatedQuestions, Integer>,
        JpaSpecificationExecutor<RelatedQuestions> {

}
