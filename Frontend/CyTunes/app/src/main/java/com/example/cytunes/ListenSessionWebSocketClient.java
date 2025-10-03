package com.example.cytunes;

import android.media.MediaPlayer;

import okhttp3.*;
import org.json.JSONObject;

public class ListenSessionWebSocketClient {
    private OkHttpClient client;
    private WebSocket webSocket;
    private MediaPlayer mediaPlayer;
    private String roomId;

    public ListenSessionWebSocketClient(MediaPlayer mediaPlayer, String roomId) {
        this.client = new OkHttpClient();
        this.mediaPlayer = mediaPlayer;
        this.roomId = roomId;

        Request request = new Request.Builder().url("ws://coms-3090-011.class.las.iastate.edu:8080/ws/listen/" + roomId).build();
        this.webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                joinRoom();
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                handleMessage(text);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                t.printStackTrace();
            }
        });
    }

    private void joinRoom() {
        JSONObject joinMessage = new JSONObject();
        try {
            joinMessage.put("type", "join");
            joinMessage.put("roomId", roomId);
            webSocket.send(joinMessage.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleMessage(String message) {
        try {
            JSONObject data = new JSONObject(message);
            String action = data.getString("action");

            switch (action) {
                case "play":
                    mediaPlayer.start();
                    break;
                case "pause":
                    mediaPlayer.pause();
                    break;
                case "seek":
                    int position = data.getInt("position");
                    mediaPlayer.seekTo(position);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendPlayEvent() {
        JSONObject playMessage = new JSONObject();
        try {
            playMessage.put("action", "play");
            webSocket.send(playMessage.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendPauseEvent() {
        JSONObject pauseMessage = new JSONObject();
        try{
            pauseMessage.put("action", "pause");
            webSocket.send(pauseMessage.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendSeekEvent(int position) {
        JSONObject seekMessage = new JSONObject();
        try {
            seekMessage.put("action", "seek");
            seekMessage.put("position", position);
            webSocket.send(seekMessage.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
