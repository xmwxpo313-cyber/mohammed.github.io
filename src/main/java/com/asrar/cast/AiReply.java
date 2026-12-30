package com.asrar.cast;
public record AiReply(String say, Action action) {
    public enum Action { NONE, FOLLOW, STOP, LOOK }
    public AiReply {
        if (say == null || say.isBlank()) say = "خل نفكر بالموضوع شوي.";
        say = say.replace('\n', ' ').replace('\r', ' ').trim();
        if (say.length() > 240) say = say.substring(0, 237) + "...";
        if (action == null) action = Action.NONE;
    }
}
