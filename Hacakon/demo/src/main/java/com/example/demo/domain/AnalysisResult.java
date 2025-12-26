package com.example.demo.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deviceId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String analysisContentJson; // LLM이 분석한 결과 JSON을 통째로 저장

    private boolean isPaid = false; // 결제 여부

    @CreationTimestamp // 데이터 생성 시 자동으로 시간 기록
    private LocalDateTime createdAt;

    @Builder
    public AnalysisResult(String deviceId, String analysisContentJson) {
        this.deviceId = deviceId;
        this.analysisContentJson = analysisContentJson;
    }

    // 결제 상태를 변경하는 비즈니스 메서드
    public void markAsPaid() {
        this.isPaid = true;
    }
}