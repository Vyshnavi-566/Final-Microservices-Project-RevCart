package com.revtickets.booking.controller;

import com.revtickets.booking.client.UserServiceClient;
import com.revtickets.booking.model.Booking;
import com.revtickets.booking.service.BookingService;
import com.revtickets.booking.service.EmailService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @Mock
    private EmailService emailService;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private BookingController bookingController;

    private Booking testBooking;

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
    }

    @Test
    public void testGetAllBookings() {
        List<Booking> bookings = Arrays.asList(testBooking);
        when(bookingService.getAllBookings()).thenReturn(bookings);

        ResponseEntity<List<Booking>> response = bookingController.getAllBookings();

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        verify(bookingService).getAllBookings();
    }

    @Test
    public void testCreateBooking() {
        Map<String, Object> userMap = createUserMap();
        Map<String, Object> showMap = createShowMap();
        Map<String, Object> eventMap = createEventMap();
        Map<String, Object> venueMap = createVenueMap();

        when(bookingService.createBooking(any(Booking.class))).thenReturn(testBooking);
        when(userServiceClient.getUserById(1L)).thenReturn(userMap);
        when(restTemplate.getForObject(contains("shows"), eq(Map.class))).thenReturn(showMap);
        when(restTemplate.getForObject(contains("events"), eq(Map.class))).thenReturn(eventMap);
        when(restTemplate.getForObject(contains("venues"), eq(Map.class))).thenReturn(venueMap);

        ResponseEntity<Booking> response = bookingController.createBooking(testBooking);

        assertEquals(response.getStatusCodeValue(), 200);
        assertNotNull(response.getBody());
        verify(bookingService).createBooking(testBooking);
    }

    @Test
    public void testGetBookingById() {
        when(bookingService.getBookingById(1L)).thenReturn(testBooking);

        ResponseEntity<Booking> response = bookingController.getBookingById(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().getId(), testBooking.getId());
        verify(bookingService).getBookingById(1L);
    }

    @Test
    public void testGetBookingDetails() {
        Map<String, Object> showMap = createShowMap();
        Map<String, Object> eventMap = createEventMap();
        Map<String, Object> venueMap = createVenueMap();

        when(bookingService.getBookingById(1L)).thenReturn(testBooking);
        when(restTemplate.getForObject(contains("shows"), eq(Map.class))).thenReturn(showMap);
        when(restTemplate.getForObject(contains("events"), eq(Map.class))).thenReturn(eventMap);
        when(restTemplate.getForObject(contains("venues"), eq(Map.class))).thenReturn(venueMap);

        ResponseEntity<Map<String, Object>> response = bookingController.getBookingDetails(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        Map<String, Object> details = response.getBody();
        assertNotNull(details);
        assertEquals(details.get("bookingId"), 1L);
        assertEquals(details.get("movieName"), "Test Movie");
        verify(bookingService).getBookingById(1L);
    }

    @Test
    public void testGetBookingsByUserId() {
        List<Booking> bookings = Arrays.asList(testBooking);
        when(bookingService.getBookingsByUserId(1L)).thenReturn(bookings);

        ResponseEntity<List<Booking>> response = bookingController.getBookingsByUserId(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        verify(bookingService).getBookingsByUserId(1L);
    }

    @Test
    public void testConfirmBooking() {
        testBooking.setStatus(Booking.BookingStatus.CONFIRMED);
        testBooking.setPaymentId("PAY123");
        when(bookingService.confirmBooking(1L, "PAY123")).thenReturn(testBooking);

        ResponseEntity<Booking> response = bookingController.confirmBooking(1L, "PAY123");

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().getStatus(), Booking.BookingStatus.CONFIRMED);
        verify(bookingService).confirmBooking(1L, "PAY123");
    }

    @Test
    public void testCancelBooking() {
        Map<String, Object> userMap = createUserMap();
        Map<String, Object> showMap = createShowMap();
        Map<String, Object> eventMap = createEventMap();
        Map<String, Object> venueMap = createVenueMap();

        when(bookingService.getBookingById(1L)).thenReturn(testBooking);
        when(userServiceClient.getUserById(1L)).thenReturn(userMap);
        when(restTemplate.getForObject(contains("shows"), eq(Map.class))).thenReturn(showMap);
        when(restTemplate.getForObject(contains("events"), eq(Map.class))).thenReturn(eventMap);
        when(restTemplate.getForObject(contains("venues"), eq(Map.class))).thenReturn(venueMap);

        ResponseEntity<Void> response = bookingController.cancelBooking(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(bookingService).cancelBooking(1L);
    }

    @Test
    public void testDeleteBooking() {
        doNothing().when(bookingService).deleteBooking(1L);

        ResponseEntity<Void> response = bookingController.deleteBooking(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(bookingService).deleteBooking(1L);
    }

    private Map<String, Object> createUserMap() {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1L);
        user.put("email", "test@example.com");
        user.put("name", "Test User");
        return user;
    }

    private Map<String, Object> createShowMap() {
        Map<String, Object> show = new HashMap<>();
        show.put("id", 1L);
        show.put("eventId", 1L);
        show.put("venueId", 1L);
        show.put("showTime", "2024-01-01T18:00:00");
        return show;
    }

    private Map<String, Object> createEventMap() {
        Map<String, Object> event = new HashMap<>();
        event.put("id", 1L);
        event.put("title", "Test Movie");
        event.put("language", "English");
        event.put("genreOrType", "Action");
        event.put("posterUrl", "test.jpg");
        event.put("rating", "PG-13");
        return event;
    }

    private Map<String, Object> createVenueMap() {
        Map<String, Object> venue = new HashMap<>();
        venue.put("id", 1L);
        venue.put("name", "Test Cinema");
        venue.put("address", "123 Test St");
        venue.put("city", "Test City");
        return venue;
    }
}