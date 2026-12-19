package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.Entity.IpAddress;
import nevg.carpmap2.Repository.IpAddressRepository;
import nevg.carpmap2.Service.BannedUserService;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BannedUserServiceImpl implements BannedUserService {

    private final IpAddressRepository ipAddressRepository;

    public BannedUserServiceImpl(IpAddressRepository ipAddressRepository) {
        this.ipAddressRepository = ipAddressRepository;
    }

    @Override
    public boolean checkIfIpAddressIsBanned(String cloudflareIp) {

        Optional<IpAddress> ipAddress = ipAddressRepository.findByAddress(cloudflareIp);

        return ipAddress
                .map(IpAddress::getBanned)
                .orElse(false);
    }
}
