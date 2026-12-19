package nevg.carpmap2.Service.Impl;

import nevg.carpmap2.Models.DTO.Ip.AllIpDTO;
import nevg.carpmap2.Models.DTO.Ip.SearchIpDTO;
import nevg.carpmap2.Models.Entity.IpAddress;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.IpAddressRepository;
import nevg.carpmap2.Repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IpAddressServiceImplTest {

    @Mock
    private IpAddressRepository ipAddressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private IpAddressServiceImpl ipAddressService;

    private IpAddress ipAddress;
    private User user;

    @BeforeEach
    void setUp() {
        ipAddress = new IpAddress();
        ipAddress.setId(1L);
        ipAddress.setAddress("192.168.0.1");
        ipAddress.setCountVisits(1L);
        ipAddress.setTimeToAdd(LocalDateTime.now().minusDays(2));
        ipAddress.setLastSeen(LocalDateTime.now().minusHours(1));
        ipAddress.setBanned(false);

        user = new User();
        user.setId(1L);
        user.setUsername("testUser");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void getIp_ShouldReturnForwardedHeader_WhenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "10.10.10.10");
        request.setRemoteAddr("127.0.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        String result = ipAddressService.getIp();

        assertEquals("10.10.10.10", result);
    }

    @Test
    void getIp_ShouldReturnRemoteAddress_WhenForwardedHeaderMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        String result = ipAddressService.getIp();

        assertEquals("127.0.0.1", result);
    }

    @Test
    void findAllVisits_ShouldReturnVisitCount() {
        when(ipAddressRepository.sumAllCounts()).thenReturn(10L);

        Long result = ipAddressService.findAllVisits();

        assertEquals(10L, result);
        verify(ipAddressRepository).sumAllCounts();
    }

    @Test
    void checkIpAddressWhenUserLogin_NewIp_ShouldSaveIpWithUser() {
        when(ipAddressRepository.acquireIpAddressLock("192.168.0.1")).thenReturn(1);
        when(ipAddressRepository.findByAddress("192.168.0.1")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));

        ipAddressService.checkIpAddressWhenUserLogin("testUser", "192.168.0.1");

        ArgumentCaptor<IpAddress> captor = ArgumentCaptor.forClass(IpAddress.class);
        verify(ipAddressRepository).save(captor.capture());
        assertEquals("192.168.0.1", captor.getValue().getAddress());
        assertEquals(1L, captor.getValue().getCountVisits());
        assertEquals(user, captor.getValue().getUser());
        assertNotNull(captor.getValue().getTimeToAdd());
        verify(ipAddressRepository).flush();
        verify(ipAddressRepository).releaseIpAddressLock("192.168.0.1");
    }

    @Test
    void checkIpAddressWhenUserLogin_ExistingIpWithoutUser_ShouldAttachUserAndIncrementCount() {
        when(ipAddressRepository.acquireIpAddressLock("192.168.0.1")).thenReturn(1);
        ipAddress.setUser(null);
        when(ipAddressRepository.findByAddress("192.168.0.1")).thenReturn(Optional.of(ipAddress));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));

        ipAddressService.checkIpAddressWhenUserLogin("testUser", "192.168.0.1");

        assertEquals(2L, ipAddress.getCountVisits());
        assertEquals(user, ipAddress.getUser());
        assertNotNull(ipAddress.getLastSeen());
        verify(ipAddressRepository).save(ipAddress);
    }

    @Test
    void checkIpAddressWhenUserLogin_ExistingIpWithUser_ShouldIncrementCount() {
        when(ipAddressRepository.acquireIpAddressLock("192.168.0.1")).thenReturn(1);
        ipAddress.setUser(user);
        when(ipAddressRepository.findByAddress("192.168.0.1")).thenReturn(Optional.of(ipAddress));
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));

        ipAddressService.checkIpAddressWhenUserLogin("testUser", "192.168.0.1");

        assertEquals(2L, ipAddress.getCountVisits());
        verify(ipAddressRepository).save(ipAddress);
    }

    @Test
    void checkIpAddressAndAddToDB_NewIp_ShouldSaveIp() {
        String newIp = "192.168.0.2";
        when(ipAddressRepository.acquireIpAddressLock(newIp)).thenReturn(1);
        when(ipAddressRepository.updateExistingVisitByAddress(newIp)).thenReturn(0);

        ipAddressService.checkIpAddressAndAddToDB(newIp);

        ArgumentCaptor<IpAddress> captor = ArgumentCaptor.forClass(IpAddress.class);
        verify(ipAddressRepository).saveAndFlush(captor.capture());
        assertEquals(newIp, captor.getValue().getAddress());
        assertEquals(1L, captor.getValue().getCountVisits());
        verify(ipAddressRepository).releaseIpAddressLock(newIp);
    }

    @Test
    void checkIpAddressAndAddToDB_ExistingIp_ShouldIncrementCountAndSetLastSeen() {
        when(ipAddressRepository.acquireIpAddressLock("192.168.0.1")).thenReturn(1);
        when(ipAddressRepository.updateExistingVisitByAddress("192.168.0.1")).thenReturn(1);

        ipAddressService.checkIpAddressAndAddToDB("192.168.0.1");

        verify(ipAddressRepository).updateExistingVisitByAddress("192.168.0.1");
        verify(ipAddressRepository, never()).saveAndFlush(any(IpAddress.class));
        verify(ipAddressRepository).releaseIpAddressLock("192.168.0.1");
    }

    @Test
    void banIp_ShouldBanIp() {
        when(ipAddressRepository.findById(1L)).thenReturn(Optional.of(ipAddress));

        boolean result = ipAddressService.banIp(1L);

        assertTrue(result);
        assertTrue(ipAddress.getBanned());
        verify(ipAddressRepository).save(ipAddress);
    }

    @Test
    void banIp_ShouldReturnFalse_WhenIpMissing() {
        when(ipAddressRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = ipAddressService.banIp(1L);

        assertFalse(result);
        verify(ipAddressRepository, never()).save(any(IpAddress.class));
    }

    @Test
    void unbanIp_ShouldUnbanIp() {
        ipAddress.setBanned(true);
        when(ipAddressRepository.findById(1L)).thenReturn(Optional.of(ipAddress));

        boolean result = ipAddressService.unbanIp(1L);

        assertTrue(result);
        assertFalse(ipAddress.getBanned());
        verify(ipAddressRepository).save(ipAddress);
    }

    @Test
    void unbanIp_ShouldReturnFalse_WhenIpMissing() {
        when(ipAddressRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = ipAddressService.unbanIp(1L);

        assertFalse(result);
        verify(ipAddressRepository, never()).save(any(IpAddress.class));
    }

    @Test
    void getAllIpsAddress_ShouldReturnMappedPageWithBannedAndUserId() {
        ipAddress.setUser(user);
        AllIpDTO allIpDTO = new AllIpDTO();
        allIpDTO.setAddress("192.168.0.1");
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.getAllIpsAddress(Pageable.unpaged());

        assertFalse(result.isEmpty());
        assertEquals("192.168.0.1", result.getContent().get(0).getAddress());
        assertEquals("false", result.getContent().get(0).getIsBanned());
        assertEquals("testUser", result.getContent().get(0).getUserId());
    }

    @Test
    void findOnlyUsedByUser_ShouldReturnMappedPage() {
        ipAddress.setUser(user);
        AllIpDTO allIpDTO = new AllIpDTO();
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAllByUserIsNotNull(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findOnlyUsedByUser(Pageable.unpaged(), "user");

        assertEquals(1, result.getContent().size());
        assertEquals("testUser", result.getContent().get(0).getUserId());
    }

    @Test
    void findLastDay_ShouldReturnMappedPage() {
        AllIpDTO allIpDTO = new AllIpDTO();
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAllIpAddressesFromLastDay(any(LocalDateTime.class), any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findLastDay(Pageable.unpaged(), "lastDay");

        assertEquals(1, result.getContent().size());
        verify(ipAddressRepository).findAllIpAddressesFromLastDay(any(LocalDateTime.class), any(Pageable.class));
    }

    @Test
    void findLastDayVisitor_ShouldReturnCount() {
        when(ipAddressRepository.countUserForToday(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(5L);

        Long result = ipAddressService.findLastDayVisitor();

        assertEquals(5L, result);
    }

    @Test
    void findNewUsersForToday_ShouldReturnCount() {
        when(ipAddressRepository.countNewUserForToday(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(3L);

        Long result = ipAddressService.findNewUsersForToday();

        assertEquals(3L, result);
    }

    @Test
    void findNewForToday_ShouldReturnMappedPage() {
        AllIpDTO allIpDTO = new AllIpDTO();
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findNewUsersForToday(any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findNewForToday(Pageable.unpaged(), "new");

        assertEquals(1, result.getContent().size());
    }

    @Test
    void findAllBanned_ShouldReturnBannedIps() {
        ipAddress.setBanned(true);
        AllIpDTO allIpDTO = new AllIpDTO();
        allIpDTO.setAddress("192.168.0.1");
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAllByIsBannedIs(eq(true), any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findAllBanned(Pageable.unpaged(), "banned");

        assertFalse(result.isEmpty());
        assertEquals("true", result.getContent().get(0).getIsBanned());
    }

    @Test
    void findByIpAddress_ShouldReturnMatchingIps() {
        SearchIpDTO searchIpDTO = new SearchIpDTO();
        searchIpDTO.setAddress("192.168.0.1");
        AllIpDTO allIpDTO = new AllIpDTO();
        allIpDTO.setAddress("192.168.0.1");
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAllByAddress(any(Pageable.class), eq("192.168.0.1"))).thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findByIpAddress(Pageable.unpaged(), searchIpDTO);

        assertFalse(result.isEmpty());
        assertEquals("192.168.0.1", result.getContent().get(0).getAddress());
        assertEquals("false", result.getContent().get(0).getIsBanned());
    }

    @Test
    void findThirtyDaysAgo_ShouldReturnMappedPage() {
        AllIpDTO allIpDTO = new AllIpDTO();
        Page<IpAddress> page = new PageImpl<>(List.of(ipAddress));
        when(ipAddressRepository.findAllIpAddressesFromLast30Days(any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);
        when(modelMapper.map(ipAddress, AllIpDTO.class)).thenReturn(allIpDTO);

        Page<AllIpDTO> result = ipAddressService.findThirtyDaysAgo(Pageable.unpaged(), "30days");

        assertEquals(1, result.getContent().size());
    }
}
