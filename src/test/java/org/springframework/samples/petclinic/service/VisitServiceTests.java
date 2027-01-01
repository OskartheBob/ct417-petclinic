package org.springframework.samples.petclinic.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;
import org.springframework.samples.petclinic.repository.OwnerRepository;
import org.springframework.samples.petclinic.repository.PetRepository;
import org.springframework.samples.petclinic.repository.PetTypeRepository;
import org.springframework.samples.petclinic.repository.SpecialtyRepository;
import org.springframework.samples.petclinic.repository.VetRepository;
import org.springframework.samples.petclinic.repository.VisitRepository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class VisitServiceTests {

    @Mock
    private PetRepository petRepository;

    @Mock
    private VetRepository vetRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private VisitRepository visitRepository;

    @Mock
    private SpecialtyRepository specialtyRepository;

    @Mock
    private PetTypeRepository petTypeRepository;

    @InjectMocks
    private ClinicServiceImpl clinicService;

    private Visit visit;

    @Before
    public void setup() {
        visit = new Visit();
        visit.setId(1);
    }

    @Test
    public void acceptedStatusChangeIsSaved() {

        given(visitRepository.findById(1)).willReturn(visit);

        Visit updated = clinicService.changeVisitStatus(
            1, VisitStatus.COMPLETED
        );

        assertEquals(VisitStatus.COMPLETED, updated.getStatus());
        verify(visitRepository).save(visit);
    }

    @Test
    public void forbiddenStatusChangeIsNotSaved() {

        visit.changeStatus(VisitStatus.COMPLETED);

        given(visitRepository.findById(1)).willReturn(visit);

        try {
            clinicService.changeVisitStatus(1, VisitStatus.SCHEDULED);
            fail("Expected InvalidVisitStatusTransitionException");
        } catch (org.springframework.samples.petclinic.model.InvalidVisitStatusTransitionException exception) {
            assertEquals(VisitStatus.COMPLETED, visit.getStatus());
        }

        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    public void missingVisitIsRejected() {

        given(visitRepository.findById(99)).willReturn(null);

        try {
            clinicService.changeVisitStatus(99, VisitStatus.COMPLETED);
            fail("Expected VisitNotFoundException");
        } catch (VisitNotFoundException exception) {
            verify(visitRepository, never()).save(any(Visit.class));
        }
    }
}
