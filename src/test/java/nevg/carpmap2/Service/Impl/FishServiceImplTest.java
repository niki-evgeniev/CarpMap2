package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.FishNameDTO;
import nevg.carpmap2.Models.Entity.Fish;
import nevg.carpmap2.Models.Enums.FishType;
import nevg.carpmap2.Repository.FishRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FishServiceImplTest {

    @Mock
    private FishRepository fishRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private FishServiceImpl fishService;

    @Test
    void addFishType_ShouldSaveAllFishTypes_WhenNoFishTypesExist() {
        when(fishRepository.count()).thenReturn(0L);
        ArgumentCaptor<Fish> fishCaptor = ArgumentCaptor.forClass(Fish.class);

        fishService.addFishType();

        verify(fishRepository, times(FishType.values().length)).save(fishCaptor.capture());
        Set<String> savedFishNames = fishCaptor.getAllValues()
                .stream()
                .map(Fish::getFishName)
                .collect(Collectors.toSet());
        Set<String> expectedFishNames = List.of(FishType.values())
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet());

        assertEquals(expectedFishNames, savedFishNames);
    }

    @Test
    void addFishType_ShouldNotSave_WhenFishTypesAlreadyExist() {
        when(fishRepository.count()).thenReturn(1L);

        fishService.addFishType();

        verify(fishRepository, never()).save(any(Fish.class));
    }

    @Test
    void getAllFishName_ShouldReturnMappedFishNamesSortedAlphabetically() {
        Fish zander = createFish("Zander");
        Fish carp = createFish("Carp");
        Fish amur = createFish("Amur");

        when(fishRepository.findAll()).thenReturn(List.of(zander, carp, amur));
        when(modelMapper.map(zander, FishNameDTO.class)).thenReturn(createFishNameDTO("Zander"));
        when(modelMapper.map(carp, FishNameDTO.class)).thenReturn(createFishNameDTO("Carp"));
        when(modelMapper.map(amur, FishNameDTO.class)).thenReturn(createFishNameDTO("Amur"));

        List<FishNameDTO> result = fishService.getAllFishName();

        assertEquals(List.of("Amur", "Carp", "Zander"), result.stream()
                .map(FishNameDTO::getFishName)
                .toList());
        verify(fishRepository).findAll();
        verify(modelMapper, times(3)).map(any(Fish.class), eq(FishNameDTO.class));
    }

    @Test
    void getAllFishName_ShouldReturnEmptyList_WhenNoFishExist() {
        when(fishRepository.findAll()).thenReturn(List.of());

        List<FishNameDTO> result = fishService.getAllFishName();

        assertTrue(result.isEmpty());
        verify(fishRepository).findAll();
        verify(modelMapper, never()).map(any(Fish.class), eq(FishNameDTO.class));
    }

    @Test
    void getNonExistingFishType_ShouldReturnMappedFishTypesFromRepository() {
        Fish carp = createFish("Carp");
        Fish amur = createFish("Amur");

        when(fishRepository.findAll()).thenReturn(List.of(carp, amur));
        when(modelMapper.map(carp, FishNameDTO.class)).thenReturn(createFishNameDTO("Carp"));
        when(modelMapper.map(amur, FishNameDTO.class)).thenReturn(createFishNameDTO("Amur"));

        List<FishNameDTO> result = fishService.getNonExistingFishType(List.of("Carp"));

        assertEquals(List.of("Carp", "Amur"), result.stream()
                .map(FishNameDTO::getFishName)
                .toList());
        verify(fishRepository).findAll();
        verify(modelMapper, times(2)).map(any(Fish.class), eq(FishNameDTO.class));
    }

    private static Fish createFish(String fishName) {
        Fish fish = new Fish();
        fish.setFishName(fishName);
        return fish;
    }

    private static FishNameDTO createFishNameDTO(String fishName) {
        FishNameDTO fishNameDTO = new FishNameDTO();
        fishNameDTO.setFishName(fishName);
        return fishNameDTO;
    }
}
