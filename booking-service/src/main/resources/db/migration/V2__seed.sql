-- Sample data.

INSERT INTO events (name) VALUES
    ('Coldplay Mumbai'),
    ('Standup Bengaluru');

INSERT INTO seats (event_id, seat_row, seat_number, price) VALUES
    (1, 'A', 1, 5000),
    (1, 'A', 2, 5000),
    (1, 'B', 1, 3000),
    (1, 'B', 2, 3000),
    (2, 'A', 1, 800),
    (2, 'A', 2, 800);
