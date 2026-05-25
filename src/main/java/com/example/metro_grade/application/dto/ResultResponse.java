package com.example.metro_grade.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResultResponse {
	private boolean success;
	private List<StationResult> data;

	@Getter
	@AllArgsConstructor
	public static class StationResult {
		private String id;
		private int rank;
		private String SWST_NM;
		private String line;
		private double score;
		private String type;
		private List<Factor> mainFactors;
	}

	@Getter
	@AllArgsConstructor
	public static class Factor {
		private String factor;
		private double value;
	}
}
