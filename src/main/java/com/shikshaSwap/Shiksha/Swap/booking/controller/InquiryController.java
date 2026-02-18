package com.shikshaSwap.Shiksha.Swap.booking.controller;

import com.shikshaSwap.Shiksha.Swap.booking.dto.InquiryRequest;
import com.shikshaSwap.Shiksha.Swap.booking.dto.InquirySummaryResponse;
import com.shikshaSwap.Shiksha.Swap.booking.dto.StudentBookingResponse;
import com.shikshaSwap.Shiksha.Swap.booking.dto.StudentWaitingListResponse;
import com.shikshaSwap.Shiksha.Swap.booking.model.StudentInquiry;
import com.shikshaSwap.Shiksha.Swap.booking.model.TutorBid;
import com.shikshaSwap.Shiksha.Swap.booking.service.InquiryService;
import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/student/inquiries")
public class InquiryController {

    @Autowired
    private InquiryService inquiryService;
    @PostMapping("/broadcast")
    public ApiResponse<StudentInquiry> broadcastInquiry(@Valid @RequestBody InquiryRequest dto, Principal principal) {
        StudentInquiry inquiry = inquiryService.createInquiry(dto, principal.getName());
        return ApiResponse.success("Inquiry broadcasted successfully to available tutors", inquiry);
    }

    @GetMapping("/my-requests")
    public ApiResponse<List<InquirySummaryResponse>> getMyInquiries(Principal principal) {
        return ApiResponse.success("Dashboard fetched", inquiryService.getMyInquiries(principal.getName()));
    }

    @GetMapping("/{id}/bids")
    public ApiResponse<List<StudentWaitingListResponse>> viewWaitingList(@PathVariable Long id, Principal principal) {
        List<StudentWaitingListResponse> bids = inquiryService.getBidsForInquiry(id,principal.getName());
        return ApiResponse.success("Waiting list fetched successfully", bids);
    }

    @PostMapping("/bids/{bidId}/accept")
    public ApiResponse<Void> acceptBid(@PathVariable Long bidId, Principal principal) {
        inquiryService.selectTutor(bidId, principal.getName());
        return ApiResponse.success("Teacher selected. The teacher has a limited time to pay the platform fee.");
    }

    @DeleteMapping("/{id}/delete")
    public ApiResponse<Void> deleteInquiry(@PathVariable("id") Long inquiryId, Principal principal)
    {
        inquiryService.deleteInquiry(inquiryId, principal.getName());
        return ApiResponse.success("Deleted the inquiry successfully");
    }

    @GetMapping("/my-bookings")
    public ApiResponse<List<StudentBookingResponse>> getMyBookings(Principal principal) {
        List<StudentBookingResponse> bookings = inquiryService.getStudentBookings(principal.getName());
        return ApiResponse.success("Confirmed bookings fetched successfully", bookings);
    }

}