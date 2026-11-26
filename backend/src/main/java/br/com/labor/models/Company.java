package br.com.labor.models;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Hiring company (legacy model {@code Empresa}). */
@Entity
@Table(name = "companies")
public class Company extends Account {

    /** Digits only. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "cnpj", length = 14, nullable = false, columnDefinition = "char(14)")
    private String cnpj;

    /** Legacy {@code ramo}. */
    @Column(name = "industry", length = 100, nullable = false)
    private String industry;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "logo_path")
    private String logoPath;

    @Override
    public AccountType type() {
        return AccountType.COMPANY;
    }

    @Override
    public String getPicturePath() {
        return logoPath;
    }

    @Override
    public void setPicturePath(String picturePath) {
        this.logoPath = picturePath;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
