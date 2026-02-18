package com.shikshaSwap.Shiksha.Swap.booking.service;

import com.shikshaSwap.Shiksha.Swap.booking.dto.*;
import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.booking.events.InquiryEvent;
import com.shikshaSwap.Shiksha.Swap.booking.exception.*;
import com.shikshaSwap.Shiksha.Swap.booking.model.Booking;
import com.shikshaSwap.Shiksha.Swap.booking.model.StudentInquiry;
import com.shikshaSwap.Shiksha.Swap.booking.model.Subject;
import com.shikshaSwap.Shiksha.Swap.booking.model.TutorBid;
import com.shikshaSwap.Shiksha.Swap.booking.repository.BookingRepo;
import com.shikshaSwap.Shiksha.Swap.booking.repository.InquiryRepo;
import com.shikshaSwap.Shiksha.Swap.booking.repository.SubjectRepo;
import com.shikshaSwap.Shiksha.Swap.booking.repository.TutorBidRepo;
import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.identity.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InquiryService {

    @Autowired
    private InquiryRepo inquiryRepo;
    @Autowired
    private SubjectRepo subjectRepo;
    @Autowired
    private UserRepo userRepository;
    @Autowired
    private TutorBidRepo tutorBidRepo;
    @Autowired
    private BookingRepo bookingRepo;
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Transactional
    public StudentInquiry createInquiry(InquiryRequest dto, String username) {
        User student = userRepository.findByUsername(username);
        if(student==null){
                throw new StudentNotFoundException("Authenticated student not found");
        }
        Subject subject = subjectRepo.findById(dto.subjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Subject not found"));
        boolean exists = inquiryRepo.existsByStudentIdAndSubjectIdAndStatus(
                student.getId(), dto.subjectId(), InquiryStatus.OPEN);
        if (exists) {
            throw new IllegalStateException("You already have an open inquiry for this subject.");
        }
        validateUserSchedule(student.getId(), dto.sessionTime(), dto.durationInMinutes());
        StudentInquiry inquiry = new StudentInquiry();
        inquiry.setStudent(student);
        inquiry.setSubject(subject);
        inquiry.setTopic(dto.topic());
        inquiry.setPreferredTime(dto.sessionTime());
        inquiry.setDurationInMinutes(dto.durationInMinutes());
        inquiry.setStudentProposedPrice(dto.studentProposedPrice());
        inquiry.setMode(dto.mode());
        inquiry.setStatus(InquiryStatus.OPEN);
        inquiry.setInstant(dto.isInstant());
        return inquiryRepo.save(inquiry);
    }

    private TutorFeedResponse mapToTutorFeedResponse(StudentInquiry inquiry) {
        return new TutorFeedResponse(
                inquiry.getId(),
                inquiry.getStudent().getFirstName(),
                inquiry.getSubject().getName(),
                inquiry.getTopic(),
                inquiry.getPreferredTime(),
                inquiry.getDurationInMinutes(),
                inquiry.getStudentProposedPrice(),
                calculateRecommendedPrice(inquiry),
                inquiry.getMode(),
                inquiry.getCreatedAt(),
                inquiry.isInstant()
        );
    }

    public Page<TutorFeedResponse> getOpenInquiriesForTutor(MarketplaceFilterRequest filters,int page,int size) {
        List<Long> subjectIds = (filters.subjectIds() != null && filters.subjectIds().isEmpty())
                ? null : filters.subjectIds();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StudentInquiry> inquiryPage = inquiryRepo.findWithFilters(
                subjectIds, filters.keyword(), filters.mode(), filters.minPrice(),
                filters.isInstant(), filters.maxDuration(), filters.preferredDate(),
                pageable
        );
        return inquiryPage.map(this::mapToTutorFeedResponse);
    }

    private Double calculateRecommendedPrice(StudentInquiry inquiry) {
        // Basic logic: 500 base + 2 per minute
        return 500.0 + (inquiry.getDurationInMinutes() * 2.0);
    }

    @Transactional
    public TutorBidResponse placeBid(Long inquiryId, TutorBidRequest dto, String username) {
        StudentInquiry inquiry = inquiryRepo.findById(inquiryId)
                .orElseThrow(() -> new InquiryNotFoundException("Inquiry not found"));
        User tutor = userRepository.findByUsername(username);
                if(tutor==null) {
                    throw new TutorNotFoundException("Tutor not found");
                }
        if (tutorBidRepo.existsByInquiryIdAndTutorId(inquiryId, tutor.getId())) {
            throw new IllegalStateException("You have already placed a bid for this inquiry.");
        }
        if(username.equals(inquiry.getStudent().getUsername())){
            throw new IllegalStateException("You cannot place the bid on your own enquiry");
        }
        validateUserSchedule(tutor.getId(), inquiry.getPreferredTime(), inquiry.getDurationInMinutes());
        TutorBid bid = new TutorBid();
        bid.setInquiry(inquiry);
        bid.setTutor(tutor);
        bid.setBidPrice(dto.proposedPrice());
        bid.setSelected(false);
        bid.setCreatedAt(LocalDateTime.now());
        bid.setRecommendedPrice(calculateRecommendedPrice(bid.getInquiry()));
        bid.setPaid(false);
        TutorBid savedBid = tutorBidRepo.save(bid);
        return new TutorBidResponse(
                savedBid.getId(),
                inquiryId,
                savedBid.getBidPrice(),
                "PENDING",
                "Your bid has been added to the student's waiting list."
        );
    }

    public List<StudentWaitingListResponse> getBidsForInquiry(Long inquiryId, String username) {
        StudentInquiry inquiry = inquiryRepo.findById(inquiryId)
                .orElseThrow(() -> new InquiryNotFoundException("Inquiry not found"));
        if (!inquiry.getStudent().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: You cannot view bids for another user's inquiry.");
        }
        return tutorBidRepo.findByInquiryId(inquiryId).stream()
                .map(bid -> new StudentWaitingListResponse(
                        bid.getId(),
                        bid.getBidPrice(),
                        bid.getTutor().getId(),
                        bid.getTutor().getFirstName(),
                        bid.getTutor().getLastName(),
                        bid.getTutor().getProfilePicUrl(),
                        bid.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void selectTutor(Long bidId, String username) {
        TutorBid bid = tutorBidRepo.findById(bidId)
                .orElseThrow(() -> new BidNotFoundException("Bid not found"));
        StudentInquiry inquiry = bid.getInquiry();
        if (!inquiry.getStudent().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: You cannot select a tutor for an inquiry you did not create.");
        }
        if (inquiry.getStatus() == InquiryStatus.SELECTION_IN_PROGRESS) {
            throw new IllegalStateException("A tutor has already been selected for this inquiry.");
        }
        validateUserSchedule(
                bid.getTutor().getId(),
                inquiry.getPreferredTime(),
                inquiry.getDurationInMinutes()
        );
        bid.setSelected(true);
        bid.setSelectedAt(LocalDateTime.now());
        inquiry.setStatus(InquiryStatus.SELECTION_IN_PROGRESS);
        tutorBidRepo.save(bid);
        inquiryRepo.save(inquiry);
        eventPublisher.publishEvent(new InquiryEvent(
                bid.getTutor().getEmail(),
                bid.getTutor().getFirstName(),
                inquiry.getTopic(),
                bid.getBidPrice(),
                inquiry.isInstant()
        ));
    }

    @Transactional
    public TutorBookingResponse finalizeBookingAfterPayment(Long bidId, String username) {
        TutorBid winningBid = tutorBidRepo.findById(bidId)
                .orElseThrow(() -> new BidNotFoundException("Bid not found"));
        if (!winningBid.getTutor().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: You cannot pay commission for another tutor's bid.");
        }
        if (!winningBid.isSelected()) {
            throw new IllegalStateException("Bid must be selected by a student before payment.");
        }
        if (winningBid.isPaid()) {
            throw new IllegalStateException("Commission for this bid has already been paid.");
        }
        StudentInquiry inquiry = winningBid.getInquiry();
        if (inquiry.getStatus() != InquiryStatus.SELECTION_IN_PROGRESS) {
            throw new IllegalStateException("This inquiry is not currently in the selection phase.");
        }
        Booking booking = new Booking();
        booking.setLearner(inquiry.getStudent());
        booking.setTutor(winningBid.getTutor());
        booking.setSubject(inquiry.getSubject());
        booking.setBookingTopic(inquiry.getTopic());
        booking.setStudentProposedPrice(inquiry.getStudentProposedPrice());
        booking.setTutorFinalPrice(winningBid.getBidPrice());
        booking.setSessionTime(inquiry.getPreferredTime());
        booking.setDurationInMinutes(inquiry.getDurationInMinutes());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setLectureMode(inquiry.getMode());
        tutorBidRepo.deleteByInquiryId(inquiry.getId());
        inquiryRepo.delete(inquiry);
        booking = bookingRepo.save(booking);
        return mapToTutorBookingResponse(booking);
    }

    private TutorBookingResponse mapToTutorBookingResponse(Booking b) {
        String currentStatus = b.getSessionTime().plusMinutes(b.getDurationInMinutes())
                .isBefore(LocalDateTime.now()) ? "COMPLETED" : "UPCOMING";

        return new TutorBookingResponse(
                b.getId(),
                b.getLearner().getId(),
                b.getLearner().getFirstName() + " " + b.getLearner().getLastName(),
                b.getLearner().getEmail(),
                b.getLearner().getPhone(),
                b.getLearner().getProfilePicUrl(),
                b.getSubject().getName(),
                b.getBookingTopic(),
                b.getSessionTime(),
                b.getDurationInMinutes(),
                b.getTutorFinalPrice(),
                b.getLectureMode(),
                currentStatus
        );
    }

    @Transactional
    public void deleteInquiry(Long inquiryId, String username)
    {
        StudentInquiry inquiry = inquiryRepo.findById(inquiryId)
                .orElseThrow(() -> new InquiryNotFoundException("Inquiry not found"));
        if (!inquiry.getStudent().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: You cannot delete an inquiry you did not create.");
        }
        if (inquiry.getStatus() == InquiryStatus.SELECTION_IN_PROGRESS) {
            throw new IllegalStateException("Cannot delete an inquiry while a tutor selection is in progress.");
        }
        tutorBidRepo.deleteByInquiryId(inquiryId);
        inquiryRepo.delete(inquiry);
    }

    public TutorFeedResponse getInquiryById(Long id) {
        StudentInquiry inquiry = inquiryRepo.findById(id)
                .orElseThrow(() -> new InquiryNotFoundException("Inquiry not found with ID: " + id));
        if (inquiry.getStatus() != InquiryStatus.OPEN) {
            throw new IllegalStateException("This inquiry is no longer available in the marketplace.");
        }
        return new TutorFeedResponse(
                inquiry.getId(),
                inquiry.getStudent().getFirstName(),
                inquiry.getSubject().getName(),
                inquiry.getTopic(),
                inquiry.getPreferredTime(),
                inquiry.getDurationInMinutes(),
                inquiry.getStudentProposedPrice(),
                calculateRecommendedPrice(inquiry),
                inquiry.getMode(),
                inquiry.getCreatedAt(),
                inquiry.isInstant()
        );
    }

    @Transactional
    public void updateBidPrice(Long bidId, Double newPrice, String username) {
        TutorBid bid = tutorBidRepo.findById(bidId)
                .orElseThrow(() -> new BidNotFoundException("Bid not found"));
        if (!bid.getTutor().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: This is not your bid.");
        }
        if (bid.getInquiry().getStatus() != InquiryStatus.OPEN) {
            throw new IllegalStateException("Cannot update bid for an inquiry that is no longer open.");
        }
        bid.setBidPrice(newPrice);
        tutorBidRepo.save(bid);
    }

    @Transactional
    public void withdrawBid(Long bidId, String username) {
        TutorBid bid = tutorBidRepo.findById(bidId)
                .orElseThrow(() -> new BidNotFoundException("Bid not found"));
        if (!bid.getTutor().getUsername().equals(username)) {
            throw new IllegalStateException("Access Denied: This is not your bid.");
        }
        if (bid.isSelected() || bid.getInquiry().getStatus() != InquiryStatus.OPEN) {
            throw new IllegalStateException("Cannot withdraw bid once selection process has started.");
        }
        tutorBidRepo.delete(bid);
    }

    public List<InquirySummaryResponse> getMyInquiries(String username) {
        User student = userRepository.findByUsername(username);
        return inquiryRepo.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(inq -> new InquirySummaryResponse(
                        inq.getId(),
                        inq.getSubject().getName(),
                        inq.getTopic(),
                        inq.getStatus(),inq.getPreferredTime(),inq.getDurationInMinutes(),
                        inq.getStudentProposedPrice(),
                        inq.isInstant(),
                        inq.getMode(),
                        inq.getCreatedAt(),
                        tutorBidRepo.findByInquiryId(inq.getId()).size()
                )).toList();
    }

    public List<StudentBookingResponse> getStudentBookings(String username) {
        User student = userRepository.findByUsername(username);
        return bookingRepo.findByLearnerIdOrderBySessionTimeAsc(student.getId()).stream()
                .map(b -> {
                    String currentStatus = b.getSessionTime().plusMinutes(b.getDurationInMinutes())
                            .isBefore(LocalDateTime.now())
                            ? "COMPLETED" : "UPCOMING";

                    return new StudentBookingResponse(
                            b.getId(),
                            b.getTutor().getId(),
                            b.getTutor().getFirstName() + " " + b.getTutor().getLastName(),
                            b.getTutor().getEmail(),
                            b.getTutor().getPhone(),
                            b.getTutor().getProfilePicUrl(),
                            b.getSubject().getName(),
                            b.getBookingTopic(),
                            b.getSessionTime(),
                            b.getDurationInMinutes(),
                            b.getTutorFinalPrice(),
                            b.getLectureMode(),
                            currentStatus
                    );
                }).toList();
    }

    public List<TutorBookingResponse> getTutorBookings(String username) {
        User tutor = userRepository.findByUsername(username);
        if (tutor == null)
            throw new TutorNotFoundException("Tutor not found");

        return bookingRepo.findByTutorIdOrderBySessionTimeAsc(tutor.getId()).stream()
                .map(b -> {
                    String currentStatus = b.getSessionTime().plusMinutes(b.getDurationInMinutes())
                            .isBefore(LocalDateTime.now())
                            ? "COMPLETED" : "UPCOMING";

                    return new TutorBookingResponse(
                            b.getId(),
                            b.getLearner().getId(),
                            b.getLearner().getFirstName() + " " + b.getLearner().getLastName(),
                            b.getLearner().getEmail(),
                            b.getLearner().getPhone(),
                            b.getLearner().getProfilePicUrl(),
                            b.getSubject().getName(),
                            b.getBookingTopic(),
                            b.getSessionTime(),
                            b.getDurationInMinutes(),
                            b.getTutorFinalPrice(),
                            b.getLectureMode(),
                            currentStatus
                    );
                }).toList();
    }

    public List<TutorBidHistoryResponse> getMyBidHistory(String username) {
        User tutor = userRepository.findByUsername(username);
        if (tutor == null)
            throw new TutorNotFoundException("Tutor not found");
        return tutorBidRepo.findByTutorIdOrderByCreatedAtDesc(tutor.getId()).stream()
                .map(bid -> new TutorBidHistoryResponse(
                        bid.getId(),
                        bid.getInquiry().getId(),
                        bid.getInquiry().getTopic(),
                        bid.getInquiry().getSubject().getName(),
                        bid.getInquiry().getStudentProposedPrice(),
                        bid.getBidPrice(),
                        bid.getInquiry().getStatus().name(),
                        bid.isSelected(),
                        bid.getCreatedAt()
                )).toList();
    }

    private void validateUserSchedule(Long userId, LocalDateTime startTime, Integer duration) {
        boolean hasBookingConflict = bookingRepo.hasAnyConflict(userId, startTime, duration);
        if (hasBookingConflict) {
            throw new IllegalStateException("Scheduling Conflict: You already have a confirmed booking at this time.");
        }
        List<TutorBid> pendingSelections = tutorBidRepo.findByTutorIdAndIsSelectedTrue(userId);
        for (TutorBid bid : pendingSelections) {
            LocalDateTime bidStart = bid.getInquiry().getPreferredTime();
            int bidDuration = bid.getInquiry().getDurationInMinutes();

            if (startTime.isBefore(bidStart.plusMinutes(bidDuration)) &&
                    startTime.plusMinutes(duration).isAfter(bidStart)) {
                throw new IllegalStateException("Conflict: You are currently selected for another session at this time and awaiting payment.");
            }
        }
        if (inquiryRepo.hasPendingInquiryAsLearner(userId, startTime, duration)) {
            throw new IllegalStateException("Conflict: You have an active request to learn a subject at this time. Delete that inquiry before bidding to teach.");
        }
    }

}