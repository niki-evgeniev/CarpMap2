package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Fish.AddFishDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.Entity.FishList;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.FishListService;
import nevg.carpmap2.Service.LinkStatisticsService;
import nevg.carpmap2.Service.PublicPageCatalog;
import nevg.carpmap2.Utility.ConvertorBgToEn;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class FishListServiceImpl implements FishListService {

    private final FishListRepository fishListRepository;
    private final UserRepository userRepository;
    private final static String IMAGE_PATH = "./imagesApp/fishList/";
    private final ModelMapper modelMapper;
    private final LinkStatisticsService statistics;
    private final ConvertorBgToEn convertorBgToEn;

    public FishListServiceImpl(FishListRepository fishListRepository, UserRepository userRepository,
                               ModelMapper modelMapper, ConvertorBgToEn convertorBgToEn,
                                 LinkStatisticsService statistics) {
        this.statistics = statistics;
        this.fishListRepository = fishListRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.convertorBgToEn = convertorBgToEn;
    }

    @Override
    public boolean checkName(String fishName) {
        Optional<FishList> findByFishName = fishListRepository.findByName(fishName);
        return findByFishName.isPresent();
    }

    @Override
    @Transactional
    public void addFishList(AddFishDTO addFishDTO, UserDetails userDetails) {
        MultipartFile pictureFile = addFishDTO.getPictureFile();
        String pictureName = getPicturePath(pictureFile, userDetails.getUsername());
        String imagePath = IMAGE_PATH.substring(1);
        String urlName = addFishDTO.getName().toLowerCase().trim();
        String engName = convertorBgToEn.convertCyrillicToLatin(urlName);
        try {
            File file = new File(IMAGE_PATH + pictureName);
            file.getParentFile().mkdirs();
            file.createNewFile();

            OutputStream outputStream = new FileOutputStream(file);
            if (pictureFile.isEmpty()) {
                System.out.println("EMPTY FILE");
            }
            outputStream.write(pictureFile.getBytes());
            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
            FishList fishList = new FishList();
            mapNewFishList(addFishDTO, fishList, user, engName, imagePath, pictureName);
            outputStream.close();
            fishListRepository.save(fishList);
            statistics.register(PublicPageCatalog.fishPath(engName));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private String getPicturePath(MultipartFile pictureFile, String username) {
        String[] pictureName = pictureFile.getOriginalFilename().split("\\.");
        String ext = pictureName[pictureName.length - 1];
        String pathPattern = "%s/%s." + ext;

        return String.format(pathPattern,
                username,
                UUID.randomUUID());
    }

    private static void mapNewFishList(AddFishDTO addFishDTO, FishList fishList,
                                       Optional<User> user, String engName,
                                       String imagePath, String pictureName) {
        if (user.isPresent()) {
            User userToAdd = user.get();
            fishList.setUser(userToAdd);
            fishList.setName(addFishDTO.getName().trim());
            fishList.setAddedOnDate(LocalDateTime.now());
            fishList.setLatinName(addFishDTO.getLatinName().trim());
            fishList.setUrlName(engName);
            fishList.setDescription(addFishDTO.getDescription().trim());
            fishList.setImageUrl(imagePath + pictureName);
        }
    }

    @Override
    public Page<FishListAllDTO> getAll(Pageable pageable) {
        Page<FishList> allFishList = fishListRepository.findAll(pageable);
        for (FishList fishList : allFishList) {
            String description = fishList.getDescription();
            if (description.length() > 200) {
                String getFirst200 = description.substring(0, 200);
                fishList.setDescription(getFirst200);
            }
        }
        Page<FishListAllDTO> allFishListPage = allFishList
                .map(fishList -> {
                    return modelMapper.map(fishList, FishListAllDTO.class);
                });
        return allFishListPage;
    }

    @Override
    @Transactional
    public FishDetailsDTO getFishListDetails(String urlName) {
        if (fishListRepository.incrementCountVisitors(urlName) == 0) {
            return null;
        }
        return fishListRepository.findByUrlName(urlName)
                .map(fish -> modelMapper.map(fish, FishDetailsDTO.class))
                .orElse(null);
    }

    @Override
    @Transactional
    public void deleteFishListDetails(String urlName) {
        Optional<FishList> findFishToDelete = fishListRepository.findByUrlName(urlName);
        FishList fishList = findFishToDelete.get();
        String relativePath = "." + fishList.getImageUrl();

        Path filePath = Paths.get(relativePath).toAbsolutePath();
        File file = filePath.toFile();

        if (file.exists()) {
            if (file.delete()) {
                System.out.println("Successful delete " + filePath);
                fishListRepository.delete(fishList);
                statistics.deactivate(PublicPageCatalog.fishPath(urlName));
            } else {
                System.out.println("File not found " + filePath);
            }
        } else {
            System.out.println("File not exist " + filePath);
        }
    }

    @Override
    public Page<FishListAllDTO> searchFish(String fishType, Pageable pageable) {
        String fishName = "";
        if (fishType != null) {
            fishName = fishType.trim();
        }

        Page<FishList> allByUrlName = fishListRepository.findAllByNameContaining(fishName, pageable);
        if (allByUrlName.isEmpty()){
            allByUrlName = fishListRepository.findAllByUrlNameContaining(fishName, pageable);
        }

        Page<FishListAllDTO> searchingFish = allByUrlName
                .map(fish -> {
                    FishListAllDTO mapFish = modelMapper.map(fish, FishListAllDTO.class);
                    if (mapFish.getDescription().length() > 200) {
                        String getFirst200 = mapFish.getDescription().substring(0, 200);
                        mapFish.setDescription(getFirst200);
                    }
                    return mapFish;
                });
        return searchingFish;
    }
}