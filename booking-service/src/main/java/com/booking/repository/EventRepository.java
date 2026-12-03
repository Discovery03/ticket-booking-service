package com.booking.repository;

import com.booking.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring writes the class for this interface at startup: findAll(), findById(), save(), ...
public interface EventRepository extends JpaRepository<Event, Long> {
}
