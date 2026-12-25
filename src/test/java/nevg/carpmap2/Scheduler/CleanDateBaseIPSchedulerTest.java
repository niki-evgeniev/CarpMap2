package nevg.carpmap2.Scheduler;

import nevg.carpmap2.Models.Entity.IpAddress;
import nevg.carpmap2.Repository.IpAddressRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.Mockito.*;

class CleanDateBaseIPSchedulerTest {
    @Test void leavesDistinctRowsUntouched() {
        var repo = mock(IpAddressRepository.class); when(repo.findAll()).thenReturn(List.of());
        new CleanDateBaseIPScheduler(repo).cleanDbIp(); verify(repo, never()).deleteAll();
    }
    @Test void removesRepeatedRowsUsingRepository() {
        var repo = mock(IpAddressRepository.class); var ip = new IpAddress();
        when(repo.findAll()).thenReturn(List.of(ip, ip));
        new CleanDateBaseIPScheduler(repo).cleanDbIp(); verify(repo).deleteAll(); verify(repo).saveAll(List.of(ip));
    }
}