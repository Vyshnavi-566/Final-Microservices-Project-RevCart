package com.revtickets.booking.service;

import com.revtickets.booking.client.UserServiceClient;
import com.revtickets.booking.model.Booking;
import com.revtickets.booking.model.Seat;
import com.revtickets.booking.repository.BookingRepository;
import com.revtickets.booking.repository.SeatRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private BookingService bookingService;

    private Booking testBooking;
    private Seat testSeat;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testBooking = new Booking();
        testBooking.setId(1L);
        testBooking.setUserId(1L);
        testBooking.setShowId(1L);
        testBooking.setNumberOfSeats(2);
        testBooking.setSeatNumbers("A1,A2");
        testBooking.setTotalAmount(200.0);
        testBooking.setStatus(Booking.BookingStatus.PENDING);
        testBooking.setBookingDate(LocalDateTime.now());

        testSeat = new Seat();
        testSeat.setId(1L);
        testSeat.setSeatNumber("A1");
        testSeat.setShowId(1L);
        testSeat.setIsBooked(false);
        testSeat.setStatus("AVAILABLE");
    }

    @Test
    public void testGetAllBookings() {
        List<Booking> bookings = Arrays.asList(testBooking);
        when(bookingRepository.findAll()).thenReturn(bookings);

        List<Booking> result = bookingService.getAllBookings();

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getId(), testBooking.getId());
        verify(bookingRepository).findAll();
    }


    @Test
    public void testGetBookingById() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));

        Booking result = bookingService.getBookingById(1L);

        assertNotNull(result);
        assertEquals(result.getId(), testBooking.getId());
        verify(bookingRepository).findById(1L);
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testGetBookingByIdNotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        bookingService.getBookingById(1L);
    }

    @Test
    public void testGetBookingsByUserId() {
        List<Booking> bookings = Arrays.asList(testBooking);
        when(bookingRepository.findByUserId(1L)).thenReturn(bookings);

        List<Booking> result = bookingService.getBookingsByUserId(1L);

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getUserId(), Long.valueOf(1L));
        verify(bookingRepository).findByUserId(1L);
    }

    @Test
    public void testConfirmBooking() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        Booking result = bookingService.confirmBooking(1L, "PAY123");

        assertEquals(result.getStatus(), Booking.BookingStatus.CONFIRMED);
        assertEquals(result.getPaymentId(), "PAY123");
        verify(bookingRepository).save(testBooking);
    }

    @Test
    public void testCancelBooking() {
        testSeat.setBookingId(1L);
        testSeat.setIsBooked(true);
        List<Seat> seats = Arrays.asList(testSeat);
        
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(seatRepository.findByShowId(1L)).thenReturn(seats);
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        bookingService.cancelBooking(1L);

        verify(bookingRepository).save(testBooking);
        verify(seatRepository).save(testSeat);
    }

    @Test
    public void testValidateUser() {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", 1L);
        userMap.put("email", "test@example.com");
        
        when(userServiceClient.getUserById(1L)).thenReturn(userMap);

        Map<String, Object> result = bookingService.validateUser(1L);

        assertNotNull(result);
        assertEquals(result.get("id"), 1L);
        verify(userServiceClient).getUserById(1L);
    }

    @Test
    public void testDeleteBooking() {
        doNothing().when(bookingRepository).deleteById(1L);

        bookingService.deleteBooking(1L);

        verify(bookingRepository).deleteById(1L);
    }
}