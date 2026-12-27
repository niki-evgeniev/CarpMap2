package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.*;
import nevg.carpmap2.Models.Entity.*;
import nevg.carpmap2.Models.Enums.ReservoirType;
import nevg.carpmap2.Repository.CountryRepository;
import nevg.carpmap2.Repository.FishRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.PictureService;
import nevg.carpmap2.Service.ReservoirsService;
import nevg.carpmap2.Utility.ConvertorBgToEn;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static nevg.carpmap2.Cammon.ErrorMessages.*;
import static nevg.carpmap2.Cammon.SuccessfulMessages.*;

@Service
public class ReservoirsServiceImpl implements ReservoirsService {

    private final Logger LOGGER = LoggerFactory.getLogger(ReservoirsServiceImpl.class);
    private final ModelMapper modelMapper;
    private final ReservoirRepository reservoirRepository;
    private final CountryRepository countryRepository;
    private final UserRepository userRepository;
    private final FishRepository fishRepository;
    private final PictureService pictureService;
    private final ConvertorBgToEn convertorBgToEn;
    private static final String IMAGE_PATH = "./imagesApp/";
    private static final String RESERVOIRS_FOLDER = "reservoirs/";


    public ReservoirsServiceImpl(ModelMapper modelMapper, ReservoirRepository reservoirRepository,
                                 CountryRepository countryRepository, UserRepository userRepository,
                                 FishRepository fishRepository, PictureService pictureService,
                                 ConvertorBgToEn convertorBgToEn) {
        this.modelMapper = modelMapper;
        this.reservoirRepository = reservoirRepository;
        this.countryRepository = countryRepository;
        this.userRepository = userRepository;
        this.fishRepository = fishRepository;
        this.pictureService = pictureService;
        this.convertorBgToEn = convertorBgToEn;
    }

    //    @Override
//    public boolean addReservoirs(ReservoirsAddDTO reservoirsAddDTO, UserDetails userDetails) {
//        Reservoir addNewReservoirs = modelMapper.map(reservoirsAddDTO, Reservoir.class);
//        Optional<Country> country = countryRepository.findByCountry(reservoirsAddDTO.getCountry());
//        MultipartFile multipartFile = reservoirsAddDTO.getImage();
//        String pictureName = reservoirsAddDTO.getName();
//        String imagePath = IMAGE_PATH.substring(1);
//        String urlName = reservoirsAddDTO.getName().toLowerCase().trim();
//        String engName = convertorBgToEn.convertCyrillicToLatin(urlName);
//
//
//        if (country.isPresent()) {
//            addNewReservoirs.setCountry(country.get());
//            Optional<User> findUser = userRepository.findByUsername(userDetails.getUsername());
//
//            if (findUser.isPresent()) {
//                List<Fish> fish = getFish(reservoirsAddDTO);
//                try {
//                    File file = new File(IMAGE_PATH + pictureName);
//                    file.getParentFile().mkdirs();
//                    file.createNewFile();
//
//                    OutputStream outputStream = new FileOutputStream(file);
//
//                    outputStream.write(multipartFile.getBytes());
//                    Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
//                    outputStream.close();
//                } catch (IOException e) {
//                    System.out.println(e.getMessage());
//                }
//                addNewReservoirs.setFish(fish);
//                addNewReservoirs.setUser(findUser.get());
//                String createUrlName = convertorBgToEn.convertCyrillicToLatin(addNewReservoirs.getName()).toLowerCase();
//                addNewReservoirs.setUrlName(createUrlName);
//                reservoirRepository.save(addNewReservoirs);
//                System.out.printf(SUCCESSFUL_ADD_RESERVOIR,
//                        reservoirsAddDTO.getName(), reservoirsAddDTO.getCountry());
//
//                return true;
//            } else {
//                System.out.printf(USER_WHO_ADD_RESERVOIRS_NOT_FOUND,
//                        reservoirsAddDTO.getName());
//            }
//        }
//        System.out.printf(COUNTRY_NOT_FOUND, reservoirsAddDTO.getCountry());
//        return false;
//    }
    @Override
    public boolean addReservoirs(ReservoirsAddDTO reservoirsAddDTO, UserDetails userDetails) {

        Optional<Country> country = countryRepository.findByCountry(reservoirsAddDTO.getCountry());

        if (country.isEmpty()) {
            System.out.printf(COUNTRY_NOT_FOUND, reservoirsAddDTO.getCountry());
            return false;
        }

        Optional<User> findUser = userRepository.findByUsername(userDetails.getUsername());

        if (findUser.isEmpty()) {
            System.out.printf(USER_WHO_ADD_RESERVOIRS_NOT_FOUND, reservoirsAddDTO.getName());
            return false;
        }

        MultipartFile pictureFile = reservoirsAddDTO.getImage();

        if (pictureFile == null || pictureFile.isEmpty()) {
            System.out.println("EMPTY FILE");
            return false;
        }

        Reservoir addNewReservoir = modelMapper.map(reservoirsAddDTO, Reservoir.class);

        String engName = reservoirUrl(reservoirsAddDTO.getName());

        String originalFileName = pictureFile.getOriginalFilename();

        String extension = "";

        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        String pictureName = engName + extension;

        String folderPath = IMAGE_PATH + RESERVOIRS_FOLDER + engName + "/";

        String imagePathForDb = folderPath.substring(1);

        try {
            File file = new File(folderPath + pictureName);

            file.getParentFile().mkdirs();
            file.createNewFile();

            OutputStream outputStream = new FileOutputStream(file);
            outputStream.write(pictureFile.getBytes());
            outputStream.close();

            List<Fish> fish = getFish(reservoirsAddDTO);

            addNewReservoir.setCountry(country.get());
            addNewReservoir.setUser(findUser.get());
            addNewReservoir.setFish(fish);
            addNewReservoir.setUrlName(engName);

            // Пример:
            // /imagesApp/reservoirs/kastel/kastel.jpg
            addNewReservoir.setMainUrlFromDisk(imagePathForDb + pictureName);

            reservoirRepository.save(addNewReservoir);

            System.out.printf(
                    SUCCESSFUL_ADD_RESERVOIR,
                    reservoirsAddDTO.getName(),
                    reservoirsAddDTO.getCountry()
            );

            return true;

        } catch (IOException e) {
            System.out.println("Грешка при запис на снимката: " + e.getMessage());
            return false;
        }
    }


    private List<Fish> getFish(ReservoirsAddDTO reservoirsAddDTO) {
        List<Fish> fish = new ArrayList<>();
        for (String fishName : reservoirsAddDTO.getFishName()) {
            Optional<Fish> findFishName = fishRepository.findByFishName(fishName);
            findFishName.ifPresent(fish::add);
            System.out.printf(SUCCESSFUL_ADD_FISH_TYPE_TO_RESERVOIR,
                    fishName, reservoirsAddDTO.getName());
        }
        return fish;
    }

    private String reservoirUrl(String name) {
        return convertorBgToEn.convertCyrillicToLatin(name.strip().toLowerCase(java.util.Locale.ROOT))
                .toLowerCase(java.util.Locale.ROOT).strip().replaceAll("\\s+", "-");
    }

    @Override
    public boolean isReservoirUrlTaken(String name) {
        String url = reservoirUrl(name);
        return url.isBlank() || reservoirRepository.findByUrlName(url).isPresent();
    }

    @Override
    public boolean checkNameExisting(String name) {
        Optional<Reservoir> existName = reservoirRepository.findByName(name);
        return existName.isPresent();
    }

    @Override
    public Page<ReservoirAllDTO> getAllReservoirs(Pageable pageable) {
        Page<Reservoir> findAllReservoir = reservoirRepository.findAll(pageable);
        Page<ReservoirAllDTO> allReservoirs = findAllReservoir
                .map(reservoir -> {
                    return modelMapper.map(reservoir, ReservoirAllDTO.class);
                });

        return allReservoirs;
    }

    @Override
    public java.util.Map<String, String> catalogCountries() {
        var options = new java.util.LinkedHashMap<String, String>();
        for (Country country : countryRepository.withReservoirs()) {
            options.put(country.getCountryCode(), country.getCountry());
        }
        return options;
    }

    @Override
    public Page<ReservoirAllDTO> catalog(String type, String code, String term, Pageable pageable) {
        var kind = switch (type) {
            case "free_reservoir" -> ReservoirType.СВОБОДЕН;
            case "private_reservoir" -> ReservoirType.ЧАСТЕН;
            default -> null;
        };
        Sort sort = "countVisitors".equals(type)
                ? Sort.by(Sort.Direction.DESC, "countVisitors", "id") : Sort.by("name", "id");
        var page = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return reservoirRepository.catalog(code, kind, term, page).map(r -> {
            var dto = modelMapper.map(r, ReservoirAllDTO.class);
            if (r.getCountry() != null) dto.setCountryCode(r.getCountry().getCountryCode());
            if (r.isLoadFromDisk()) dto.setUrlImage(r.getMainUrlFromDisk());
            return dto;
        });
    }

    @Override
    public Page<ReservoirAllDTO> getReservoirsByType(String type, Pageable pageable) {
        ReservoirType reservoirType = switch (type) {
            case "free_reservoir" -> ReservoirType.СВОБОДЕН;
            case "private_reservoir" -> ReservoirType.ЧАСТЕН;
            default -> null;
        };
        Page<Reservoir> allByReservoirType = null;

        if (reservoirType != null) {
            allByReservoirType = reservoirRepository.findAllByReservoirType(reservoirType, pageable);

        } else if (type.equals("countVisitors")) {
            Pageable sortedByCountVisitors = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "countVisitors"));

            allByReservoirType = reservoirRepository.findAll(sortedByCountVisitors);

        } else {
            allByReservoirType = reservoirRepository.findAll(pageable);
        }

        Page<ReservoirAllDTO> reservoirByType = allByReservoirType
                .map(reservoir -> {
                    ReservoirAllDTO map = modelMapper.map(reservoir, ReservoirAllDTO.class);
                    if (reservoir.isLoadFromDisk()) {
                        map.setUrlImage(reservoir.getMainUrlFromDisk());
                    }
                    return map;
                });
        return reservoirByType;
    }

    @Override
    public Page<ReservoirAllDTO> searchReservoirs(String reservoir, Pageable pageable) {
        Page<Reservoir> allByName = reservoirRepository.findAllByName(reservoir, pageable);

        if (allByName.isEmpty()) {
            allByName = reservoirRepository.findAllByUrlNameContaining(reservoir, pageable);
        }
        if (allByName.isEmpty()) {
            allByName = reservoirRepository.findAllByNameContaining(reservoir, pageable);
        }

        System.out.println("SEARCH BY RESERVOIR: " + reservoir);

        Page<ReservoirAllDTO> allReservoirByName = allByName
                .map(reservoirByName -> {
                    var dto = modelMapper.map(reservoirByName, ReservoirAllDTO.class);
                    if (reservoirByName.getCountry() != null) dto.setCountryCode(reservoirByName.getCountry().getCountryCode());
                    return dto;
                });
        return allReservoirByName;
    }

    @Override
    @Transactional
    public void deleteReservoir(Long id) {
        Optional<Reservoir> toDelete = reservoirRepository.findById(id);
        pictureService.deleteAllListOfPicture(id);

        if (toDelete.isPresent()) {
            reservoirRepository.deleteById(id);
            System.out.printf(SUCCESSFUL_DELETE_RESERVOIR, toDelete.get().getName());
        } else {
            System.out.print(NOT_FOUND_TO_DELETE_RESERVOIR);
        }
    }

    @Override
    public List<ReservoirEditGalleryDTO> getAllGalleryImage(Long id) {
        List<ReservoirEditGalleryDTO> allPicture = pictureService.findAllPicture(id);
        return allPicture;
    }

    @Override
    public ReservoirsDetailsDTO getDetailsByUrlName(String urlName) {
        Optional<Reservoir> findReservoir = reservoirRepository.findByUrlName(urlName);
        ReservoirsDetailsDTO reservoirsDetailsDTO = modelMapper.map(findReservoir, ReservoirsDetailsDTO.class);

        List<FishNameDTO> fihsNameList = new ArrayList<>();

        if (findReservoir.isPresent()) {
            if (findReservoir.get().isLoadFromDisk()) {
                reservoirsDetailsDTO.setUrlImage(findReservoir.get().getMainUrlFromDisk());
            }
            Reservoir reservoirCount = findReservoir.get();
            if (reservoirCount.getCountVisitors() == null) {
                reservoirCount.setCountVisitors(Integer.parseInt(String.valueOf(1)));
                reservoirRepository.save(reservoirCount);
            } else {
                Integer countVisitors = reservoirCount.getCountVisitors();
                countVisitors++;
                reservoirCount.setCountVisitors(countVisitors);
                reservoirRepository.save(findReservoir.get());
            }
            System.out.printf(COUNT_RESERVOIR_OPENING,
                    reservoirCount.getName(), reservoirCount.getCountVisitors());

            List<Fish> allDetailsFishTypes = findReservoir.get().getFish();
            for (Fish fish : allDetailsFishTypes) {
                FishNameDTO mapDBFishType = new FishNameDTO();
                mapDBFishType.setFishName(fish.getFishName());
                fihsNameList.add(mapDBFishType);
            }

            String fishNames = fihsNameList.stream()
                    .map(FishNameDTO::getFishName)
                    .collect(Collectors.joining(", "));
            reservoirsDetailsDTO.setFishNames(fishNames);
        } else {
            String errMsg = String.format(RESERVOIR_WITH_ID_NOT_FOUND_REDIRECT_TO_INDEX, urlName);
            LOGGER.error(errMsg);
        }
        return reservoirsDetailsDTO;
    }

    @Override
    public ReservoirIDDTO isReservoirId(String urlName) {

        if (isNumeric(urlName)) {
            Long id = Long.parseLong(urlName);
            Optional<Reservoir> findId = reservoirRepository.findById(Long.valueOf(urlName));
            return modelMapper.map(findId, ReservoirIDDTO.class);
        }
        System.out.println("RETURNING NULL FROM isReservoirId");
        return null;
    }

    public boolean isNumeric(String str) {
        if (str == null) {
            return false;
        }
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public ReservoirsEditDTO findReservoirToEdit(Long id) {
        Optional<Reservoir> reservoirDetails = reservoirRepository.findById(id);
        ReservoirsEditDTO editingReservoir = modelMapper.map(reservoirDetails, ReservoirsEditDTO.class);

        if (reservoirDetails.isEmpty()) {
            String errMsg = String.format(RESERVOIR_WITH_ID_NOT_FOUND, id);
            LOGGER.error(errMsg);
            System.out.println("Method name: findReservoirToEdit");
            return null;
        }

        reservoirDetails.ifPresent(reservoir -> editingReservoir.setCountry(reservoir.getCountry()
                .getCountry()));

        List<Fish> fishReservoirToEdit = reservoirDetails.get().getFish();
        List<String> fishToAdd = fishReservoirToEdit
                .stream()
                .map(Fish::getFishName)
                .toList();
        editingReservoir.setFishName(fishToAdd);

        System.out.printf(SUCCESSFUL_LOAD_RESERVOIR_TO_EDIT, editingReservoir.getName(),
                editingReservoir.getCountry(), editingReservoir.getCity(),
                editingReservoir.getReservoirType(), editingReservoir.getLatitude(),
                editingReservoir.getLongitude());

        return editingReservoir;
    }

    @Override
    public String editReservoir(ReservoirsEditDTO reservoirsEditDTO, UserDetails userDetails) {
        Optional<Reservoir> findReservoir = reservoirRepository.findById(reservoirsEditDTO.getId());

        if (findReservoir.isPresent()) {
            if (!reservoirsEditDTO.getName().equals(findReservoir.get().getName())) {
                boolean isExistNameOfReservoir = checkNameExisting(reservoirsEditDTO.getName());
                if (isExistNameOfReservoir) {
                    return "existing name";
                }
            }
            Reservoir editReservoir = editingReservoir(reservoirsEditDTO, userDetails, findReservoir);
            reservoirRepository.save(editReservoir);
            System.out.printf(SUCCESSFUL_EDIT_RESERVOIR, editReservoir.getName(),
                    editReservoir.getCountry().getCountry(), editReservoir.getCity(),
                    editReservoir.getReservoirType(), editReservoir.getLatitude(),
                    editReservoir.getLongitude());
            return editReservoir.getUrlName();
        }
        return "";
    }

    private Reservoir editingReservoir(ReservoirsEditDTO reservoirsEditDTO, UserDetails userDetails,
                                       Optional<Reservoir> findReservoir) {
        Reservoir editReservoir = modelMapper.map(reservoirsEditDTO, Reservoir.class);

        if (findReservoir.isPresent()) {
            editReservoir.setCountry(findReservoir.get().getCountry());
            editReservoir.setCountVisitors(findReservoir.get().getCountVisitors());
            editReservoir.setFish(findReservoir.get().getFish());
            editReservoir.setPhone(reservoirsEditDTO.getPhone());
            editReservoir.setFacebookGroup(reservoirsEditDTO.getFacebookGroup());
            String urlName = convertorBgToEn.convertCyrillicToLatin(reservoirsEditDTO.getName().toLowerCase());
            editReservoir.setUrlName(urlName);
            editReservoir.setMainUrlFromDisk(findReservoir.get().getMainUrlFromDisk());
            LocalDateTime createDate = findReservoir.get().getCreateDate();
            editReservoir.setCreateDate(createDate);
        }

        Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
        user.ifPresent(editReservoir::setUser);
        editReservoir.setModifiedDate(LocalDateTime.now());

        if (!editReservoir.getCountry().getCountry().equals(reservoirsEditDTO.getCountry())) {
            Optional<Country> setNewCountry = countryRepository.findByCountry(reservoirsEditDTO.getCountry());
            setNewCountry.ifPresent(editReservoir::setCountry);
        }

        if (editReservoir.getFish().size() != (reservoirsEditDTO.getFishName().size())) {
            List<Fish> listAllFish = new ArrayList<>();
            for (String fishName : reservoirsEditDTO.getFishName()) {
                Optional<Fish> byFishName = fishRepository.findByFishName(fishName);
                byFishName.ifPresent(listAllFish::add);
            }
            editReservoir.setFish(listAllFish);
        }
        return editReservoir;
    }
}
