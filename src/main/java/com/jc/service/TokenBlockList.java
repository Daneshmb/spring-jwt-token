package com.jc.service;

public interface TokenBlockList {
    void addToBlacklist(String token);
    boolean isBlacklisted(String token);
    void removeTokenFromBlacklist(String token);
    void clearBlacklist();
}
