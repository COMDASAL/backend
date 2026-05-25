package com.example.metro_grade.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UploadResponse {
	private boolean success;
	private String sessionId;
}
