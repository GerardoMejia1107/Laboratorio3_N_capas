package com.gerardo.laboratorio3.services;

import com.gerardo.laboratorio3.common.SpecimenMapper;
import com.gerardo.laboratorio3.dto.request.CreateSpecimenRequest;
import com.gerardo.laboratorio3.dto.request.UpdateSpecimenRequest;
import com.gerardo.laboratorio3.dto.response.PageableResponse;
import com.gerardo.laboratorio3.dto.response.SpecimenResponse;
import com.gerardo.laboratorio3.exceptions.custom.ResourceNotFoundException;
import com.gerardo.laboratorio3.model.Specimen;
import com.gerardo.laboratorio3.repositories.SpecimenRepository;
import com.gerardo.laboratorio3.services.implementations.SpecimenServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpecimenServiceImplTest {

    @Mock
    private SpecimenRepository specimenRepository;

    @Mock
    private SpecimenMapper specimenMapper;

    @InjectMocks
    private SpecimenServiceImpl specimenService;

    @Test
    void createSpecimen_savesEntityAndReturnsDto() {
        CreateSpecimenRequest request = CreateSpecimenRequest.builder()
                .name("Bokoblin")
                .region("Akkala")
                .dangerLevel(3)
                .isFriendly(false)
                .build();

        Specimen entity = Specimen.builder()
                .name("Bokoblin").region("Akkala").dangerLevel(3).isFriendly(false)
                .build();
        Specimen saved = Specimen.builder()
                .id(UUID.randomUUID()).name("Bokoblin").region("Akkala").dangerLevel(3).isFriendly(false)
                .build();
        SpecimenResponse expectedResponse = SpecimenResponse.builder()
                .id(saved.getId()).name("Bokoblin").region("Akkala").dangerLevel(3).isFriendly(false)
                .build();

        when(specimenMapper.toEntityCreate(request)).thenReturn(entity);
        when(specimenRepository.save(entity)).thenReturn(saved);
        when(specimenMapper.toDto(saved)).thenReturn(expectedResponse);

        SpecimenResponse result = specimenService.createSpecimen(request);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Bokoblin");
        verify(specimenRepository).save(entity);
    }

    @Test
    void getAllSpecimens_returnsPageableResponse_whenDataExists() {
        UUID id = UUID.randomUUID();
        Specimen specimen = Specimen.builder()
                .id(id).name("Lynel").region("Eldin").dangerLevel(9).isFriendly(false)
                .build();
        Page<Specimen> page = new PageImpl<>(List.of(specimen));

        SpecimenResponse specimenResponse = SpecimenResponse.builder()
                .id(id).name("Lynel").region("Eldin").dangerLevel(9).isFriendly(false)
                .build();
        PageableResponse<SpecimenResponse> expectedPageable = PageableResponse.<SpecimenResponse>builder()
                .content(List.of(specimenResponse))
                .page(0).size(10).totalElements(1L).totalPages(1)
                .first(true).last(true).empty(false).hasNext(false).hasPrevious(false)
                .build();

        when(specimenRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(specimenMapper.toPageableResponse(page)).thenReturn(expectedPageable);

        PageableResponse<SpecimenResponse> result = specimenService.getAllSpecimens(0, 10, "name", "asc");

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Lynel");
    }

    @Test
    void getAllSpecimens_throwsResourceNotFoundException_whenNoDataExists() {
        when(specimenRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> specimenService.getAllSpecimens(0, 10, "name", "asc")
        );
    }

    @Test
    void getSpecimenById_returnsDto_whenSpecimenExists() {
        UUID id = UUID.randomUUID();
        Specimen specimen = Specimen.builder()
                .id(id).name("Guardian").region("Hyrule Field").dangerLevel(10).isFriendly(false)
                .build();
        SpecimenResponse expectedResponse = SpecimenResponse.builder()
                .id(id).name("Guardian").region("Hyrule Field").dangerLevel(10).isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(specimen));
        when(specimenMapper.toDto(specimen)).thenReturn(expectedResponse);

        SpecimenResponse result = specimenService.getSpecimenById(id);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Guardian");
    }

    @Test
    void getSpecimenById_throwsResourceNotFoundException_whenSpecimenNotFound() {
        UUID id = UUID.randomUUID();
        when(specimenRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> specimenService.getSpecimenById(id)
        );
    }

    @Test
    void updateSpecimen_savesUpdatedEntityAndReturnsDto() {
        UUID id = UUID.randomUUID();
        UpdateSpecimenRequest request = UpdateSpecimenRequest.builder()
                .name("Silver Lynel").region("Hyrule Castle").dangerLevel(10).isFriendly(false)
                .build();

        Specimen existing = Specimen.builder()
                .id(id).name("Lynel").region("Eldin").dangerLevel(9).isFriendly(false)
                .build();
        Specimen updated = Specimen.builder()
                .id(id).name("Silver Lynel").region("Hyrule Castle").dangerLevel(10).isFriendly(false)
                .build();
        SpecimenResponse updatedResponse = SpecimenResponse.builder()
                .id(id).name("Silver Lynel").region("Hyrule Castle").dangerLevel(10).isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(existing));
        when(specimenMapper.toDto(existing)).thenReturn(SpecimenResponse.builder().id(id).name("Lynel").build());
        when(specimenMapper.toEntityUpdate(request, id)).thenReturn(updated);
        when(specimenRepository.save(updated)).thenReturn(updated);
        when(specimenMapper.toDto(updated)).thenReturn(updatedResponse);

        SpecimenResponse result = specimenService.updateSpecimen(id, request);

        assertThat(result.getName()).isEqualTo("Silver Lynel");
        verify(specimenRepository).save(updated);
    }

    @Test
    void deleteSpecimen_callsDeleteById_whenSpecimenExists() {
        UUID id = UUID.randomUUID();
        Specimen specimen = Specimen.builder()
                .id(id).name("Moblin").region("Faron").dangerLevel(5).isFriendly(false)
                .build();
        SpecimenResponse response = SpecimenResponse.builder()
                .id(id).name("Moblin").region("Faron").dangerLevel(5).isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(specimen));
        when(specimenMapper.toDto(specimen)).thenReturn(response);

        specimenService.deleteSpecimen(id);

        verify(specimenRepository).deleteById(id);
    }
}
