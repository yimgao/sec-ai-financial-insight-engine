package com.yimgao.springbootvue.repository;

import com.yimgao.springbootvue.domain.entity.Company;
import com.yimgao.springbootvue.domain.entity.FinancialFact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FinancialFactRepository extends JpaRepository<FinancialFact, Long> {
    boolean existsByCompanyAndFactNameAndFiscalYearAndFiscalPeriodAndFiledDate(
            Company company, String factName, Integer fiscalYear, String fiscalPeriod, LocalDate filedDate
    );

    List<FinancialFact> findByCompanyAndFactNameInOrderByFiscalYearDesc(Company company, List<String> factNames);
}
