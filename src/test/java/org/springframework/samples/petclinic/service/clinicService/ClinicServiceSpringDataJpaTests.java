package org.springframework.samples.petclinic.service.clinicService;

import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.junit.Test;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * <p> Integration test using the 'Spring Data' profile.
 *
 * @author Michael Isvy
 * @see AbstractClinicServiceTests AbstractClinicServiceTests for more details. </p>
 */

@SpringBootTest
@RunWith(SpringJUnit4ClassRunner.class)
@ActiveProfiles("spring-data-jpa, hsqldb")
public class ClinicServiceSpringDataJpaTests extends AbstractClinicServiceTests {

	@PersistenceContext
private EntityManager entityManager;

@Test
@Transactional
public void shouldPersistVisitStatusAcrossReload() {

    Visit visit = clinicService.findVisitById(1);

    assertThat(visit).isNotNull();

    visit.changeStatus(VisitStatus.COMPLETED);

    clinicService.saveVisit(visit);

    entityManager.flush();
    entityManager.clear();

    Visit reloadedVisit = clinicService.findVisitById(1);

    assertThat(reloadedVisit.getStatus())
        .isEqualTo(VisitStatus.COMPLETED);
}

}
