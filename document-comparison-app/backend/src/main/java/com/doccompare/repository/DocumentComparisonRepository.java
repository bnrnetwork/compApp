package com.doccompare.repository;

import com.doccompare.model.DocumentComparison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DocumentComparisonRepository extends JpaRepository<DocumentComparison, Long> {
    
    List<DocumentComparison> findBySourceFilenameAndTargetFilename(String sourceFilename, String targetFilename);
    
    List<DocumentComparison> findByComparisonType(String comparisonType);
    
    List<DocumentComparison> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT dc FROM DocumentComparison dc ORDER BY dc.createdAt DESC")
    List<DocumentComparison> findAllOrderByCreatedAtDesc();
    
    @Query("SELECT dc FROM DocumentComparison dc WHERE dc.similarityScore >= ?1")
    List<DocumentComparison> findBySimilarityScoreGreaterThanEqual(Double minScore);
}
