package com.ium.api.user;

import com.ium.api.history.ViewingHistory;
import com.ium.api.history.ViewingHistoryRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserController {
    private final UserRepository users;
    private final ViewingHistoryRepository viewingHistory;

    public UserController(UserRepository users, ViewingHistoryRepository viewingHistory) {
        this.users = users;
        this.viewingHistory = viewingHistory;
    }

    @GetMapping
    UserAccount me(@RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId) {
        return users.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
    }

    @GetMapping("/viewing-history")
    List<ViewingHistory> history(@RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId) {
        return viewingHistory.findByUserAccountIdOrderByViewedAtDesc(userId);
    }
}
