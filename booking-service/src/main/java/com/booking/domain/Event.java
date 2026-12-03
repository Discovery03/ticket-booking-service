package com.booking.domain;

import jakarta.persistence.*;

// One row of the `events` table.
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Postgres picks the id (BIGSERIAL)
    private Long id;

    private String name;

    // Hibernate creates the object with this empty constructor, then fills the fields from the row.
    protected Event() {}

    public Long getId() { return id; }
    public String getName() { return name; }
}
