package com.example.metro_grade.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.metro_grade.application.dto.UploadResponse;
import com.example.metro_grade.application.dto.ValidateResponse;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class MetroController {

	@PostMapping("/files/upload")
	public ResponseEntity<UploadResponse> uploadFiles(
		@RequestParam("internalFile") MultipartFile internalFile,
		@RequestParam("externalFile") MultipartFile externalFile) {

		String sessionId = UUID.randomUUID().toString();

		// service 호출

		return ResponseEntity.ok(new UploadResponse(true, sessionId));
	}

	@GetMapping("/files/validate")
	public ResponseEntity<ValidateResponse> validateData(@RequestParam("sessionId") String sessionId) {
		// Service 호출

		// 하드코딩
		List<ValidateResponse.ValidationItem> items = List.of(
			new ValidateResponse.ValidationItem("1", "필수 시트 존재 여부", "success", ""),
			new ValidateResponse.ValidationItem("2", "결측치 및 무결성 검사", "error", "내부데이터의 '승하차인원' 컬럼에 3개의 Null 값이 있습니다.")
		);

		return ResponseEntity.ok(new ValidateResponse(true, new ValidateResponse.Data(items)));
	}

	@PostMapping("/analyze/start")
	public ResponseEntity<?> startAnalyze(@RequestParam("sessionId") String sessionId) {
		// Service
		return ResponseEntity.ok(Map.of("success", true));
	}
}
