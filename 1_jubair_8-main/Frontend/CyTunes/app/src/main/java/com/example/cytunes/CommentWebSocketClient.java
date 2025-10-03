package com.example.cytunes;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import android.os.Handler;

/**
 * Class that manages the websocket details of comments
 * @author Allison
 */
public class CommentWebSocketClient extends WebSocketClient {

    /**
     * Handler that helps manage the threads
     */
    private Handler handler;

    /**
     * MusicPlayerActivity instance that helps connect the websocket actions and Comment class
     */
    private MusicPlayerActivity musicPlayerActivity;

    /**
     * Websocket constructor
     * @param serverUri the websocket "url"
     * @param handler
     * @param musicPlayerActivity
     */
    public CommentWebSocketClient(URI serverUri, Handler handler, MusicPlayerActivity musicPlayerActivity) {
        super(serverUri);
        this.handler = handler;
        this.musicPlayerActivity = musicPlayerActivity;
    }

    /**
     * What to do when the websocket connects: print a successful message
     * @param handshakedata The handshake of the websocket instance
     */
    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("Connected to WebSocket server");
    }

    /**
     * What to do when a message is sent through the websocket: print
     * a sucessful message, create a Comment from the message, add the
     * Comment into MusicPlayerActivity.
     * @param message The UTF-8 decoded message that was received.
     */
    @Override
    public void onMessage(String message) {
        // Handle incoming messages from the server
        System.out.println("Received message: " + message);

        Comment newComment = parseMessageToComment(message);
        handler.post(new Runnable() {
            @Override
            public void run(){
                if(musicPlayerActivity != null){
                    musicPlayerActivity.addCommentToChat(newComment);
                }
            }
        });
    }

    /**
     * Parses the text message into a complete Comment object.
     * @param message a String representation of what the user typed directly
     * @return a new Comment
     */
    private Comment parseMessageToComment(String message){
        // You can parse the message if it's JSON or display it in the app
        try {
            JSONObject jsonObject = new JSONObject(message);
            String commentText = jsonObject.getString("commentText");
            String username = jsonObject.getString("username");
            String emoji = jsonObject.optString("emoji", "");
            String timestamp = jsonObject.optString("timestamp", "");
            return new Comment(commentText, username, emoji, timestamp);
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * What to do when the websocket closes: print a message
     * @param code
     *            The codes can be looked up here: {@link CloseFrame}
     * @param reason
     *            Additional information string
     * @param remote
     *            Returns whether or not the closing of the connection was initiated by the remote host.
     */
    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("Disconnected from WebSocket server: " + reason);
    }

    /**
     * What to do when the websocket encounters an error: print why
     * @param ex The exception causing this error
     */
    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }
}
