package com.yimgao.springbootvue.repository;

import com.yimgao.springbootvue.domain.entity.AnalysisReport;
import com.yimgao.springbootvue.domain.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnalysisReportRepository extends JpaRepository<AnalysisReport, Long> {
    List<AnalysisReport> findByCompanyOrderByCreatedAtDesc(Company company);
    Optional<AnalysisReport> findTopByCompanyAndReportTypeOrderByCreatedAtDesc(Company company, String reportType);
}
