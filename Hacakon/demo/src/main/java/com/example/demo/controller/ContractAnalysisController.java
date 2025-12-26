package com.example.demo.controller;

import com.example.demo.dto.ContractAnalysisRequestDto;
import com.example.demo.dto.ExplanationRequestDto;
import com.example.demo.dto.MessageCompositionRequestDto;
import com.example.demo.dto.AnalysisResponseDto;
import com.example.demo.service.ContractAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractAnalysisController {

    private final ContractAnalysisService contractAnalysisService;

    // 생성자를 통한 의존성 주입
    public ContractAnalysisController(ContractAnalysisService contractAnalysisService) {
        this.contractAnalysisService = contractAnalysisService;
    }

    @PostMapping("/upload")
    public ResponseEntity<AnalysisResponseDto> uploadAndAnalyzeFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("deviceId") String deviceId) {
        try {
            // 서비스의 파일 처리 메서드를 호출합니다.
            AnalysisResponseDto response = contractAnalysisService.processAndAnalyzeFile(file, deviceId);
            return ResponseEntity.ok(response);
        }
        catch (IOException e) {
            // 파일 처리 중 에러가 발생하면 500 에러를 반환합니다.
            System.err.println("파일 업로드 및 분석 중 오류 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            // 지원하지 않는 파일 형식 등 잘못된 인자가 들어왔을 때 400 에러를 반환합니다.
            System.err.println("잘못된 요청: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * STAGE 1: 계약서 진단 API
     * @param requestDto 계약서 전체 텍스트를 담은 DTO
     * @return 분석 결과를 담은 DTO
     */
    @PostMapping("/diagnose") // URL도 diagnose로 통일하는 것을 추천합니다.
    public AnalysisResponseDto diagnoseContract(@RequestBody ContractAnalysisRequestDto requestDto) {
        // 여기서 메소드 이름을 analyzeContract -> diagnoseContract 로 변경했습니다.
        return contractAnalysisService.diagnoseContract(requestDto);
    }

    /**
     * STAGE 2: 개별 조항 설명 API
     * @param requestDto 설명이 필요한 이슈 정보를 담은 DTO
     * @return AI가 생성한 쉬운 설명 텍스트
     */
    @PostMapping("/explain")
    public String getExplanation(@RequestBody ExplanationRequestDto requestDto) {
        return contractAnalysisService.getExplanation(requestDto);
    }

    /**
     * STAGE 3: 협상 메시지 작성 API
     * @param requestDto 사용자가 선택한 질문 목록을 담은 DTO
     * @return AI가 생성한 완성된 이메일 초안
     */

    @PostMapping("/compose-message")
    public ResponseEntity<String> composeMessage(@RequestBody MessageCompositionRequestDto requestDto) {
        String message = contractAnalysisService.composeMessage(requestDto);
        return ResponseEntity.ok(message);
    }

    // --- [신규] 분석 결과 조회를 위한 API 엔드포인트 ---
    @GetMapping("/results/{deviceId}")
    public ResponseEntity<AnalysisResponseDto> getAnalysisResults(@PathVariable String deviceId) {
        try {
            AnalysisResponseDto result = contractAnalysisService.getAnalysisResult(deviceId);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            // 해당 deviceId의 결과가 없을 때 404 Not Found 반환
            return ResponseEntity.notFound().build();
        }
    }

    // --- [신규] 결제 성공을 시뮬레이션하기 위한 Mock API 엔드포인트 ---
    @PostMapping("/payment/success/{deviceId}")
    public ResponseEntity<Void> paymentSuccess(@PathVariable String deviceId) {
        try {
            contractAnalysisService.processPayment(deviceId);
            return ResponseEntity.ok().build(); // 성공 시 200 OK 반환
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}