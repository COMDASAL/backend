package com.example.metro_grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.metro_grade.domain.FinalExternalMaster;

@Repository
public interface FinalExternalMasterRepository extends JpaRepository<FinalExternalMaster, String> {
}