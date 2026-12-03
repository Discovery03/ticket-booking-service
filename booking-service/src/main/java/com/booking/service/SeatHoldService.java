package com.booking.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

// Seat holds in Redis: "seat A1 is reserved for alice for 5 minutes while she pays".
//
// One Redis key per held seat:    hold:<eventId>:<seat>  =  <userId>
// The key has an expiry, so Redis deletes it by itself after 5 minutes. A user who
// closes the tab doesn't block the seat forever.
@Service
public class SeatHoldService {

    public static final Duration HOLD_TIME = Duration.ofMinutes(5);

    private final StringRedisTemplate redis;

    public SeatHoldService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    // Redis:  SET hold:1:A1 alice NX EX 300
    // NX = only set it if the key does NOT exist yet. Redis does the check and the set as
    // one step, so if two users try at once, only one of them gets the hold.
    // Returns true if this user holds the seat now (new hold, or they already had it).
    public boolean hold(long eventId, String seat, String userId) {
        Boolean created = redis.opsForValue().setIfAbsent(key(eventId, seat), userId, HOLD_TIME);
        if (Boolean.TRUE.equals(created)) {
            return true;
        }
        return userId.equals(holder(eventId, seat));
    }

    // Redis:  GET hold:1:A1      -> the user holding the seat, or null if nobody does
    public String holder(long eventId, String seat) {
        return redis.opsForValue().get(key(eventId, seat));
    }

    // Redis:  DEL hold:1:A1
    public void release(long eventId, String seat) {
        redis.delete(key(eventId, seat));
    }

    private String key(long eventId, String seat) {
        return "hold:" + eventId + ":" + seat;
    }
}
