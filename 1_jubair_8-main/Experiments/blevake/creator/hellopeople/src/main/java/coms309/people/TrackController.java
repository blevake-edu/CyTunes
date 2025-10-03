package coms309.people;

import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
@RequestMapping("/track")
public class TrackController {

    HashMap<String, Track> trackList = new HashMap<>();

    // Create track
    @PostMapping("/create")
    public String createTrack(@RequestBody Track track) {
        trackList.put(track.getTrackName(), track);
        return "New track: " + track.getTrackName() + " created!";
    }

    // Remove a track
    @DeleteMapping("/{trackName}")
    public String deleteTrack(@PathVariable String trackName) {
        Track track = trackList.get(trackName);
        trackList.remove(trackName);
        return "Removed track: " + track.getTrackName() + " by " + track.getArtist();
    }

    // Return a specific track by name
    @GetMapping("/{trackName}")
    public Track getTrack(@PathVariable String trackName) {
        return trackList.get(trackName);
    }

    // Return list of all tracks
    @GetMapping("/list")
    public HashMap<String, Track> getAllEvents() {
        return trackList;
    }

    // List all tracks from a specific artist
    @GetMapping("/artist/{artist}")
    public List<Track> getTracksByArtist(@PathVariable String artist) {
        List<Track> result = new ArrayList<>();
        for (Track track : trackList.values()) {
            if (track.getArtist().equalsIgnoreCase(artist)) {
                result.add(track);
            }
        }
        return result;
    }

    // List all tracks by genre
    @GetMapping("/genre/{genre}")
    public List<Track> getTracksByGenre(@PathVariable String genre) {
        List<Track> result = new ArrayList<>();
        for (Track track : trackList.values()) {
            if (track.getGenre().equalsIgnoreCase(genre)) {
                result.add(track);
            }
        }
        return result;
    }

    // List all tracks from a specific assignment (Album/EP/Single)
    @GetMapping("/assignment/{assignment}")
    public List<Track> getTracksByAssignment(@PathVariable String assignment) {
        List<Track> result = new ArrayList<>();
        for (Track track : trackList.values()) {
            if (track.getAssignment().equalsIgnoreCase(assignment)) {
                result.add(track);
            }
        }
        return result;
    }

    // Reassign a tracks name
    @PutMapping("/{trackName}")
    public Track updateTrackName(@PathVariable String trackName, @RequestBody Track t) {
        trackList.replace(trackName, t);
        return trackList.get(trackName);
    }

    // Reassign a track to a new genre
    @PutMapping("/{trackName}/genre/{genre}")
    public Track updateTrackGenre(@PathVariable String trackName, @PathVariable String genre) {
        Track track = trackList.get(trackName);
        track.setGenre(genre);
        return track;
    }

    // Reassign a track to a new artist
    @PutMapping("/{trackName}/artist/{artist}")
    public Track updateTrackArtist(@PathVariable String trackName, @PathVariable String artist) {
        Track track = trackList.get(trackName);
        track.setArtist(artist);
        return track;
    }

    // Reassign a track to a new assignment
    @PutMapping("/{trackName}/assignment/{assignment}")
    public Track updateTrackAssignment(@PathVariable String trackName, @PathVariable String assignment) {
        Track track = trackList.get(trackName);
        track.setAssignment(assignment);
        return track;
    }

    // Reassign an image URL
    @PutMapping("/{trackName}/image")
    public Track updateTrackImage(@PathVariable String trackName, @RequestBody String imageURL) {
        Track existingTrack = trackList.get(trackName);
        existingTrack.setImageURL(imageURL);
        return existingTrack;
    }

    // Assign an image to each track under an assignment
    @PutMapping("/assignment/{assignment}/image")
    public String updateImageForAssignment(@PathVariable String assignment, @RequestBody String imageURL) {
       // List<Track> updatedTracks = new ArrayList<>();

        for (Track track : trackList.values()) {
            if (track.getAssignment().equalsIgnoreCase(assignment)) {
                track.setImageURL(imageURL);
            //    updatedTracks.add(track);
            }
        }

        return "Assigned " + imageURL + " to " + assignment + "!";
    }

    // ---------------------------------------------------
    // Past this point I haven't created test's on Postman


    // List all assignments
    @GetMapping("/assignments")
    public Set<String> getAllAssignments() {
        Set<String> assignments = new HashSet<>();
        for (Track track : trackList.values()) {
            assignments.add(track.getAssignment());
        }
        return assignments;
    }

    // Return number of tracks in an assignment
    @GetMapping("/assignment/{assignment}/count")
    public int countTracksByAssignment(@PathVariable String assignment) {
        int count = 0;
        for (Track track : trackList.values()) {
            if (track.getAssignment().equalsIgnoreCase(assignment)) {
                count++;
            }
        }
        return count;
    }

    // List of tracks sorted alphabetically
    @GetMapping("/sort/name")
    public List<Track> getTracksSortedByName() {
        List<Track> sortedTracks = new ArrayList<>(trackList.values());
        sortedTracks.sort(Comparator.comparing(Track::getTrackName));
        return sortedTracks;
    }


    // Search tracks through a partial name
    @GetMapping("/search/{partialName}")
    public List<Track> searchTracksByName(@PathVariable String partialName) {
        List<Track> result = new ArrayList<>();
        for (Track track : trackList.values()) {
            if (track.getTrackName().toLowerCase().contains(partialName.toLowerCase())) {
                result.add(track);
            }
        }
        return result;
    }

    // Create multiple tracks
    @PostMapping("/create/multiple")
    public String createMultipleTracks(@RequestBody List<Track> tracks) {
        for (Track track : tracks) {
            trackList.put(track.getTrackName(), track);
        }
        return "Created " + tracks.size() + " tracks!";
    }
    // Format:
    /*
    [
    {
        "trackName": "Track 1",
        "genre": "Rock",
        "assignment": "Album",
        "artist": "Artist 1",
        "imageURL": "https://example.com/track1.jpg"
    },
    {
        "trackName": "Track 2",
        "genre": "Pop",
        "assignment": "Single",
        "artist": "Artist 2",
        "imageURL": "https://example.com/track2.jpg"
    },
    {
        "trackName": "Track 3",
        "genre": "Hip-Hop",
        "assignment": "EP",
        "artist": "Artist 3",
        "imageURL": "https://example.com/track3.jpg"
    }
]
     */


}

/*

  // Note that there is only ONE instance of PeopleController in
      // Springboot system.
      HashMap<String, Person> peopleList = new  HashMap<>();
  <p>
      //CRUDL (create/read/update/delete/list)
      // use POST, GET, PUT, DELETE, GET methods for CRUDL
  <p>
      // THIS IS THE LIST OPERATION
      // gets all the people in the list and returns it in JSON format
      // This controller takes no input.
      // Springboot automatically converts the list to JSON format
      // in this case because of @ResponseBody
      // Note: To LIST, we use the GET method
      @GetMapping("/people")
 *     public  HashMap<String,Person> f() {
 *         return peopleList;
 *     }
 * <p>
 *     // THIS IS THE CREATE OPERATION
 *     // springboot automatically converts JSON input into a person object and
 *     // the method below enters it into the list.
 *     // It returns a string message in THIS example.
 *     // in this case because of @ResponseBody
 *     // Note: To CREATE we use POST method
 *     @PostMapping("/people")
 *     public  String createPerson(@RequestBody Person person) {
 *         System.out.println(person);
 *         peopleList.put(person.getFirstName(), person);
 *         return "New person "+ person.getFirstName() + " Saved";
 *     }
 * <p>
 *     // THIS IS THE READ OPERATION
 *     // Springboot gets the PATHVARIABLE from the URL
 *     // We extract the person from the HashMap.
 *     // springboot automatically converts Person to JSON format when we return it
 *     // in this case because of @ResponseBody
 *     // Note: To READ we use GET method
 *     @GetMapping("/people/{firstName}")
 *     public Person getPerson(@PathVariable String firstName) {
 *         Person p = peopleList.get(firstName);
 *         return p;
 *     }
 * <p>
 *     // THIS IS THE UPDATE OPERATION
 *     // We extract the person from the HashMap and modify it.
 *     // Springboot automatically converts the Person to JSON format
 *     // Springboot gets the PATHVARIABLE from the URL
 *     // Here we are returning what we sent to the method
 *     // in this case because of @ResponseBody
 *     // Note: To UPDATE we use PUT method
 *     @PutMapping("/people/{firstName}")
 *     public Person updatePerson(@PathVariable String firstName, @RequestBody Person p) {
 *         peopleList.replace(firstName, p);
 *         return peopleList.get(firstName);
 *     }
 * <p>
 *     // THIS IS THE DELETE OPERATION
 *     // Springboot gets the PATHVARIABLE from the URL
 *     // We return the entire list -- converted to JSON
 *     // in this case because of @ResponseBody
 *     // Note: To DELETE we use delete method
 *
 *     @DeleteMapping("/people/{firstName}")
 *     public HashMap<String, Person> deletePerson(@PathVariable String firstName) {
 *         peopleList.remove(firstName);
 *         return peopleList;
 *     }
 */