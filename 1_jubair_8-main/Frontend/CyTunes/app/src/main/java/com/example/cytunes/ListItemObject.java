package com.example.cytunes;

/**
 * ListItem for ListAdapter and ArtistList Adapter. Stores data for list items.
 *
 * @author Jordan Rios
 */
public class ListItemObject {
    private String itemName;
    private String songGenre;
    private String itemId;
    private MediaType itemType;
    public enum MediaType {
        SONG,
        ALBUM
    }

    /**
     * Constructor for album list item.
     * @param name
     * The name of the album
     * @param id
     * The albumID
     */
    public ListItemObject(String name, String id) {
        this.itemName = name;
        this.songGenre = "";
        this.itemId = id;
        this.itemType = MediaType.ALBUM;
    }

    /**Constructor for Song List Items
     * @param name
     * The name of the song
     * @param genre
     * The genre of the song
     * @param id
     * The songID
     */
    public ListItemObject(String name, String genre, String id) {
        this.itemName = name;
        this.songGenre = genre;
        this.itemId = id;
        this.itemType = MediaType.SONG;
    }

    /**
     * Getter for item name (song or album)
     * @return
     * Returns name of item
     */
    public String getSongName() {
        return itemName;
    }

    /**
     * Getter for song genre
     * @return
     * Returns song genre
     */
    public String getSongGenre() {
        return songGenre;
    }

    /**
     * Getter for the item's ID (song or album)
     * @return
     * Returns itemID
     */
    public String getItemId() {
        return itemId;
    }

    /**
     * Getter for item's type (song or album)
     * @return
     * Returns itemType
     */
    public MediaType getItemType() {
        return itemType;
    }
}
