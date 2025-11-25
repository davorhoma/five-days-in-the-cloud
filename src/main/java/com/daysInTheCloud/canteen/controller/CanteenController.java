package com.daysInTheCloud.canteen.controller;

import com.daysInTheCloud.canteen.dto.CanteenDTO;
import com.daysInTheCloud.canteen.dto.CanteenStatusDTO;
import com.daysInTheCloud.canteen.service.CanteenService;
import com.daysInTheCloud.canteen.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/canteens")
@RequiredArgsConstructor
public class CanteenController {

    private final CanteenService canteenService;
    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<CanteenDTO> createCanteen(
            @RequestHeader("studentId") Long studentId,
            @RequestBody CanteenDTO dto) {

        if (!studentService.isStudentAdmin(studentId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        CanteenDTO created = canteenService.createCanteen(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CanteenDTO>> getAllCanteens() {
        List<CanteenDTO> canteens = canteenService.getAllCanteens();
        return ResponseEntity.ok(canteens);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CanteenDTO> getCanteen(@PathVariable Long id) {
        try {
            CanteenDTO canteen = canteenService.getCanteenById(id);
            return ResponseEntity.ok(canteen);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<CanteenDTO> updateCanteen(
            @RequestHeader("studentId") Long studentId,
            @PathVariable Long id,
            @RequestBody CanteenDTO dto) {

        if (!studentService.isStudentAdmin(studentId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            CanteenDTO updated = canteenService.updateCanteen(id, dto);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCanteen(
            @RequestHeader("studentId") Long studentId,
            @PathVariable Long id) {

        if (!studentService.isStudentAdmin(studentId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            canteenService.deleteCanteen(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/status")
    public ResponseEntity<List<CanteenStatusDTO>> getAllCanteensStatus(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam("startTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam("endTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
            @RequestParam("duration") int duration) {

        List<CanteenStatusDTO> result = canteenService.getCanteensStatus(startDate, endDate, startTime, endTime, duration);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<CanteenStatusDTO> getCanteenStatus(
            @PathVariable Long id,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam("startTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam("endTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
            @RequestParam("duration") int duration) {

        CanteenStatusDTO status = canteenService.getCanteenStatus(id, startDate, endDate, startTime, endTime, duration);
        return ResponseEntity.ok(status);
    }
}
