package com.example.metro_grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.metro_grade.domain.SubwayStationInfo;

@Repository
public interface SubwayStationInfoRepository extends JpaRepository<SubwayStationInfo, String> {
}
