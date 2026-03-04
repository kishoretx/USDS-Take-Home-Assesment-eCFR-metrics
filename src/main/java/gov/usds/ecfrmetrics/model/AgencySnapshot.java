// src/main/java/gov/usds/ecfrmetrics/model/AgencySnapshot.java
package gov.usds.ecfrmetrics.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class AgencySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Agency agency;

    @Column(nullable = false)
    private LocalDate snapshotDate;

    @Column(nullable = false)
    private long wordCount;

    @Column(nullable = false)
    private long sectionCount;

    @Column(nullable = false, length = 128)
    private String checksum;

    @Column(nullable = false)
    private double regulatoryDensity;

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

    public LocalDate getSnapshotDate() {
        return snapshotDate;
    }

    public void setSnapshotDate(LocalDate snapshotDate) {
        this.snapshotDate = snapshotDate;
    }

    public long getWordCount() {
        return wordCount;
    }

    public void setWordCount(long wordCount) {
        this.wordCount = wordCount;
    }

    public long getSectionCount() {
        return sectionCount;
    }

    public void setSectionCount(long sectionCount) {
        this.sectionCount = sectionCount;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public double getRegulatoryDensity() {
        return regulatoryDensity;
    }

    public void setRegulatoryDensity(double regulatoryDensity) {
        this.regulatoryDensity = regulatoryDensity;
    }
}
