package com.fitflow.attendance.controller;

import com.fitflow.attendance.dto.AttendanceRequest;
import com.fitflow.attendance.dto.AttendanceResponse;
import com.fitflow.attendance.service.AttendanceService;
import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance Management", description = "Record and manage member attendance and check-out times")

public class AttendanceController {

    private final AttendanceService attendanceService;

    @Operation(summary = "Record check-in")
    
    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(
            @Valid @RequestBody AttendanceRequest request
    ) {
        AttendanceResponse attendance = attendanceService.createAttendance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Check-in recorded successfully", attendance));
    }

    @Operation(summary = "Get attendance records")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<AttendanceResponse>>> getAllAttendance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance records retrieved successfully",
                        attendanceService.getAllAttendance(page, size, sortBy, direction, memberId))
        );
    }

    @Operation(summary = "Get attendance by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> getAttendanceById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance record retrieved successfully",
                        attendanceService.getAttendanceById(id))
        );
    }

    @Operation(summary = "Get attendance by member")
    
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<PaginationResponse<AttendanceResponse>>> getAttendanceByMemberId(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member attendance retrieved successfully",
                        attendanceService.getAttendanceByMemberId(memberId, page, size, sortBy, direction))
        );
    }

    @Operation(summary = "Update attendance")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance record updated successfully",
                        attendanceService.updateAttendance(id, request))
        );
    }

    @Operation(summary = "Record check-out")
    
    @PatchMapping("/{id}/check-out")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut(
            @PathVariable Long id,
            @RequestParam LocalDateTime checkOut
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Check-out recorded successfully",
                        attendanceService.checkOut(id, checkOut))
        );
    }

    @Operation(summary = "Delete attendance record")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> deleteAttendance(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance record deleted successfully",
                        attendanceService.deleteAttendance(id))
        );
    }
}
