package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.GetDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.SaveDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.SaveDailyCheckInUseCase.SaveDailyCheckInCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/check-ins/{date}")
@Tag(name = "Daily check-ins")
public class CheckInController {

    private final GetDailyCheckInUseCase getDailyCheckIn;
    private final SaveDailyCheckInUseCase saveDailyCheckIn;

    public CheckInController(GetDailyCheckInUseCase getDailyCheckIn, SaveDailyCheckInUseCase saveDailyCheckIn) {
        this.getDailyCheckIn = getDailyCheckIn;
        this.saveDailyCheckIn = saveDailyCheckIn;
    }

    @GetMapping
    @Operation(summary = "Read a day's check-in", description = "A day without a check-in returns empty fields")
    @ApiResponse(responseCode = "200", description = "Day's check-in")
    @ApiResponse(responseCode = "400", description = "Invalid date")
    public CheckInResponse get(
            @Parameter(description = "Day, format YYYY-MM-DD", example = "2026-12-12")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return CheckInResponse.from(getDailyCheckIn.get(date));
    }

    // PUT: the day's document is replaced, so replaying the request gives the same result
    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Save a day's check-in", description = "Replaces the existing check-in")
    @ApiResponse(responseCode = "204", description = "Check-in saved")
    @ApiResponse(responseCode = "400", description = "Invalid date, missing field or text too long")
    public void save(
            @Parameter(description = "Day, format YYYY-MM-DD", example = "2026-12-12")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody SaveCheckInRequest request) {
        saveDailyCheckIn.save(new SaveDailyCheckInCommand(
                date,
                request.gratitude(),
                request.affirmation(),
                request.breakfast(),
                request.lunch(),
                request.dinner(),
                request.snacks()));
    }
}
