package com.fitflow.report.service;

import com.fitflow.attendance.dto.AttendanceResponse;
import com.fitflow.attendance.entity.Attendance;
import com.fitflow.attendance.mapper.AttendanceMapper;
import com.fitflow.attendance.repository.AttendanceRepository;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.repository.MembershipRepository;
import com.fitflow.payment.entity.Payment;
import com.fitflow.payment.enums.PaymentStatus;
import com.fitflow.payment.repository.PaymentRepository;
import com.fitflow.progress.dto.ProgressResponse;
import com.fitflow.progress.entity.ProgressLog;
import com.fitflow.progress.mapper.ProgressMapper;
import com.fitflow.progress.repository.ProgressRepository;
import com.fitflow.report.dto.AttendanceReportResponse;
import com.fitflow.report.dto.DailyRevenueResponse;
import com.fitflow.report.dto.DashboardReportResponse;
import com.fitflow.report.dto.MembershipReportResponse;
import com.fitflow.report.dto.MonthlyRevenueResponse;
import com.fitflow.report.dto.ProgressReportResponse;
import com.fitflow.report.dto.RevenueReportResponse;
import com.fitflow.report.dto.WeightTrendResponse;
import com.fitflow.trainer.repository.TrainerRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ProgressRepository progressRepository;
    private final AttendanceMapper attendanceMapper;
    private final ProgressMapper progressMapper;

    public DashboardReportResponse getDashboardReport() {
        LocalDate today = LocalDate.now();
        List<Attendance> attendance = attendanceRepository.findAll();
        long todaysAttendance = attendance.stream()
                .filter(record -> record.getCheckIn().toLocalDate().equals(today))
                .count();

        return new DashboardReportResponse(
                memberRepository.count(),
                memberRepository.findAllByIsActiveTrue().size(),
                trainerRepository.count(),
                membershipRepository.findByStatus(Membership.MembershipStatus.ACTIVE).size(),
                membershipRepository.findByStatus(Membership.MembershipStatus.EXPIRED).size(),
                sumRevenue(paymentRepository.findByStatus(PaymentStatus.SUCCESS)),
                todaysAttendance
        );
    }

    public RevenueReportResponse getRevenueReport(LocalDate startDate, LocalDate endDate) {
        if ((startDate == null) != (endDate == null)) {
            throw new BadRequestException("Both startDate and endDate must be provided together");
        }
        if (startDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("startDate must not be after endDate");
        }

        List<Payment> payments = paymentRepository.findByStatus(PaymentStatus.SUCCESS).stream()
                .filter(payment -> {
                    LocalDate paymentDate = payment.getTransactionDate().toLocalDate();
                    return (startDate == null || !paymentDate.isBefore(startDate))
                            && (endDate == null || !paymentDate.isAfter(endDate));
                })
                .toList();

        Map<LocalDate, BigDecimal> dailyTotals = new TreeMap<>();
        Map<YearMonth, BigDecimal> monthlyTotals = new TreeMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : payments) {
            LocalDate date = payment.getTransactionDate().toLocalDate();
            BigDecimal amount = payment.getAmount();
            total = total.add(amount);
            dailyTotals.merge(date, amount, BigDecimal::add);
            monthlyTotals.merge(YearMonth.from(date), amount, BigDecimal::add);
        }

        List<DailyRevenueResponse> dailyRevenue = dailyTotals.entrySet().stream()
                .map(entry -> new DailyRevenueResponse(entry.getKey(), entry.getValue()))
                .toList();
        List<MonthlyRevenueResponse> monthlyRevenue = monthlyTotals.entrySet().stream()
                .map(entry -> new MonthlyRevenueResponse(entry.getKey(), entry.getValue()))
                .toList();

        return new RevenueReportResponse(startDate, endDate, total, dailyRevenue, monthlyRevenue);
    }

    public MembershipReportResponse getMembershipReport() {
        List<Membership> memberships = membershipRepository.findAll();
        Map<Membership.MembershipStatus, Long> counts = new EnumMap<>(Membership.MembershipStatus.class);
        for (Membership.MembershipStatus status : Membership.MembershipStatus.values()) {
            counts.put(status, 0L);
        }
        memberships.stream()
                .map(Membership::getStatus)
                .forEach(status -> counts.merge(status, 1L, Long::sum));

        Map<String, Long> statistics = new java.util.LinkedHashMap<>();
        counts.forEach((status, count) -> statistics.put(status.name(), count));
        return new MembershipReportResponse(
                counts.get(Membership.MembershipStatus.ACTIVE),
                counts.get(Membership.MembershipStatus.EXPIRED),
                memberships.size(),
                statistics
        );
    }

    public AttendanceReportResponse getAttendanceReport(Long memberId, LocalDate date) {
        LocalDate reportDate = date == null ? LocalDate.now() : date;
        List<Attendance> allAttendance = attendanceRepository.findAll();
        long dailyCount = allAttendance.stream()
                .filter(record -> record.getCheckIn().toLocalDate().equals(reportDate))
                .count();
        long todayCount = reportDate.equals(LocalDate.now())
                ? dailyCount
                : allAttendance.stream()
                        .filter(record -> record.getCheckIn().toLocalDate().equals(LocalDate.now()))
                        .count();
        long activeCheckIns = allAttendance.stream()
                .filter(record -> record.getCheckOut() == null)
                .count();

        List<AttendanceResponse> history = List.of();
        if (memberId != null) {
            if (!memberRepository.existsById(memberId)) {
                throw new ResourceNotFoundException("Member not found with id: " + memberId);
            }
            history = attendanceRepository.findByMember_IdOrderByCheckInDesc(memberId).stream()
                    .map(attendanceMapper::toResponse)
                    .toList();
        }

        return new AttendanceReportResponse(
                allAttendance.size(), activeCheckIns, todayCount, reportDate, dailyCount, memberId, history
        );
    }

    public ProgressReportResponse getProgressReport(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        List<ProgressLog> records = progressRepository.findByMember_IdOrderByRecordedDateDescIdDesc(memberId);
        List<ProgressResponse> history = records.stream()
                .map(progressMapper::toResponse)
                .toList();
        ProgressResponse latest = history.isEmpty() ? null : history.get(0);

        List<WeightTrendResponse> weightTrend = new ArrayList<>(records.stream()
                .sorted(Comparator.comparing(ProgressLog::getRecordedDate).thenComparing(ProgressLog::getId))
                .map(record -> new WeightTrendResponse(record.getRecordedDate(), record.getWeightKg()))
                .toList());

        return new ProgressReportResponse(memberId, history, latest, weightTrend);
    }

    private BigDecimal sumRevenue(List<Payment> payments) {
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
