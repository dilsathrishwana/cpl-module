package com.assembly.cplmodule.repository;

import com.assembly.cplmodule.entity.PaperHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
   public interface PaperHistoryRepository extends JpaRepository<PaperHistory, Long> {
        List<PaperHistory> findByPaperIdOrderByChangedAtAsc(Long paperId);
    }




