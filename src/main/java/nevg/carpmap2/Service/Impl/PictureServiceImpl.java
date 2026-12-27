package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirEditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirPicturesDTO;
import nevg.carpmap2.Models.Entity.Picture;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Repository.PictureRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Service.PictureService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static nevg.carpmap2.Cammon.SuccessfulMessages.SUCCESSFUL_ADD_IMAGE_TO_RESERVOIR;

@Service
public class PictureServiceImpl implements PictureService {
    private final PictureRepository pictureRepository;
    private final ModelMapper modelMapper;
    private final ReservoirRepository reservoirRepository;
    private static final String IMAGE_PATH = "./imagesApp/";
    private static final String RESERVOIRS_FOLDER = "reservoirs/";
    private static final String IMAGE_DELETE_PATH = "./imagesApp/reservoirs/";

    public PictureServiceImpl(PictureRepository pictureRepository, ModelMapper modelMapper, ReservoirRepository reservoirRepository) {
        this.pictureRepository = pictureRepository;
        this.modelMapper = modelMapper;
        this.reservoirRepository = reservoirRepository;
    }

    @Override
    public List<ReservoirPicturesDTO> getAllReservoirPicture(Long id) {
        List<Picture> allByReservoirId = pictureRepository.findAllByReservoirId(id);
//        List<Picture> allByReservoirId = pictureRepository.findAllByReservoirIdAndLoadFromDisk(id, true);
        List<ReservoirPicturesDTO> allPicture = allByReservoirId.stream()
                .map(this::reservoirPicturesDTO)
                .toList();
        return allPicture;

    }

    @Override
    public void saveImages(List<String> pictureLink, Reservoir addNewReservoirs) {
        for (String link : pictureLink) {
            if (!link.isBlank()) {
                Picture picture = new Picture();
                picture.setImageURL(link);
                picture.setReservoir(addNewReservoirs);
                pictureRepository.save(picture);
                System.out.printf(SUCCESSFUL_ADD_IMAGE_TO_RESERVOIR, addNewReservoirs.getName());
            }
        }
    }

    @Override
    public void deleteAllListOfPicture(Long reservoirId) {
        List<Picture> allByReservoirId = pictureRepository.findAllByReservoirId(reservoirId);
        pictureRepository.deleteAll(allByReservoirId);
    }

    @Override
    public List<ReservoirEditGalleryDTO> findAllPicture(Long id) {
        Long reservoirId = id;
        List<Picture> allByReservoirId = pictureRepository.findAllByReservoirId(reservoirId);
        List<ReservoirEditGalleryDTO> galleryDTOS = allByReservoirId.stream().map(
                res -> {
                    ReservoirEditGalleryDTO galleryDTO = new ReservoirEditGalleryDTO();
                    galleryDTO.setId(res.getId());
                    galleryDTO.setImageDiskUrl(res.getImageDiskUrl());
                    galleryDTO.setIdPic(res.getId());
                    return galleryDTO;
                }).toList();

        return galleryDTOS;
    }

    @Override
    public List<ReservoirPicturesDTO> getAllReservoirPictureByName(String name) {
        Optional<Reservoir> reservoirByName = reservoirRepository.findByName(name);

        if (reservoirByName.isPresent()) {
            Long id = reservoirByName.get().getId();
            List<Picture> allByReservoirId = pictureRepository.findAllByReservoirId(id);
            if (!allByReservoirId.isEmpty()) {
                Picture picture = allByReservoirId.get(0);
                if (!picture.isLoadFromDisk()) {
                    List<ReservoirPicturesDTO> allPicture = allByReservoirId.stream()
                            .map(this::reservoirPicturesDTO)
                            .toList();
                    return allPicture;
                } else {
                    List<ReservoirPicturesDTO> allFromDisk = new ArrayList<>();
                    for (Picture pic : allByReservoirId) {
                        String imageDiskUrl = pic.getImageDiskUrl();
                        ReservoirPicturesDTO reservoirPicturesDTO = new ReservoirPicturesDTO();
                        reservoirPicturesDTO.setImageURL(imageDiskUrl);
                        allFromDisk.add(reservoirPicturesDTO);
                    }
                    return allFromDisk;
                }
            }
        }

        System.out.println("Method name: getAllReservoirPictureByName");
        return null;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public String uploadImages(Long id, List<MultipartFile> pictures) {
        Optional<Reservoir> findReservoir = reservoirRepository.findForEdit(id);

        if (findReservoir.isEmpty()) {
            return "reservoir not exist";
        }

        if (pictures == null || pictures.isEmpty()) {
            return "no pictures selected";
        }

        if (pictures.size() > 4) {
            return "maximum 4 pictures allowed";
        }
        if (pictureRepository.findAllByReservoirId(id).size() + pictures.size() > 12) {
            return "gallery limit";
        }
        Reservoir reservoir = findReservoir.get();
        String folderName = reservoir.getUrlName();
        String folderPath = IMAGE_PATH + RESERVOIRS_FOLDER + folderName + "/";

        String imagePathForDb = folderPath.substring(1);
        int counter = 1;

        try {
            for (MultipartFile picture : pictures) {

                if (picture.isEmpty()) {
                    continue;
                }
                String originalFileName = picture.getOriginalFilename();

                if (originalFileName == null || !originalFileName.contains(".")) {
                    continue;
                }

                String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
                String pictureName = folderName + "-gallery-" + System.currentTimeMillis() + "-" + counter + extension;
                File file = new File(folderPath + pictureName);

                file.getParentFile().mkdirs();
                file.createNewFile();

                OutputStream outputStream = new FileOutputStream(file);
                outputStream.write(picture.getBytes());
                outputStream.close();

                String fullImagePathForDb = imagePathForDb + pictureName;

                Picture reservoirPicture = new Picture();
                reservoirPicture.setImageDiskUrl(fullImagePathForDb);
                reservoirPicture.setReservoir(reservoir);

                pictureRepository.save(reservoirPicture);

                counter++;
            }
            if (counter == 1) return "invalid pictures";
            return counter - 1 == pictures.size() ? "pictures uploaded successfully" : "partial upload";

        } catch (IOException e) {
            System.out.println("Грешка при запис на снимките: " + e.getMessage());
            return counter == 1 ? "error upload pictures" : "partial upload";
        }
    }

    @Override
    public String deleteImage(Long id, Long idRes) {
        Optional<Picture> findPicture = pictureRepository.findById(id);
        Optional<Reservoir> findReservoir = reservoirRepository.findById(idRes);
        if (findPicture.isPresent() && findReservoir.isPresent()) {
            String imagePath = findPicture.get().getImageDiskUrl();
            deleteImageFromDisk(imagePath);
            pictureRepository.delete(findPicture.get());
            System.out.println("Successful DELETE image from reservoir " + findReservoir.get().getUrlName());
            return "Delete successful";
        }
        System.out.println();
        return "";
    }

    private void deleteImageFromDisk(String imagePath) {
        if(imagePath == null|| imagePath.isBlank()){
            return;
        }

        try {
            String relativePath = imagePath;

            if (relativePath.startsWith("/imagesApp/reservoirs/")) {
                relativePath = relativePath.replaceFirst("/imagesApp/reservoirs/", "");
            }

            Path filePath = Paths.get(IMAGE_DELETE_PATH, relativePath).normalize();

            Files.deleteIfExists(filePath);

        } catch (IOException e) {
            throw new RuntimeException("Error deleting image from disk: " + imagePath, e);
        }
    }

    private ReservoirPicturesDTO reservoirPicturesDTO(Picture picture) {
        ReservoirPicturesDTO map = modelMapper.map(picture, ReservoirPicturesDTO.class);
        return map;
    }

    private ReservoirEditGalleryDTO reservoirEditGalleryDTO(Picture picture) {
        ReservoirEditGalleryDTO map = modelMapper.map(picture, ReservoirEditGalleryDTO.class);
        return map;
    }
}
