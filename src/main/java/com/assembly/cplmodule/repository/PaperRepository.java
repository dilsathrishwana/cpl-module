package com.assembly.cplmodule.repository;



import com.assembly.cplmodule.entity.Paper;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaperRepository extends JpaRepository<Paper, Long> {
}