package com.yimgao.springbootvue.domain.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "financial_facts", indexes = {
        @Index(name = "idx_financial_fact_company_fact_year", columnList = "company_id,factName,fiscalYear")
})
public class FinancialFact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(nullable = false, length = 100)
    private String factName;

    @Column(name = "fact_value", nullable = false, precision = 24, scale = 4)
    private BigDecimal value;

    @Column(length = 10)
    private String unit;

    @Column(nullable = false)
    private Integer fiscalYear;

    @Column(length = 10)
    private String fiscalPeriod;

    private LocalDate filedDate;

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getFactName() { return factName; }
    public void setFactName(String factName) { this.factName = factName; }
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Integer getFiscalYear() { return fiscalYear; }
    public void setFiscalYear(Integer fiscalYear) { this.fiscalYear = fiscalYear; }
    public String getFiscalPeriod() { return fiscalPeriod; }
    public void setFiscalPeriod(String fiscalPeriod) { this.fiscalPeriod = fiscalPeriod; }
    public LocalDate getFiledDate() { return filedDate; }
    public void setFiledDate(LocalDate filedDate) { this.filedDate = filedDate; }
}
