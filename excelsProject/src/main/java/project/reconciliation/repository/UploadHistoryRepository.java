package project.reconciliation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.reconciliation.model.UploadHistory;

public interface UploadHistoryRepository extends JpaRepository<UploadHistory, Long> {
}