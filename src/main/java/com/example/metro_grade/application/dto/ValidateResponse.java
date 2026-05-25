package com.example.metro_grade.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ValidateResponse {
	private boolean success;
	private Data data;

	@Getter
	@AllArgsConstructor
	public static class Data {
		private List<ValidationItem> validations;
	}

	@Getter
	@AllArgsConstructor
	public static class ValidationItem {
		private String id;
		private String title;
		private String status;
		private String guide;
	}
}
