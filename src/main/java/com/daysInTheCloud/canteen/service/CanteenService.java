package com.daysInTheCloud.canteen.service;

import com.daysInTheCloud.canteen.dto.CanteenDTO;
import com.daysInTheCloud.canteen.dto.CanteenSlotDTO;
import com.daysInTheCloud.canteen.dto.CanteenStatusDTO;
import com.daysInTheCloud.canteen.dto.WorkingHourDTO;
import com.daysInTheCloud.canteen.model.Canteen;
import com.daysInTheCloud.canteen.model.WorkingHour;
import com.daysInTheCloud.canteen.repository.CanteenRepository;
import com.daysInTheCloud.canteen.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CanteenService {
    private final CanteenRepository canteenRepository;
    private final ReservationRepository reservationRepository;

    public CanteenDTO createCanteen(CanteenDTO dto) {
        Canteen canteen = Canteen.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .capacity(dto.getCapacity())
                .workingHours(dto.getWorkingHours().stream().map(wh ->
                        WorkingHour.builder()
                                .meal(wh.getMeal())
                                .fromTime(LocalTime.parse(wh.getFrom()))
                                .toTime(LocalTime.parse(wh.getTo()))
                                .build()
                ).collect(Collectors.toList()))
                .build();

        Canteen saved = canteenRepository.save(canteen);
        return mapToDTO(saved);
    }

    public List<CanteenDTO> getAllCanteens() {
        return canteenRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public CanteenDTO getCanteenById(Long id) {
        Canteen canteen = canteenRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Canteen not found with id: " + id));
        return mapToDTO(canteen);
    }

    public CanteenDTO updateCanteen(Long id, CanteenDTO dto) {
        Canteen canteen = canteenRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Canteen not found with id: " + id));

        if (dto.getName() != null) {
            canteen.setName(dto.getName());
        }
        if (dto.getLocation() != null) {
            canteen.setLocation(dto.getLocation());
        }
        if (dto.getCapacity() != null) {
            canteen.setCapacity(dto.getCapacity());
        }
        if (dto.getWorkingHours() != null && !dto.getWorkingHours().isEmpty()) {
            List<WorkingHour> updatedHours = dto.getWorkingHours().stream().map(wh ->
                    WorkingHour.builder()
                            .meal(wh.getMeal())
                            .fromTime(LocalTime.parse(wh.getFrom()))
                            .toTime(LocalTime.parse(wh.getTo()))
                            .build()
            ).collect(Collectors.toList());
            canteen.setWorkingHours(updatedHours);
        }

        Canteen saved = canteenRepository.save(canteen);
        return mapToDTO(saved);
    }

    public void deleteCanteen(Long id) {
        if (!canteenRepository.existsById(id)) {
            throw new NoSuchElementException("Canteen not found with id: " + id);
        }
        canteenRepository.deleteById(id);
    }

    public List<CanteenStatusDTO> getCanteensStatus(LocalDate startDate, LocalDate endDate,
                                                    LocalTime startTime, LocalTime endTime, int duration) {
        List<Canteen> canteens = canteenRepository.findAll();
        List<CanteenStatusDTO> result = new ArrayList<>();

        for (Canteen canteen : canteens) {
            List<CanteenSlotDTO> slots = calculateSlots(canteen, startDate, endDate, startTime, endTime, duration);
            result.add(CanteenStatusDTO.builder()
                    .canteenId(canteen.getId())
                    .slots(slots)
                    .build());
        }

        return result;
    }

    public CanteenStatusDTO getCanteenStatus(Long canteenId, LocalDate startDate, LocalDate endDate,
                                             LocalTime startTime, LocalTime endTime, int duration) {
        if (duration != 30 && duration != 60) {
            throw new IllegalArgumentException("Reservation duration must be 30 or 60 minutes");
        }

        Canteen canteen = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new NoSuchElementException("Canteen not found with id: " + canteenId));

        List<CanteenSlotDTO> slots = calculateSlots(canteen, startDate, endDate, startTime, endTime, duration);

        return CanteenStatusDTO.builder()
                .canteenId(canteen.getId())
                .slots(slots)
                .build();
    }

    private List<CanteenSlotDTO> calculateSlots(Canteen canteen, LocalDate startDate, LocalDate endDate,
                                                LocalTime startTime, LocalTime endTime, int duration) {
        List<CanteenSlotDTO> slots = new ArrayList<>();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            for (WorkingHour wh : canteen.getWorkingHours()) {
                LocalTime slotTime = wh.getFromTime().isAfter(startTime) ? wh.getFromTime() : startTime;
                LocalTime slotEnd = wh.getToTime().isBefore(endTime) ? wh.getToTime() : endTime;

                while (!slotTime.plusMinutes(duration).isAfter(slotEnd)) {
                    int remaining = canteen.getCapacity() - reservationRepository.countReservations(canteen.getId(), date, slotTime, duration);
                    slots.add(CanteenSlotDTO.builder()
                            .date(date)
                            .meal(wh.getMeal().name().toLowerCase())
                            .startTime(slotTime)
                            .remainingCapacity(Math.max(remaining, 0))
                            .build());
                    slotTime = slotTime.plusMinutes(duration);
                }
            }
        }

        return slots;
    }

    private CanteenDTO mapToDTO(Canteen canteen) {
        return CanteenDTO.builder()
                .id(canteen.getId())
                .name(canteen.getName())
                .location(canteen.getLocation())
                .capacity(canteen.getCapacity())
                .workingHours(canteen.getWorkingHours().stream().map(wh ->
                        WorkingHourDTO.builder()
                                .meal(wh.getMeal())
                                .from(wh.getFromTime().toString())
                                .to(wh.getToTime().toString())
                                .build()
                ).collect(Collectors.toList()))
                .build();
    }
}
