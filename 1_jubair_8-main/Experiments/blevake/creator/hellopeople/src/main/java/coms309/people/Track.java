package coms309.people;


/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */

public class Track {

    private String trackName;

    private String genre;

    private String assignment;

    private String artist;

    private String imageURL;

    private static final String DEFAULT_IMAGE_URL = "https://example.com/filler-image.jpg";

    public Track(String trackName, String genre, String assignment, String artist, String imageURL) {
        this.trackName = trackName;
        this.genre = genre;
        this.assignment = assignment;
        this.artist = artist;
        this.imageURL = (imageURL == null || imageURL.isEmpty()) ? DEFAULT_IMAGE_URL : imageURL;
    }

    public String getTrackName() {
        return trackName;
    }

    public void setTrackName(String trackName) {
        this.trackName = trackName;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getAssignment() {
        return assignment;
    }

    public void setAssignment(String assignment) {
        this.assignment = assignment;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }


    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = (imageURL == null || imageURL.isEmpty()) ? DEFAULT_IMAGE_URL : imageURL;
    }


    @Override
    public String toString() {
        return trackName + " "
               + artist + " "
               + assignment + " "
                + genre + " "
                + imageURL;
    }
}


/*
 *
 *  private String firstName;
 *
 *     private String lastName;
 *
 *     private String address;
 *
 *     private String telephone;
 *
 *     public Person(){
 *
 *     }
 *
 *     public Person(String firstName, String lastName, String address, String telephone){
 *         this.firstName = firstName;
 *         this.lastName = lastName;
 *         this.address = address;
 *         this.telephone = telephone;
 *     }
 *
 *     public String getFirstName() {
 *         return this.firstName;
 *     }
 *
 *     public void setFirstName(String firstName) {
 *         this.firstName = firstName;
 *     }
 *
 *     public String getLastName() {
 *         return this.lastName;
 *     }
 *
 *     public void setLastName(String lastName) {
 *         this.lastName = lastName;
 *     }
 *
 *     public String getAddress() {
 *         return this.address;
 *     }
 *
 *     public void setAddress(String address) {
 *         this.address = address;
 *     }
 *
 *     public String getTelephone() {
 *         return this.telephone;
 *     }
 *
 *     public void setTelephone(String telephone) {
 *         this.telephone = telephone;
 *     }
 *
 *     @Override
 *     public String toString() {
 *         return firstName + " "
 *                + lastName + " "
 *                + address + " "
 *                + telephone;
 *     }
 *
 */