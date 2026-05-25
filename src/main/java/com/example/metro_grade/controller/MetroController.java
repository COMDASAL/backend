package com.example.metro_grade.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.metro_grade.application.dto.ResultResponse;
import com.example.metro_grade.application.dto.UploadResponse;
import com.example.metro_grade.application.dto.ValidateResponse;
import com.example.metro_grade.application.service.MetroService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class MetroController {

	private final MetroService metroService;

	@PostMapping("/files/upload")
	public ResponseEntity<UploadResponse> uploadFiles(
		@RequestParam("internalFile") MultipartFile internalFile,
		@RequestParam("externalFile") MultipartFile externalFile) {

		String sessionId = UUID.randomUUID().toString();

		try {
			metroService.storeFiles(sessionId, internalFile, externalFile);
			return ResponseEntity.ok(new UploadResponse(true, sessionId));
		} catch (IOException e) {
			// 파일 입출력 오류 처리
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new UploadResponse(false, "파일 저장 중 서버 오류 발생: " + e.getMessage()));
		}
	}

	@GetMapping("/files/validate")
	public ResponseEntity<ValidateResponse> validateData(@RequestParam("sessionId") String sessionId) {

		// // 하드코딩
		// List<ValidateResponse.ValidationItem> items = List.of(
		// 	new ValidateResponse.ValidationItem("1", "필수 시트 존재 여부", "success", ""),
		// 	new ValidateResponse.ValidationItem("2", "결측치 및 무결성 검사", "error", "내부데이터의 '승하차인원' 컬럼에 3개의 Null 값이 있습니다.")
		// );

		List<ValidateResponse.ValidationItem> items = metroService.validateUploadedFiles(sessionId);

		return ResponseEntity.ok(new ValidateResponse(true, new ValidateResponse.Data(items)));	}

	@PostMapping("/analyze/start")
	public ResponseEntity<?> startAnalyze(@RequestParam("sessionId") String sessionId) {

		metroService.runAiAnalysis(sessionId);

		return ResponseEntity.ok(Map.of("success", true));
	}

	@GetMapping(value = "/analyze/progress", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter streamProgress(@RequestParam("sessionId") String sessionId) {
		SseEmitter emitter = new SseEmitter(300_000L);

		ExecutorService executor = Executors.newSingleThreadExecutor();
		executor.execute(() -> {
			try {
				for (int i = 1; i <= 5; i++) {
					Thread.sleep(1500);
					int progress = i * 20;
					String log = progress == 100 ? "분석 완료" : "역 반경 공간 데이터 추출 중... (" + progress + "%)";

					emitter.send(SseEmitter.event()
						.name("message")
						.data(Map.of("progress", progress, "step", i, "log", log)));
				}
				emitter.complete();
			} catch (Exception e) {
				emitter.completeWithError(e);
			}
		});
		executor.shutdown();
		return emitter;
	}

	@GetMapping("/analyze/result")
	public ResponseEntity<ResultResponse> getResult(@RequestParam("sessionId") String sessionId) {

		ResultResponse response = metroService.getAnalysisResult(sessionId);

		// // Mock data 하드코딩
		// List<ResultResponse.Factor> factors1 = List.of(
		// 	new ResultResponse.Factor("일평균 승하차 높음", 1.7),
		// 	new ResultResponse.Factor("외국인 응대 비중 높음", 0.3)
		// );
		//
		// List<ResultResponse.StationResult> mockData = List.of(
		// 	new ResultResponse.StationResult("1", 1, "명동(4호선)", "4", 100.0, "정규", factors1),
		// 	new ResultResponse.StationResult("2", 2, "서울(1호선)", "1", 99.28, "정규", factors1)
		// );

		return ResponseEntity.ok(response);
	}

	@GetMapping("/analyze/report/download")
	public ResponseEntity<?> downloadReport(@RequestParam("sessionId") String sessionId) {
		try {
			byte[] excelContent = metroService.getDownloadReport(sessionId);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			headers.setContentDispositionFormData("attachment", "ranking_266_main.xlsx");

			return ResponseEntity.ok()
				.headers(headers)
				.body(excelContent);

		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("success", false, "message", e.getMessage()));

		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("success", false, "message", "리포트 다운로드 중 서버 오류 발생: " + e.getMessage()));
		}
	}
}
