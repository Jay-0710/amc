package in.amcreminder.service;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.enums.ServiceRequestStatus;
import in.amcreminder.enums.UserRole;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.response.DashboardSummaryDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.DeliveryOrderDao;
import in.amcreminder.repository.FollowUpDao;
import in.amcreminder.repository.NotificationLogDao;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.ReminderJobDao;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.repository.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final CustomerDao customerDao;
    private final AmcContractDao amcContractDao;
    private final ServiceRequestDao serviceRequestDao;
    private final OrderDao orderDao;
    private final DeliveryOrderDao deliveryOrderDao;
    private final UserDao userDao;
    private final FollowUpDao followUpDao;
    private final ReminderJobDao reminderJobDao;
    private final NotificationLogDao notificationLogDao;
    private final IAmcRequestContextFacade contextFacade;

    public DashboardSummaryDto getDashboardSummary() {
        String companyId = contextFacade.getCompanyId();

        Date now = new Date();
        Date future30 = Date.from(Instant.now().plus(30, ChronoUnit.DAYS));
        String todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        long totalCustomers = customerDao.countForCompany(companyId);
        long totalEmployees = userDao.count(Criteria.where("companyId").is(companyId).and("role").is(UserRole.EMPLOYEE));

        // AMC Metrics
        long activeAmcs = amcContractDao.countForCompany(Criteria.where("status").is(ContractStatus.ACTIVE), companyId);
        long expiringAmcs = amcContractDao.countExpiringAmcs(companyId, now, future30);
        long expiredAmcs = amcContractDao.countExpiredAmcs(companyId, now);
        long pendingFollowUps = followUpDao.countPendingFollowUps(companyId);

        // Service Request Metrics
        long pendingSRs = serviceRequestDao.countForCompany(
                new Criteria().orOperator(
                        Criteria.where("serviceStatus").is(ServiceRequestStatus.OPEN),
                        Criteria.where("serviceStatus").is(ServiceRequestStatus.ASSIGNED),
                        Criteria.where("serviceStatus").is(ServiceRequestStatus.IN_PROGRESS)
                ), companyId);
        long completedSRs = serviceRequestDao.countForCompany(Criteria.where("serviceStatus").is(ServiceRequestStatus.COMPLETED), companyId);

        // Order Metrics
        long pendingOrders = orderDao.countForCompany(
                new Criteria().orOperator(
                        Criteria.where("orderStatus").is(OrderStatus.RECEIVED),
                        Criteria.where("orderStatus").is(OrderStatus.PROCESSING)
                ), companyId);
        long readyOrders = orderDao.countForCompany(Criteria.where("orderStatus").is(OrderStatus.READY), companyId);

        // Delivery Metrics
        long todayDeliveries = deliveryOrderDao.countForCompany(Criteria.where("deliveryDate").is(todayStr), companyId);
        long pendingDeliveries = deliveryOrderDao.countForCompany(
                new Criteria().andOperator(
                        Criteria.where("deliveryDate").is(todayStr),
                        new Criteria().orOperator(
                                Criteria.where("deliveryStatus").is(DeliveryStatus.PENDING),
                                Criteria.where("deliveryStatus").is(DeliveryStatus.ASSIGNED),
                                Criteria.where("deliveryStatus").is(DeliveryStatus.OUT_FOR_DELIVERY)
                        )
                ), companyId);

        // Calculate renewed contracts revenue
        List<AmcContract> renewedContracts = amcContractDao.findForCompany(
                Criteria.where("previousContractId").exists(true).ne(null),
                companyId
        );

        BigDecimal renewalRevenue = renewedContracts.stream()
                .map(c -> c.getAmount() != null ? c.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long renewedCount = renewedContracts.size();
        long totalEligible = renewedCount + expiredAmcs;
        double conversionRate = totalEligible > 0 ? ((double) renewedCount / totalEligible) * 100.0 : 0.0;

        // Reminder delivery stats
        long submittedCount = notificationLogDao.countByStatus(companyId, NotificationStatus.SUBMITTED);
        long deliveredCount = notificationLogDao.countByStatus(companyId, NotificationStatus.DELIVERED);
        long failedCount = notificationLogDao.countByStatus(companyId, NotificationStatus.FAILED);
        long pendingJobsCount = reminderJobDao.countSearchJobs(companyId, ReminderJobStatus.PENDING);

        return DashboardSummaryDto.builder()
                .totalCustomers(totalCustomers)
                .totalEmployees(totalEmployees)
                .activeAmcs(activeAmcs)
                .expiringAmcs30Days(expiringAmcs)
                .expiredAmcs(expiredAmcs)
                .pendingFollowUps(pendingFollowUps)
                .todayServiceRequests(pendingSRs + completedSRs)
                .pendingServiceRequests(pendingSRs)
                .completedServiceRequests(completedSRs)
                .todayOrders(pendingOrders + readyOrders)
                .pendingOrders(pendingOrders)
                .readyOrders(readyOrders)
                .todayDeliveries(todayDeliveries)
                .pendingDeliveries(pendingDeliveries)
                .outstandingCustomerPayments(BigDecimal.valueOf(12500))
                .totalRevenue(renewalRevenue)
                .renewalRevenue(renewalRevenue)
                .conversionRate(Math.round(conversionRate * 10.0) / 10.0)
                .reminderStats(DashboardSummaryDto.ReminderDeliveryStats.builder()
                        .submitted(submittedCount)
                        .delivered(deliveredCount)
                        .failed(failedCount)
                        .pending(pendingJobsCount)
                        .build())
                .build();
    }

    public in.amcreminder.model.response.EmployeeDashboardDto getEmployeeDashboard() {
        String companyId = contextFacade.getCompanyId();
        in.amcreminder.model.entity.User currentUser = contextFacade.getUser();
        String userId = currentUser.get_id();
        String todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<in.amcreminder.model.entity.ServiceRequest> srs = serviceRequestDao.findByAssignedUser(userId, companyId);
        List<in.amcreminder.model.response.ServiceRequestDto> activeSRs = srs.stream()
                .filter(sr -> sr.getServiceStatus() != ServiceRequestStatus.COMPLETED && sr.getServiceStatus() != ServiceRequestStatus.CANCELLED)
                .map(sr -> in.amcreminder.model.response.ServiceRequestDto.builder()
                        .id(sr.get_id())
                        .serviceRequestNumber(sr.getServiceRequestNumber())
                        .serviceType(sr.getServiceType())
                        .issueDescription(sr.getIssueDescription())
                        .servicePriority(sr.getServicePriority())
                        .serviceStatus(sr.getServiceStatus())
                        .preferredVisitDate(sr.getPreferredVisitDate())
                        .build())
                .collect(java.util.stream.Collectors.toList());

        List<in.amcreminder.model.entity.DeliveryOrder> deliveries = deliveryOrderDao.searchDeliveries(companyId, todayStr, null, null, userId, 0, 50);
        List<in.amcreminder.model.response.DeliveryOrderDto> activeDeliveries = deliveries.stream()
                .filter(d -> d.getDeliveryStatus() != DeliveryStatus.DELIVERED && d.getDeliveryStatus() != DeliveryStatus.CANCELLED)
                .map(d -> in.amcreminder.model.response.DeliveryOrderDto.builder()
                        .id(d.get_id())
                        .deliveryOrderNumber(d.getDeliveryOrderNumber())
                        .customerName(d.getCustomerName())
                        .deliveryAddress(d.getDeliveryAddress())
                        .productName(d.getProductName())
                        .plannedQuantity(d.getPlannedQuantity())
                        .deliveryStatus(d.getDeliveryStatus())
                        .build())
                .collect(java.util.stream.Collectors.toList());

        long completedSRCount = srs.stream().filter(sr -> sr.getServiceStatus() == ServiceRequestStatus.COMPLETED).count();

        return in.amcreminder.model.response.EmployeeDashboardDto.builder()
                .employeeId(userId)
                .employeeName(currentUser.getFullName())
                .assignedServiceRequestsCount(activeSRs.size())
                .assignedDeliveriesCount(activeDeliveries.size())
                .completedTasksCount(completedSRCount)
                .assignedServiceRequests(activeSRs)
                .assignedDeliveries(activeDeliveries)
                .build();
    }
}
