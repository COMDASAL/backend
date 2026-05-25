package com.example.metro_grade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.metro_grade.domain.StationGradeResult;

@Repository
public interface StationGradeResultRepository extends JpaRepository<StationGradeResult, String> {
	List<StationGradeResult> findAllByOrderByRankingAsc();
}
