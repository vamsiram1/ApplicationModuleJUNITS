package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.application.dto.CampusDetailsDTO;
import com.application.dto.CampusDropdownDTO;
import com.application.dto.CampusDto;
import com.application.dto.GenericDropdownDTO;
import com.application.entity.Campus;
import com.application.entity.Zone;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CampusRepositoryTest {

    @Autowired
    private CampusRepository campusRepository;

    @Test
    void testFindActiveCampusesByZoneId() {
        List<Campus> result = campusRepository.findActiveCampusesByZoneId(1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindByCityCityId() {
        List<Campus> result = campusRepository.findByCityCityId(1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindCampusByCampaignId() {
        List<Campus> result = campusRepository.findCampusByCampaignId(1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindByZoneZoneId() {
        List<Campus> result = campusRepository.findByZoneZoneId(1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindCampusDetailsById() {
        Optional<CampusDetailsDTO> result = campusRepository.findCampusDetailsById(1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindActiveCampusesByBusinessTypeName() {
        List<CampusDropdownDTO> result = campusRepository.findActiveCampusesByBusinessTypeName("SCHOOL");
        assertThat(result).isNotNull();
    }

    @Test
    void testFindAllActiveCampusesForDropdown() {
        List<GenericDropdownDTO> result = campusRepository.findAllActiveCampusesForDropdown();
        assertThat(result).isNotNull();
    }

    @Test
    void testFindSchoolCampusesByZone() {
        List<Campus> result = campusRepository.findSchoolCampusesByZone(2, 1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindCollegeCampusesByZone() {
        List<Campus> result = campusRepository.findCollegeCampusesByZone(1, 1);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindCollegeCampuses() {
        List<Campus> result = campusRepository.findCollegeCampuses(1);
        assertThat(result).isNotNull();
    }
}
