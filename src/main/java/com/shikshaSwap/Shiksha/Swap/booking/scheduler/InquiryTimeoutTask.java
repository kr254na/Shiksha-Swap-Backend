package com.shikshaSwap.Shiksha.Swap.booking.scheduler;

import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.booking.model.StudentInquiry;
import com.shikshaSwap.Shiksha.Swap.booking.model.TutorBid;
import com.shikshaSwap.Shiksha.Swap.booking.repository.InquiryRepo;
import com.shikshaSwap.Shiksha.Swap.booking.repository.TutorBidRepo;
import com.shikshaSwap.Shiksha.Swap.booking.service.InquiryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class InquiryTimeoutTask {
    @Autowired
    private InquiryRepo inquiryRepo;
    @Autowired
    private TutorBidRepo tutorBidRepo;
    private static final Logger logger = LoggerFactory.getLogger(InquiryService.class);
    @Scheduled(fixedRate = 60000) // Run every 1 minute to catch instant timeouts quickly
    @Transactional
    public void resetExpiredSelections() {
        LocalDateTime instantThreshold = LocalDateTime.now().minusMinutes(5);
        LocalDateTime standardThreshold = LocalDateTime.now().minusHours(2);
        List<TutorBid> activeSelections = tutorBidRepo.findByIsSelectedTrue();
        int resetCount = 0;
        for (TutorBid bid : activeSelections) {
            StudentInquiry inquiry = bid.getInquiry();
            LocalDateTime selectionTime = bid.getSelectedAt();
            // Check if the specific bid has timed out based on its type
            boolean isInstantTimeout = inquiry.isInstant() && selectionTime.isBefore(instantThreshold);
            boolean isStandardTimeout = !inquiry.isInstant() && selectionTime.isBefore(standardThreshold);
            if (isInstantTimeout || isStandardTimeout) {
                // Reset the state
                inquiry.setStatus(InquiryStatus.OPEN);
                bid.setSelected(false);
                bid.setSelectedAt(null);
                inquiryRepo.save(inquiry);
                tutorBidRepo.save(bid);
                resetCount++;
            }
        }
        if (resetCount > 0) {
            logger.info("Cleaned up " + resetCount + " expired selections (Instant/Standard).");
        }
    }

    @Scheduled(cron = "0 0/30 * * * *")
    @Transactional
    public void expirePastInquiries() {
        List<InquiryStatus> statuses = List.of(InquiryStatus.OPEN, InquiryStatus.SELECTION_IN_PROGRESS);
        List<StudentInquiry> expiredInquiries = inquiryRepo.findAllByStatusInAndPreferredTimeBefore(
                statuses, LocalDateTime.now());
        if (!expiredInquiries.isEmpty()) {
            expiredInquiries.forEach(inquiry -> {
                inquiry.setStatus(InquiryStatus.EXPIRED);
            });
            inquiryRepo.saveAll(expiredInquiries);
            logger.info("Expired {} past-due inquiries from the marketplace.", expiredInquiries.size());
        }
    }
}
