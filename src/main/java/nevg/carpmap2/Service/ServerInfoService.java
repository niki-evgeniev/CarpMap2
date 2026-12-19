package nevg.carpmap2.Service;

public interface ServerInfoService {

    String getUptime();

    Long countAllReservoir();

    Long countAllUsers();

    Long countAllPictureCloudinary();

    Long countFishList();
}
