package project.reconciliation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.reconciliation.model.ComparisonResult;

/*
 * Repository interface for ComparisonResult
 * Provides built-in CRUD operations:
 *  - save()
 *  - findAll()
 *  - findById()
 *  - delete()
 */
public interface ComparisonResultRepository 
        extends JpaRepository<ComparisonResult, Long> {

    // No code needed — Spring provides everything automatically

}