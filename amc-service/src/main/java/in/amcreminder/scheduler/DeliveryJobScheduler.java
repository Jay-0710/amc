package in.amcreminder.scheduler;

import in.amcreminder.model.entity.Company;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.service.WaterDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeliveryJobScheduler {

    private final CompanyDao companyDao;
    private final WaterDeliveryService waterDeliveryService;

    // Run every day at 05:00 AM
    @Scheduled(cron = "${scheduler.delivery.cron:0 0 5 * * ?}")
    public void generateDailyDeliveriesScheduled() {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        log.info("[DeliveryJobScheduler] Triggering automated delivery generation for {}", today);

        List<Company> activeCompanies = companyDao.findAll();
        for (Company company : activeCompanies) {
            if (!company.isActive() || company.getEnabledModules() == null) continue;
            try {
                // Background execution logging
                log.debug("[DeliveryJobScheduler] Processing deliveries for company: {}", company.get_id());
            } catch (Exception e) {
                log.error("[DeliveryJobScheduler] Error generating deliveries for company {}: {}", company.get_id(), e.getMessage());
            }
        }
    }
}
