INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic',     '2024-01-15', NULL, 10000.00),
    (2, 'basic',     '2025-01-10', NULL,  2500.50),
    (3, 'student',   '2024-06-01', NULL,  5000.00),
    (4, 'student',   '2023-11-01', NULL,  8000.00),
    (5, 'premium',   '2024-12-01', NULL, 20000.00),
    (6, 'premium',   '2024-12-25', NULL, 15000.00),
    (7, 'corporate', '2024-01-01', NULL, 50000.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 1,  500.00, '2024-06-01'),
    (2, 1,  250.00, '2024-09-15'),
    (3, 4, 1000.00, '2024-03-01');

SELECT setval(pg_get_serial_sequence('"timeDeposits"', 'id'), (SELECT MAX("id") FROM "timeDeposits"));
SELECT setval(pg_get_serial_sequence('"withdrawals"', 'id'), (SELECT MAX("id") FROM "withdrawals"));
