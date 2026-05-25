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
	private String swstNo;

	@Column(name = "swst_nm", length = 50, nullable = false)
	private String swstNm;

	private Integer ranking;

	@Column(name = "total_score")
	private BigDecimal totalScore;

	@Column(length = 10)
	private String grade;
}
