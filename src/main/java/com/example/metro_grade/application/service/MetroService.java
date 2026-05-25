package com.example.metro_grade.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.metro_grade.application.dto.ResultResponse;
import com.example.metro_grade.domain.StationGradeResult;
import com.example.metro_grade.repository.StationGradeResultRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetroService {

	private final StationGradeResultRepository stationGradeResultRepository;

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
