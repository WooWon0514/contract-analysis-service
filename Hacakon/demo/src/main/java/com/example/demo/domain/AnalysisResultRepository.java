package com.example.demo.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    // Device ID로 분석 결과를 찾는 메서드
    Optional<AnalysisResult> findByDeviceId(String deviceId);
}