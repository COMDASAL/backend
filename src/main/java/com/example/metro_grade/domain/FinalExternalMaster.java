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
@Table(name = "final_external_master")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class FinalExternalMaster {

	@Id
	@Column(name = "swst_no", length = 20)
	private String swstNo;

	@Column(name = "swst_nm", length = 50, nullable = false)
	private String swstNm;

	@Column(name = "adm_dr_nm", length = 50)
	private String admDrNm;

	@Column(name = "adm_dr_cd", length = 20)
	private String admDrCd;

	@Column(name = "cm_cd_cnt")
	private Integer cmCdCnt;

	@Column(name = "total_facility_cnt")
	private Integer totalFacilityCnt;

	@Column(name = "univ_cnt")
	private Integer univCount;

	@Column(name = "long_term_foreigner_pop")
	private BigDecimal longTermForeignerPop;

	@Column(name = "elderly_male_pop")
	private BigDecimal elderlyMalePop;

	@Column(name = "elderly_female_pop")
	private BigDecimal elderlyFemalePop;

	@Column(name = "entertainment_visitor_cnt")
	private BigDecimal entertainmentVisitorCnt;
}
