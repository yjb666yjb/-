package org.example.talkingplace.model;

import java.io.Serializable;

public class Message implements Serializable {
    private long timestamp;
    private String username;
    private String nickname;
    private String content;

    public Message() {}

    public Message(long timestamp, String username, String nickname, String content) {
        this.timestamp = timestamp;
        this.username = username;
        this.nickname = nickname;
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"timestamp\":").append(timestamp);
        sb.append(",\"username\":\"").append(escapeJson(username)).append("\"");
        sb.append(",\"nickname\":\"").append(escapeJson(nickname)).append("\"");
        sb.append(",\"content\":\"").append(escapeJson(content)).append("\"}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
