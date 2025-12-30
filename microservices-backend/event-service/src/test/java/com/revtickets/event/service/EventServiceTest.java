package com.revtickets.event.service;

import com.revtickets.event.model.Event;
import com.revtickets.event.repository.EventRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event testEvent;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setTitle("Test Movie");
        testEvent.setCategory("Action");
        testEvent.setDescription("Test Description");
        testEvent.setCity("Test City");
        testEvent.setPrice(200.0);
        testEvent.setIsActive(true);
    }

    @Test
    public void testGetAllEvents() {
        List<Event> events = Arrays.asList(testEvent);
        when(eventRepository.findByIsActiveTrue()).thenReturn(events);

        List<Event> result = eventService.getAllEvents();

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getTitle(), "Test Movie");
        verify(eventRepository).findByIsActiveTrue();
    }

    @Test
    public void testGetEventsByCategory() {
        List<Event> events = Arrays.asList(testEvent);
        when(eventRepository.findByCategoryAndIsActiveTrue("Action")).thenReturn(events);

        List<Event> result = eventService.getEventsByCategory("Action");

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getCategory(), "Action");
        verify(eventRepository).findByCategoryAndIsActiveTrue("Action");
    }

    @Test
    public void testGetEventById() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));

        Event result = eventService.getEventById(1L);

        assertNotNull(result);
        assertEquals(result.getId(), testEvent.getId());
        assertEquals(result.getTitle(), testEvent.getTitle());
        verify(eventRepository).findById(1L);
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testGetEventByIdNotFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        eventService.getEventById(1L);
    }

    @Test
    public void testCreateEvent() {
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event result = eventService.createEvent(testEvent);

        assertNotNull(result);
        assertEquals(result.getTitle(), testEvent.getTitle());
        verify(eventRepository).save(testEvent);
    }

    @Test
    public void testUpdateEvent() {
        Event updateDetails = new Event();
        updateDetails.setTitle("Updated Movie");
        updateDetails.setCategory("Drama");
        updateDetails.setDescription("Updated Description");
        updateDetails.setCity("Updated City");
        updateDetails.setPrice(250.0);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event result = eventService.updateEvent(1L, updateDetails);

        assertEquals(result.getTitle(), "Updated Movie");
        assertEquals(result.getCategory(), "Drama");
        assertEquals(result.getPrice(), 250.0);
        verify(eventRepository).save(testEvent);
    }

    @Test
    public void testDeleteEvent() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        eventService.deleteEvent(1L);

        assertFalse(testEvent.getIsActive());
        verify(eventRepository).save(testEvent);
    }

    @Test
    public void testGetEventsByCategoryEmptyResult() {
        when(eventRepository.findByCategoryAndIsActiveTrue("NonExistent")).thenReturn(Arrays.asList());

        List<Event> result = eventService.getEventsByCategory("NonExistent");

        assertEquals(result.size(), 0);
        verify(eventRepository).findByCategoryAndIsActiveTrue("NonExistent");
    }
}