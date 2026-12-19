package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.DiagramInfoDTO;
import nevg.carpmap2.Models.DTO.InfoReservoirDTO;
import nevg.carpmap2.Models.DTO.ReservoirInfoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InformationService {
//    Page<ReservoirInfoDTO> getAllInformation(int page, int size);

    Page<ReservoirInfoDTO> getAllInformation(Pageable pageable);

    InfoReservoirDTO getInfoReservoir(String name);

    List<DiagramInfoDTO> getDiagramInformation(String name, int months);
}
