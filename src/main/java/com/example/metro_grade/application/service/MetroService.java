package com.example.metro_grade.application.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.metro_grade.application.dto.ResultResponse;
import com.example.metro_grade.application.dto.ValidateResponse;
import com.example.metro_grade.domain.StationGradeResult;
import com.example.metro_grade.repository.StationGradeResultRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetroService {

	private final StationGradeResultRepository stationGradeResultRepository;
	// 엑셀 파일 임시 저장 디렉 경로
	private final String UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "uploads";

	/**
	 * 프론트가 업로드한 내부/외부 파일을 서버 물리 폴더에 저장
	 */
	public void storeFiles(String sessionId, MultipartFile internalFile, MultipartFile externalFile) throws
		IOException {
		// uploads 폴더가 없으면 자동 생성
		Path uploadPath = Paths.get(UPLOAD_DIR);
		if (!Files.exists(uploadPath)) {
			Files.createDirectories(uploadPath);
		}

		// 파일명이 충돌나거나 유실되지 않도록 sessionId를 접두사로 붙여서 저장
		String internalFileName = sessionId + "_internal_" + internalFile.getOriginalFilename();
		String externalFileName = sessionId + "_external_" + externalFile.getOriginalFilename();

		internalFile.transferTo(new File(UPLOAD_DIR + File.separator + internalFileName));
		externalFile.transferTo(new File(UPLOAD_DIR + File.separator + externalFileName));

		log.info("파일 업로드 성공 - 세션 ID: {}, 저장 경로: {}", sessionId, UPLOAD_DIR);
	}

	/**
	 * 업로드된 파일의 무결성을 Apache POI 등을 활용해 검증하는 로직
	 */
	public List<ValidateResponse.ValidationItem> validateUploadedFiles(String sessionId) {
		// TODO: (추후 고도화 단계) Apache POI를 이용해 uploads 폴더 속 해당 세션 파일들을 열어 필수 시트/결측치를 체크하는 실제 로직 배치 가능
		// 현재는 프론트엔드가 에러 핸들링 화면을 테스트해볼 수 있도록 정상 규격의 리스트 형태로 뼈대 반환
		return List.of(
			new ValidateResponse.ValidationItem("1", "필수 시트 존재 여부", "success", ""),
			new ValidateResponse.ValidationItem("2", "결측치 및 무결성 검사", "success", "")
		);
	}

	/**
	 * 백엔드 자바에서 백그라운드로 파이썬 AI 모델 호출 및 실행하는 로직
	 */
	public void runAiAnalysis(String sessionId) {
		// 긴 시간이 걸리는 AI 연산이므로 톰캣 스레드가 뻗지 않게 비동기(멀티스레드) 방식으로 백그라운드 파이썬 구동
		new Thread(() -> {
			try {
				log.info("파이썬 AI 분석 엔진 구동 시작 - 세션 ID: {}", sessionId);

				// 가상환경 파이썬 경로 혹은 로컬 파이썬 명령어 맵핑 (본인 개발 환경에 맞춤 필요)
				String pythonPath = "python";
				String scriptPath = System.getProperty("user.dir") + File.separator + "pipeline" + File.separator + "scripts" + File.separator + "step5_6_train_and_shap.py";

				// ProcessBuilder를 이용해 자바가 파이썬 터미널 명령어를 직접 대신 실행
				ProcessBuilder processBuilder = new ProcessBuilder(pythonPath, scriptPath, sessionId);
				processBuilder.redirectErrorStream(true); // 파이썬 에러 로그를 통합해서 받음

				Process process = processBuilder.start();

				// 파이썬 처리가 끝날 때까지 자바 백그라운드 스레드가 조용히 대기
				int exitCode = process.waitFor();
				if (exitCode == 0) {
					log.info("파이썬 분석 완료 및 모델 연산 정상 종료 - 세션 ID: {}", sessionId);
					// TODO: 파이썬이 연산 끝내고 DB(station_grade_result)에 결과 한 바퀴 밀어 넣도록 연계 설계
				} else {
					log.error("파이썬 스크립트 실행 중 에러 발생. 에러 코드: {}", exitCode);
				}
			} catch (Exception e) {
				log.error("AI 분석 파이프라인 비동기 실행 중 치명적 오류 발생", e);
			}
		}).start();
	}

	/**
	 * DB에서 최종 순위 데이터를 가져와 프론트엔드 DTO 포맷으로 가공 및 변환
	 */
	public ResultResponse getAnalysisResult(String sessionId) {
		// Repository로 랭킹 순으로 정렬된 DB 데이터 조회
		List<StationGradeResult> results = stationGradeResultRepository.findAllByOrderByRankingAsc();

		List<ResultResponse.StationResult> stationResults = results.stream().map(station -> {

			// 주요 기여 요인 배열 구조로 파싱
			List<ResultResponse.Factor> factors = parseMainFactors(station.getMainFactors());

			return new ResultResponse.StationResult(
				station.getSwstNo(),       // id
				station.getRanking(),      // rank
				station.getSwstNm(),       // SWST_NM
				station.getHoseon(),       // line
				station.getTotalScore() != null ? station.getTotalScore().doubleValue() : 0.0, // score
				station.getType(),         // type
				factors                    // mainFactors (파싱된 배열)
			);
		}).collect(Collectors.toList());

		return new ResultResponse(true, stationResults);
	}

	/**
	 * 파이썬 연산이 최종 드롭해둔 결과 엑셀 파일(.xlsx)의 바이너리 바이트를 읽어 다운로드로 쏴주는 로직
	 */
	public byte[] getDownloadReport(String sessionId) throws IOException {
		// 파이썬이 최종 산출물로 뽑아내기로 명세한 경로 파일 매핑
		String reportPathStr = System.getProperty("user.dir") + File.separator + "output" + File.separator + "ranking_266_main.xlsx";
		File reportFile = new File(reportPathStr);

		if (!reportFile.exists()) {
			// 아직 파이썬이 결과 파일을 안 만들었거나 분석 전이라면 에러 대용 임시 가짜 바이트 반환
			throw new IllegalArgumentException("아직 최종 결과 리포트 파일이 생성되지 않았습니다.");
		}

		// 파일의 모든 바이너리 바이트를 통째로 읽어서 반환
		return Files.readAllBytes(reportFile.toPath());
	}

	/**
	 * "일평균 승하차 높음 (+1.7), 외국어 응대 비중 높음 (+0.3)" 형태의 문자열을 쪼개는 헬퍼 메서드
	 */
	private List<ResultResponse.Factor> parseMainFactors(String rawFactors) {
		List<ResultResponse.Factor> factors = new ArrayList<>();
		if (rawFactors == null || rawFactors.isBlank()) {
			return factors;
		}

		try {
			// 콤마 단위로 1차 분리
			String[] parts = rawFactors.split(", ");
			for (String part : parts) {
				int openParen = part.lastIndexOf("(");
				int closeParen = part.lastIndexOf(")");

				if (openParen != -1 && closeParen != -1) {
					// 괄호 앞부분 텍스트 추출 (ex: "일평균 승하차 높음")
					String factorName = part.substring(0, openParen).trim();
					// 괄호 내부 수치 추출 (ex: "+1.7" -> 1.7)
					String valueStr = part.substring(openParen + 1, closeParen).replace("+", "").trim();
					double value = Double.parseDouble(valueStr);

					factors.add(new ResultResponse.Factor(factorName, value));
				}
			}
		} catch (Exception e) {
			// 파싱 중 에러 발생 시 시스템이 뻗지 않도록 예외 처리 후 빈 리스트 혹은 기본값 반환
			return new ArrayList<>();
		}
		return factors;
	}
}
