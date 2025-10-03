package coms309.people;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class AttendeeController {

    HashMap<String, Event> eventList = new HashMap<>();
    HashMap<String, Attendee> attendeeList = new HashMap<>();
    // HashMap<String, Attendee> attendeeList = new  HashMap<>();

    // Returns all attendees
    @GetMapping("attendee/list")
    public HashMap<String, List<Attendee>> listAllAttendees() {
        HashMap<String, List<Attendee>> allAttendees = new HashMap<>();
        for (String eventName : eventList.keySet()) {
            allAttendees.put(eventName, eventList.get(eventName).getAttendees());
        }
        return allAttendees;
    }

    // Update a attendees personal information
    @PutMapping("/attendee/{firstName}")
    public Attendee updateAttendee(@PathVariable String firstName, @RequestBody Attendee updatedAttendee) {
        for (String eventName : eventList.keySet()) {
            List<Attendee> attendees = eventList.get(eventName).getAttendees();

            // Iterate over all attendees of this event
            for (Attendee attendee : attendees) {
                if (attendee.getFirstName().equals(firstName)) {
                    // Update the attendee's information
                    attendee.setFirstName(updatedAttendee.getFirstName());
                    attendee.setLastName(updatedAttendee.getLastName());
                    attendee.setRole(updatedAttendee.getRole());
                    attendee.setEmail(updatedAttendee.getEmail());

                    // Return the updated attendee
                    return attendee;
                }
            }
        }
        return null;
    }

    // Delete attendee
    public ResponseEntity<HashMap<String, Attendee>> deleteAttendee(@PathVariable String email) {
        Attendee attendee = findAttendeeByEmail(email);
        attendeeList.remove(email);
        return ResponseEntity.ok(attendeeList); // Return updated list

    }

    // Find attendee by email
    private Attendee findAttendeeByEmail(String email) {
        return attendeeList.values()
                .stream()
                .filter(attendee -> email.equals(attendee.getEmail()))
                .findFirst()
                .orElse(null);
    }
}
    /*
    {
    "firstName": "Peter",
    "lastName": "Griffin",
    "role": "attendee",
    "email": "pGriff@gmail.com"
    }
     */

