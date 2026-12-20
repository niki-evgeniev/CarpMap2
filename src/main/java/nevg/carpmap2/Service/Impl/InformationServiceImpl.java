package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.DiagramInfoDTO;
import nevg.carpmap2.Models.DTO.InfoReservoirDTO;
import nevg.carpmap2.Models.DTO.ReservoirInfoDTO;
import nevg.carpmap2.Models.DTO.ReservoirRepositoryDTO;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Service.InformationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class InformationServiceImpl implements InformationService {

    private final WebClient webClient;
    private final ReservoirRepository reservoirRepository;
    private final String apiUrlAddress = "http://localhost:8181/api/info";

    public InformationServiceImpl(WebClient webClient, ReservoirRepository reservoirRepository) {
        this.webClient = webClient;
        this.reservoirRepository = reservoirRepository;
    }

    @Override
    public Page<ReservoirInfoDTO> getAllInformation(Pageable pageable) {
        List<ReservoirInfoDTO> informationReservoir = getApiInformation();
        Optional<Reservoir> first = reservoirRepository.findFirstBy();
        Reservoir reservoir = first.get();

        if (!informationReservoir.isEmpty()) {
            List<ReservoirRepositoryDTO> findAllImages;
            if (reservoir.isLoadFromDisk()) {
                findAllImages = reservoirRepository.findAllNameAndImageUrlFromDisk();
            } else {
                findAllImages = reservoirRepository.findAllNameAndImageUrl();
            }
//            List<ReservoirRepositoryDTO> findAllImages = reservoirRepository.findAllNameAndImageUrl();
            for (ReservoirInfoDTO infoReservoir : informationReservoir) {
                String reservoirName = infoReservoir.getName();
                for (ReservoirRepositoryDTO image : findAllImages) {
                    if (image.getName().equals(reservoirName)) {
                        infoReservoir.setMainUrlImage(image.getMainUrlImage());
                        infoReservoir.setUrlName(image.getUrlName());

                    }
                }
                if (infoReservoir.getMainUrlImage() == null) {
                    infoReservoir.setMainUrlImage("images/reservoirImageNotFound.jpg");
                }
            }
            Sort.Order fillOrder = pageable.getSort().getOrderFor("fillPercentage");
            Comparator<ReservoirInfoDTO> comparator = Comparator.comparingDouble(ReservoirInfoDTO::getTotalVolume).reversed();
            if (fillOrder != null) {
                comparator = Comparator.comparingDouble(ReservoirInfoDTO::getFillPercentage);
                if (fillOrder.isDescending()) {
                    comparator = comparator.reversed();
                }
            }
            informationReservoir.sort(comparator.thenComparing(ReservoirInfoDTO::getName));
        }

        if (pageable.isUnpaged()) {
            return new PageImpl<>(informationReservoir);
        }
        int start = (int) Math.min(pageable.getOffset(), informationReservoir.size());
        int end = Math.min((start + pageable.getPageSize()), informationReservoir.size());
        List<ReservoirInfoDTO> subList = informationReservoir.subList(start, end);

        return new PageImpl<>(subList, pageable, informationReservoir.size());
    }

    @Override
    public InfoReservoirDTO getInfoReservoir(String name) {
        String apiReservoirInfo = "http://localhost:8181/api/info/" + name;
        InfoReservoirDTO infoReservoirDTO = getApiInfoReservoir(apiReservoirInfo);
        if (infoReservoirDTO != null) {
            double minimumFlowVolume = Double.parseDouble(infoReservoirDTO.getMinimumFlowVolume());
            double availableVolume = Double.parseDouble(infoReservoirDTO.getAvailableVolume());
            double allAvailableVolume = minimumFlowVolume + availableVolume;
            infoReservoirDTO.setAllAvailableVolume(String.format("%.2f", allAvailableVolume));
        }
        return infoReservoirDTO;
    }

    @Override
    public List<DiagramInfoDTO> getDiagramInformation(String name, int months) {
        String apiReservoirInfo = "http://localhost:8181/api/getDiagramInfo/" + name;
        if (months != 3) {
            apiReservoirInfo += "?months=" + months;
        }
        List<DiagramInfoDTO> diag = getDiagramInfoDTOS(apiReservoirInfo);
        return diag;
    }

    private List<DiagramInfoDTO> getDiagramInfoDTOS(String apiReservoirInfo) {
        List<DiagramInfoDTO> diag;
        try {
            diag = webClient.get()
                    .uri(apiReservoirInfo)
                    .retrieve()
                    .bodyToFlux(DiagramInfoDTO.class)
                    .collectList()
                    .block();
            return diag;
        } catch (WebClientResponseException e) {
            System.err.println("API NOT WORK " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return null;
        }
    }

    private InfoReservoirDTO getApiInfoReservoir(String link) {
        try {
            return webClient.get()
                    .uri(link)
                    .retrieve()
                    .bodyToFlux(InfoReservoirDTO.class)
                    .blockLast();
        } catch (WebClientResponseException e) {
            System.err.println("API NOT WORK " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return null;
        }
    }

    private List<ReservoirInfoDTO> getApiInformation() {
        try {
            return webClient.get()
                    .uri(apiUrlAddress)
                    .retrieve()
                    .bodyToFlux(ReservoirInfoDTO.class)
                    .collectList()
                    .block();
        } catch (WebClientResponseException e) {
            System.err.println("API NOT WORK " + e.getMessage());
            return List.of();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return List.of();
        }
    }
}
