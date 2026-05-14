// domain/irepository/IFederalHolidayRepository.java
package com.smartcode.scheduler.domain.irepository;

import com.smartcode.scheduler.domain.model.FederalHolidayEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository("federalHolidayRepository")
public interface IFederalHolidayRepository
        extends JpaRepository<FederalHolidayEntity, Long> {

    boolean existsByHolidayDate(LocalDate date);
}