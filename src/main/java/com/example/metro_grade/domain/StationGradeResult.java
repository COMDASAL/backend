package com.example.metro_grade.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "station_grade_result")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class StationGradeResult {

	@Id
	@Column(name = "swst_no", length = 20)
	private String swstNo; // 역코드

	@Column(name = "swst_nm", length = 50, nullable = false)
	private String swstNm; // 역명

	@Column(length = 50)
	private String hoseon; // 호선 (ex: 4)

	private Integer ranking; // 순위

	@Column(name = "total_score", precision = 5, scale = 2)
	private BigDecimal totalScore; // 종합 스코어 (ex: 100.00)

	// @Column(length = 10)
	// private String grade;

	@Column(name = "type", length = 20)
	private String type; // 구분

	@Column(name = "main_factors", columnDefinition = "TEXT")
	private String mainFactors;
}
