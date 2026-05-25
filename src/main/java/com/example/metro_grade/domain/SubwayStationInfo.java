package com.example.metro_grade.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "subway_station_info")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SubwayStationInfo {
	@Id
	@Column(name = "swst_no", length = 20)
	private String swstNo;

	@Column(name = "swst_nm", length = 50, nullable = false)
	private String swstNm;

	@Column(length = 50)
	private String hoseon;

	@Column(name = "adm_dr_nm", length = 50)
	private String admDrNm;

	@Column(name = "adm_dr_cd", length = 20)
	private String admDrCd;

	@Column(name = "sigungu_cd", length = 20)
	private String sigunguCd;

	@Column(name = "sigungu_nm", length = 50)
	private String sigunguNm;
}
