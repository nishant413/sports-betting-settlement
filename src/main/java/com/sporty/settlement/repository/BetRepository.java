package com.sporty.settlement.repository;

import com.sporty.settlement.model.Bet;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class BetRepository {
    private final Map<String, Bet> store = new HashMap<>();

    public void save(Bet bet) {
        store.put(bet.getBetId(), bet);
    }

    public List<Bet> findByEventId(String eventId) {
        List<Bet> result = new ArrayList<>();
        for (Bet bet : store.values()) {
            if (bet.getEventId().equals(eventId)) {
                result.add(bet);
            }
        }
        return result;
    }

    public Optional<Bet> findById(String betId) {
        return Optional.ofNullable(store.get(betId));
    }
}
