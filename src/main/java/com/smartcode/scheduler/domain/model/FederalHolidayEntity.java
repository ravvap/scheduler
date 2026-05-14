// domain/model/FederalHolidayEntity.java
package com.smartcode.scheduler.domain.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "FEDERAL_HOLIDAYS")
public class FederalHolidayEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "HOLIDAY_DATE", nullable = false, unique = true)
    private LocalDate holidayDate;

    @Column(name = "HOLIDAY_NAME", nullable = false)
    private String holidayName;

    // getters + setters
    public Long getId()                       { return id; }
    public LocalDate getHolidayDate()         { return holidayDate; }
    public void setHolidayDate(LocalDate d)   { this.holidayDate = d; }
    public String getHolidayName()            { return holidayName; }
    public void setHolidayName(String n)      { this.holidayName = n; }
}