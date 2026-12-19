package nevg.carpmap2.Service;

public interface BannedUserService {

    boolean checkIfIpAddressIsBanned(String cloudflareIp);
}
