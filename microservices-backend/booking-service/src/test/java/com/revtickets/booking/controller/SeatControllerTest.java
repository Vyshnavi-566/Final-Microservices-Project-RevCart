package com.revtickets.booking.controller;

import com.revtickets.booking.model.Seat;
import com.revtickets.booking.service.SeatService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class SeatControllerTest {

    @Mock
    private SeatService seatService;

    @InjectMocks
    private SeatController seatController;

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
        when(seatService.getSeatsByShowId(1L)).thenReturn(seats);

        ResponseEntity<List<Seat>> response = seatController.getSeatsByShowId(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        assertEquals(response.getBody().get(0).getShowId(), Long.valueOf(1L));
        verify(seatService).getSeatsByShowId(1L);
    }

    @Test
    public void testGenerateSeats() {
        List<Seat> seats = Arrays.asList(testSeat);
        when(seatService.generateSeats(1L, 10)).thenReturn(seats);

        ResponseEntity<List<Seat>> response = seatController.generateSeats(1L, 10);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        verify(seatService).generateSeats(1L, 10);
    }

    @Test
    public void testRegenerateSeats() {
        List<Seat> seats = Arrays.asList(testSeat);
        when(seatService.generateSeats(1L, 15)).thenReturn(seats);

        ResponseEntity<List<Seat>> response = seatController.regenerateSeats(1L, 15);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        verify(seatService).generateSeats(1L, 15);
    }

    @Test
    public void testGetSeatsByShowIdEmptyList() {
        when(seatService.getSeatsByShowId(1L)).thenReturn(Arrays.asList());

        ResponseEntity<List<Seat>> response = seatController.getSeatsByShowId(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 0);
        verify(seatService).getSeatsByShowId(1L);
    }
}