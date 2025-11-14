package com.jc.service.serviceImpl;

import com.jc.service.TokenBlockList;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class TokenBlockListImpl implements TokenBlockList {

    private Set<String> blacklist = new HashSet<>();
    @Override
    public void addToBlacklist(String token) {
    blacklist.add(token);
    }

    @Override
    public boolean isBlacklisted(String token) {
        return blacklist.contains(token);
    }

    // Optionally, you can add a method to remove tokens from the blacklist if needed
    public void removeTokenFromBlacklist(String token) {
        blacklist.remove(token);
    }

    // Clear the blacklist (for testing or other scenarios)
    public void clearBlacklist() {
        blacklist.clear();
    }
}
