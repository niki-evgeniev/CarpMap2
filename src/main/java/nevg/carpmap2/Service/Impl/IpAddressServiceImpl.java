package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Ip.AllIpDTO;
import nevg.carpmap2.Models.DTO.Ip.SearchIpDTO;
import nevg.carpmap2.Models.Entity.IpAddress;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.IpAddressRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static nevg.carpmap2.Cammon.ErrorMessages.ERROR_CHANGE_IS_BANNED_CANT_FIND;
import static nevg.carpmap2.Cammon.SuccessfulMessages.SUCCESSFUL_CHANGE_IS_BANNED;


@Service
public class IpAddressServiceImpl implements IpAddressService {

    private final IpAddressRepository ipAddressRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final Logger LOGGER = LoggerFactory.getLogger(IpAddressServiceImpl.class);

    public IpAddressServiceImpl(IpAddressRepository ipAddressRepository, UserRepository userRepository, ModelMapper modelMapper) {
        this.ipAddressRepository = ipAddressRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public String getIp() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        return ip;
    }


    @Override
    public Long findAllVisits() {
        return ipAddressRepository.sumAllCounts();
    }

    @Override
    @Transactional
    public void checkIpAddressWhenUserLogin(String username, String ipAddress) {
        acquireIpAddressLock(ipAddress);
        try {
            Optional<IpAddress> findExistingIpAddress = ipAddressRepository.findByAddress(ipAddress);
            Optional<User> findUser = userRepository.findByUsername(username);

            if (findExistingIpAddress.isEmpty()) {
                IpAddress newAddress = new IpAddress();
                newAddress.setAddress(ipAddress);
                newAddress.setTimeToAdd(LocalDateTime.now());
                newAddress.setCountVisits(1L);
                findUser.ifPresent(newAddress::setUser);
                ipAddressRepository.save(newAddress);
            } else if (findExistingIpAddress.get().getUser() == null) {
                findUser.ifPresent(user ->
                        findExistingIpAddress.get().setUser(user));
                addView(findExistingIpAddress);
                ipAddressRepository.save(findExistingIpAddress.get());
            } else {
                findUser.ifPresent(user ->
                        findExistingIpAddress.get().setUser(user));
                addView(findExistingIpAddress);
                ipAddressRepository.save(findExistingIpAddress.get());
            }

            // Flush while the advisory lock is still held. Otherwise Hibernate
            // could delay the INSERT/UPDATE until after RELEASE_LOCK.
            ipAddressRepository.flush();
        } finally {
            ipAddressRepository.releaseIpAddressLock(ipAddress);
        }
    }

    private static void addView(Optional<IpAddress> findExistingIpAddress) {

        if (findExistingIpAddress.isPresent()) {
            findExistingIpAddress.get().setCountVisits(findExistingIpAddress.get().getCountVisits() + 1L);
            findExistingIpAddress.get().setLastSeen(LocalDateTime.now());
        }
    }

    @Override
    @Transactional
    public void checkIpAddressAndAddToDB(String ipAddress) {
        acquireIpAddressLock(ipAddress);
        try {
            int updatedRows = ipAddressRepository.updateExistingVisitByAddress(ipAddress);

            if (updatedRows == 0) {
                IpAddress newAddress = new IpAddress();
                newAddress.setAddress(ipAddress);
                newAddress.setTimeToAdd(LocalDateTime.now());
                newAddress.setCountVisits(1L);
                newAddress.setBanned(false);
                ipAddressRepository.saveAndFlush(newAddress);
            }
        } finally {
            ipAddressRepository.releaseIpAddressLock(ipAddress);
        }
    }

    private void acquireIpAddressLock(String ipAddress) {
        Integer lockAcquired = ipAddressRepository.acquireIpAddressLock(ipAddress);

        if (!Integer.valueOf(1).equals(lockAcquired)) {
            throw new CannotAcquireLockException("Could not acquire database lock for IP address");
        }
    }

    @Override
    @Transactional
    public boolean banIp(Long id) {
        return banOrUnbanIp(id, true);
    }

    @Override
    @Transactional
    public boolean unbanIp(Long id) {
        return banOrUnbanIp(id, false);
    }

    @Override
    public Page<AllIpDTO> getAllIpsAddress(Pageable pageable) {
        Page<IpAddress> all = ipAddressRepository.findAll(pageable);
        return getAllIpDTOS(all);
    }

    @Override
    public Page<AllIpDTO> findOnlyUsedByUser(Pageable pageable, String type) {
        Page<IpAddress> allByUserIsNotNull = ipAddressRepository.findAllByUserIsNotNull(pageable);

        return getAllIpDTOS(allByUserIsNotNull);
    }

    @Override
    public Page<AllIpDTO> findLastDay(Pageable pageable, String type) {
        LocalDateTime lastDay = LocalDateTime.now().minusDays(1);
        Page<IpAddress> findAllLastDay = ipAddressRepository.findAllIpAddressesFromLastDay(lastDay, pageable);

        return getAllIpDTOS(findAllLastDay);
    }

    @Override
    public Long findLastDayVisitor() {
        Result result = getResult();
        long countAll = ipAddressRepository.countUserForToday(result.startOfDay(), result.endOfDay());
        return countAll;
    }

    @Override
    public Long findNewUsersForToday() {

        Result result = getResult();
        long newUsersToday = ipAddressRepository.countNewUserForToday(result.startOfDay(), result.endOfDay());
        return newUsersToday;
    }

    @Override
    public Page<AllIpDTO> findNewForToday(Pageable pageable, String type) {
        Result result = getResult();
        Page<IpAddress> newUsersForToday = ipAddressRepository.findNewUsersForToday(result.startOfDay(),
                result.endOfDay(), pageable);
        return getAllIpDTOS(newUsersForToday);
    }

    @Override
    public Page<AllIpDTO> findAllBanned(Pageable pageable, String type) {
        Page<IpAddress> findAllIsBanned = ipAddressRepository.findAllByIsBannedIs(true, pageable);
        return getAllIpDTOS(findAllIsBanned);
    }

    @Override
    public Page<AllIpDTO> findByIpAddress(Pageable pageable, SearchIpDTO searchIpDTO) {
        Page<IpAddress> allByAddress = ipAddressRepository.findAllByAddress(pageable, searchIpDTO.getAddress());
        return getAllIpDTOS(allByAddress);
    }


    @Override
    public Page<AllIpDTO> findThirtyDaysAgo(Pageable pageable, String type) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        Page<IpAddress> allUserJoin30DaysAgo = ipAddressRepository.findAllIpAddressesFromLast30Days(thirtyDaysAgo, pageable);
        return getAllIpDTOS(allUserJoin30DaysAgo);
    }


    private Page<AllIpDTO> getAllIpDTOS(Page<IpAddress> entityToMap) {
        Page<AllIpDTO> findUserIsNotNull = entityToMap.map(
                ip -> {
                    AllIpDTO map = modelMapper.map(ip, AllIpDTO.class);
                    map.setIsBanned(ip.getBanned().toString());
                    if (ip.getUser() != null) {
                        map.setUserId(ip.getUser().getUsername());
                    }
                    return map;
                }
        );
        return findUserIsNotNull;
    }

    private boolean banOrUnbanIp(Long id, boolean banned) {
        Optional<IpAddress> findIpToBan = ipAddressRepository.findById(id);

        if (findIpToBan.isPresent()) {
            IpAddress ipAddress = findIpToBan.get();
            ipAddress.setBanned(banned);
            ipAddressRepository.save(ipAddress);
            String errMsg = String.format(SUCCESSFUL_CHANGE_IS_BANNED, banned, ipAddress.getAddress());
            LOGGER.error(errMsg);
            return true;
        }
        String errMsg = String.format(ERROR_CHANGE_IS_BANNED_CANT_FIND, id);
        LOGGER.error(errMsg);
        return false;
    }

    private static Result getResult() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        Result result = new Result(startOfDay, endOfDay);
        return result;
    }

    private record Result(LocalDateTime startOfDay, LocalDateTime endOfDay) {
    }
}
