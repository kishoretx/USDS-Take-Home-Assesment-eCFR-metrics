// src/main/java/gov/usds/ecfrmetrics/model/AgencyHistoryPoint.java
package gov.usds.ecfrmetrics.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class AgencyHistoryPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Agency agency;

    @Column(nullable = false)
    private LocalDate effectiveDate;

    @Column(nullable = false)
    private long wordsAdded;

    @Column(nullable = false)
    private long wordsRemoved;

    // getters/setters

    public Long getId() {
        return id;
    }

    public Agency getAgency() {
        return agency;
    }

    public void setAgency(Agency agency) {
        this.agency = agency;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public long getWordsAdded() {
        return wordsAdded;
    }

    public void setWordsAdded(long wordsAdded) {
        this.wordsAdded = wordsAdded;
    }

    public long getWordsRemoved() {
        return wordsRemoved;
    }

    public void setWordsRemoved(long wordsRemoved) {
        this.wordsRemoved = wordsRemoved;
    }
}
