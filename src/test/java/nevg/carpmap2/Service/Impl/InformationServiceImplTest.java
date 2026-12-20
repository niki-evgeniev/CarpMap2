package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.DiagramInfoDTO;
import nevg.carpmap2.Models.DTO.InfoReservoirDTO;
import nevg.carpmap2.Models.DTO.ReservoirInfoDTO;
import nevg.carpmap2.Models.DTO.ReservoirRepositoryDTO;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.ReservoirRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class InformationServiceImplTest {

    @Mock
    private WebClient webClient;

    @Mock
    private ReservoirRepository reservoirRepository;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private InformationServiceImpl informationService;

    @BeforeEach
    void setUp() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }

    @Test
    void getAllInformation_ShouldMapImagesSetDefaultSortByTotalVolumeAndPageResult() {
        ReservoirInfoDTO lowVolume = createReservoirInfo("Low", 100);
        ReservoirInfoDTO highVolume = createReservoirInfo("High", 300);
        ReservoirInfoDTO missingImage = createReservoirInfo("Missing", 200);
        Reservoir reservoir = new Reservoir();
        reservoir.setLoadFromDisk(false);

        when(responseSpec.bodyToFlux(ReservoirInfoDTO.class))
                .thenReturn(Flux.just(lowVolume, highVolume, missingImage));
        when(reservoirRepository.findFirstBy()).thenReturn(Optional.of(reservoir));
        when(reservoirRepository.findAllNameAndImageUrl()).thenReturn(List.of(
                new ReservoirRepositoryDTO("Low", "/images/low.jpg", "low"),
                new ReservoirRepositoryDTO("High", "/images/high.jpg", "high")
        ));

        Page<ReservoirInfoDTO> result = informationService.getAllInformation(PageRequest.of(0, 2));

        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertSame(highVolume, result.getContent().get(0));
        assertSame(missingImage, result.getContent().get(1));
        assertEquals("/images/high.jpg", highVolume.getMainUrlImage());
        assertEquals("high", highVolume.getUrlName());
        assertEquals("images/reservoirImageNotFound.jpg", missingImage.getMainUrlImage());
        verify(reservoirRepository).findAllNameAndImageUrl();
        verify(reservoirRepository, never()).findAllNameAndImageUrlFromDisk();
    }

    @Test
    void getAllInformation_ShouldSortByFillPercentageBeforePagination() {
        ReservoirInfoDTO low = createReservoirInfo("Low", 300);
        low.setFillPercentage(10);
        ReservoirInfoDTO high = createReservoirInfo("High", 100);
        high.setFillPercentage(90);
        ReservoirInfoDTO medium = createReservoirInfo("Medium", 200);
        medium.setFillPercentage(40);

        when(responseSpec.bodyToFlux(ReservoirInfoDTO.class)).thenReturn(Flux.just(medium, low, high));
        Reservoir reservoir = new Reservoir();
        reservoir.setLoadFromDisk(false);
        when(reservoirRepository.findFirstBy()).thenReturn(Optional.of(reservoir));
        when(reservoirRepository.findAllNameAndImageUrl()).thenReturn(List.of());

        Page<ReservoirInfoDTO> fullest = informationService.getAllInformation(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "fillPercentage")));
        Page<ReservoirInfoDTO> emptiest = informationService.getAllInformation(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "fillPercentage")));
        Page<ReservoirInfoDTO> nextPage = informationService.getAllInformation(
                PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "fillPercentage")));

        assertEquals(List.of(high, medium), fullest.getContent());
        assertEquals(List.of(low, medium), emptiest.getContent());
        assertEquals(List.of(high), nextPage.getContent());
    }
    @Test
    void getAllInformation_ShouldUseDiskImages_WhenReservoirIsLoadedFromDisk() {
        ReservoirInfoDTO reservoirInfo = createReservoirInfo("Disk Reservoir", 100);
        Reservoir reservoir = new Reservoir();
        reservoir.setLoadFromDisk(true);

        when(responseSpec.bodyToFlux(ReservoirInfoDTO.class)).thenReturn(Flux.just(reservoirInfo));
        when(reservoirRepository.findFirstBy()).thenReturn(Optional.of(reservoir));
        when(reservoirRepository.findAllNameAndImageUrlFromDisk()).thenReturn(List.of(
                new ReservoirRepositoryDTO("Disk Reservoir", "/disk/image.jpg", "disk-reservoir")
        ));

        Page<ReservoirInfoDTO> result = informationService.getAllInformation(PageRequest.of(0, 10));

        assertFalse(result.isEmpty());
        assertEquals("/disk/image.jpg", result.getContent().get(0).getMainUrlImage());
        assertEquals("disk-reservoir", result.getContent().get(0).getUrlName());
        verify(reservoirRepository).findAllNameAndImageUrlFromDisk();
        verify(reservoirRepository, never()).findAllNameAndImageUrl();
    }

    @Test
    void getAllInformation_ShouldReturnEmptyPage_WhenApiReturnsNoInformation() {
        Reservoir reservoir = new Reservoir();
        when(responseSpec.bodyToFlux(ReservoirInfoDTO.class)).thenReturn(Flux.empty());
        when(reservoirRepository.findFirstBy()).thenReturn(Optional.of(reservoir));

        Page<ReservoirInfoDTO> result = informationService.getAllInformation(PageRequest.of(0, 10));

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(reservoirRepository, never()).findAllNameAndImageUrl();
        verify(reservoirRepository, never()).findAllNameAndImageUrlFromDisk();
    }

    @Test
    void getInfoReservoir_ShouldCalculateAllAvailableVolume() {
        InfoReservoirDTO infoReservoirDTO = new InfoReservoirDTO();
        infoReservoirDTO.setMinimumFlowVolume("10.25");
        infoReservoirDTO.setAvailableVolume("5.25");
        when(responseSpec.bodyToFlux(InfoReservoirDTO.class)).thenReturn(Flux.just(infoReservoirDTO));

        InfoReservoirDTO result = informationService.getInfoReservoir("test-reservoir");

        assertSame(infoReservoirDTO, result);
        assertEquals(String.format("%.2f", 15.50), result.getAllAvailableVolume());
    }

    @Test
    void getInfoReservoir_ShouldReturnNull_WhenWebClientFails() {
        when(responseSpec.bodyToFlux(InfoReservoirDTO.class)).thenThrow(new RuntimeException("API error"));

        InfoReservoirDTO result = informationService.getInfoReservoir("test-reservoir");

        assertNull(result);
    }

    @Test
    void getDiagramInformation_ShouldReturnDiagramData() {
        DiagramInfoDTO diagramInfoDTO = new DiagramInfoDTO();
        diagramInfoDTO.setDate(LocalDate.of(2026, 6, 25));
        diagramInfoDTO.setReservoirName("Test Reservoir");
        when(responseSpec.bodyToFlux(DiagramInfoDTO.class)).thenReturn(Flux.just(diagramInfoDTO));

        List<DiagramInfoDTO> result = informationService.getDiagramInformation("test-reservoir", 3);

        assertEquals(List.of(diagramInfoDTO), result);
    }

    @Test
    void getDiagramInformation_ShouldReturnNull_WhenWebClientFails() {
        when(responseSpec.bodyToFlux(DiagramInfoDTO.class)).thenThrow(new RuntimeException("API error"));

        List<DiagramInfoDTO> result = informationService.getDiagramInformation("test-reservoir", 3);

        assertNull(result);
    }

    private static ReservoirInfoDTO createReservoirInfo(String name, double totalVolume) {
        ReservoirInfoDTO reservoirInfoDTO = new ReservoirInfoDTO();
        reservoirInfoDTO.setName(name);
        reservoirInfoDTO.setTotalVolume(totalVolume);
        return reservoirInfoDTO;
    }
}
