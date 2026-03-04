// src/main/java/gov/usds/ecfrmetrics/model/Agency.java
package gov.usds.ecfrmetrics.model;

import jakarta.persistence.*;

@Entity
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String ecfrAgencyCode;

    @Column(nullable = false)
    private String name;

    // getters/setters

    public Long getId() {
        return id;
    }

    public String getEcfrAgencyCode() {
        return ecfrAgencyCode;
    }

    public void setEcfrAgencyCode(String ecfrAgencyCode) {
        this.ecfrAgencyCode = ecfrAgencyCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
