package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.Statistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatisticsRepository extends JpaRepository<Statistics, Integer> {

}
