package com.example.metro_grade.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.metro_grade.application.dto.UploadResponse;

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
}
