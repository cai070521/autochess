package com.autochess.autochessclient.model;

public record AuthSession(String token, String playerId, String displayName) {
}