package com.revtickets.booking.service;

import com.revtickets.booking.model.Seat;
import com.revtickets.booking.repository.SeatRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class SeatServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private SeatService seatService;

    private Seat testSeat;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testSeat = new Seat();
        testSeat.setId(1L);
        testSeat.setShowId(1L);
        testSeat.setSeatNumber("A1");
        testSeat.setSeatType("Regular");
        testSeat.setPrice(150.0);
        testSeat.setIsBooked(false);
        testSeat.setStatus("AVAILABLE");
    }

    @Test
    public void testGetSeatsByShowId() {
        List<Seat> seats = Arrays.asList(testSeat);
        when(seatRepository.findByShowId(1L)).thenReturn(seats);

        List<Seat> result = seatService.getSeatsByShowId(1L);

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getShowId(), Long.valueOf(1L));
        verify(seatRepository).findByShowId(1L);
    }

    @Test
    public void testGenerateSeats() {
        List<Seat> generatedSeats = Arrays.asList(testSeat);
        when(seatRepository.saveAll(anyList())).thenReturn(generatedSeats);

        List<Seat> result = seatService.generateSeats(1L, 10);

        assertNotNull(result);
        assertEquals(result.size(), 1);
        verify(seatRepository).deleteByShowId(1L);
        verify(seatRepository).saveAll(anyList());
    }

    @Test
    public void testGenerateSeatsWithDifferentCategories() {
        when(seatRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Seat> seats = invocation.getArgument(0);
            return seats;
        });

        List<Seat> result = seatService.generateSeats(1L, 50);

        verify(seatRepository).deleteByShowId(1L);
        verify(seatRepository).saveAll(anyList());
    }

    @Test
    public void testGenerateSeatsSmallCount() {
        when(seatRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Seat> seats = invocation.getArgument(0);
            return seats;
        });

        List<Seat> result = seatService.generateSeats(1L, 5);

        verify(seatRepository).deleteByShowId(1L);
        verify(seatRepository).saveAll(anyList());
    }
}