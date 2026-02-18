package com.shikshaSwap.Shiksha.Swap.booking.controller;

import com.shikshaSwap.Shiksha.Swap.booking.dto.*;
import com.shikshaSwap.Shiksha.Swap.booking.model.Booking;
import com.shikshaSwap.Shiksha.Swap.booking.service.InquiryService;
import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tutor/marketplace")
public class TutorMarketplaceController {
    @Autowired
    private InquiryService inquiryService;

    @PostMapping("/feed")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<Page<TutorFeedResponse>> getTutorMarketplace(
            @RequestBody(required = false) MarketplaceFilterRequest filters,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        MarketplaceFilterRequest searchFilters = (filters == null)
                ? new MarketplaceFilterRequest(null, null, null, null, null, null, null)
                : filters;
        return ApiResponse.success("Marketplace feed fetched successfully",
                inquiryService.getOpenInquiriesForTutor(searchFilters, page, size));
    }

    @GetMapping("/inquiries/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<TutorFeedResponse> getInquiryDetails(@PathVariable Long id) {
        return ApiResponse.success("Inquiry details fetched successfully",
                inquiryService.getInquiryById(id));
    }

    @PostMapping("/inquiries/{id}/bid")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<TutorBidResponse> placeBid(
            @PathVariable Long id,
            @Valid @RequestBody TutorBidRequest tutorBidRequest, Principal principal) {
        TutorBidResponse bid = inquiryService.placeBid(id, tutorBidRequest, principal.getName());
        return ApiResponse.success("Bid placed successfully. You are now in the student's waiting list.", bid);
    }

    @PatchMapping("/bids/{bidId}/price")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<Void> adjustBidPrice(
            @PathVariable Long bidId,
            @RequestParam Double newPrice,
            Principal principal) {
        inquiryService.updateBidPrice(bidId, newPrice, principal.getName());
        return ApiResponse.success("Bid price updated successfully");
    }

    @DeleteMapping("/bids/{bidId}/withdraw")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<Void> deleteBid(@PathVariable Long bidId, Principal principal) {
        inquiryService.withdrawBid(bidId, principal.getName());
        return ApiResponse.success("Bid withdrawn successfully");
    }

    @PostMapping("/bids/{id}/pay-commission")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<TutorBookingResponse> payPlatformFee(@PathVariable Long id, Principal principal) {
        TutorBookingResponse finalBooking = inquiryService.finalizeBookingAfterPayment(id,principal.getName());
        return ApiResponse.success("Booking Confirmed Successfully",finalBooking);
    }

    @GetMapping("/my-bids")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<List<TutorBidHistoryResponse>> getMyBids(Principal principal) {
        return ApiResponse.success("Bid history fetched successfully",
                inquiryService.getMyBidHistory(principal.getName()));
    }

    @GetMapping("/my-assignments")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<List<TutorBookingResponse>> getMyAssignments(Principal principal) {
        List<TutorBookingResponse> assignments = inquiryService.getTutorBookings(principal.getName());
        return ApiResponse.success("Confirmed assignments fetched successfully", assignments);
    }


}