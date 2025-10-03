package coms309.people;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class EventController {

    HashMap<String, Event> eventList = new  HashMap<>();

    // Create event
    @PostMapping("/event")
    public String createEvent(@RequestBody Event event) {
        eventList.put(event.getEventName(), event);
        return "New Event: " + event.getEventName() + " created!";
    }

    // Return a specific event by name
    @GetMapping("/event/{eventName}")
    public Event getEvent(@PathVariable String eventName) {
        return eventList.get(eventName);
    }

    // List all events
    @GetMapping("/event/list")
    public HashMap<String, Event> getAllEvents() {
        return eventList;
    }

    // Add an attendee to event***
    @PostMapping("/event/{eventName}/add")
    public String addAttendeeToEvent(@PathVariable String eventName, @RequestBody Attendee attendee) {
        Event event = eventList.get(eventName);
        if (event != null) {
            event.getAttendees().add(attendee);
            return "Attendee added to event " + eventName;
        } else {
            return "Event not found!";
        }
    }

    // Return list of attendees at an event
    @GetMapping("/event/{eventName}/list")
    public List<Attendee> getAttendeesOfEvent(@PathVariable String eventName) {
        Event event = eventList.get(eventName);
        if (event != null) {
            return event.getAttendees();
        } else {
            return new ArrayList<>();
        }
    }

    /*
    {
    "eventName": "cyTunes",
    "eventLocation": "San Diego",
    "eventDate": "9/12/2024"
    }
     */
}

