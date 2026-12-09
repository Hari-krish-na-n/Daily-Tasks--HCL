# Day 21 — `EXPLAIN` Query Plan & Verification Screenshots

**Execution Status:** **NOT RUN** locally (MySQL Server / `mysql` CLI / `docker` are not installed on this workstation).

No screenshots were fabricated or placeholder PNGs generated. When you execute Day 21 locally against **MySQL 8.0+ (`InnoDB`)**, capture terminal or MySQL Workbench result grids here for trainer review:

1. `explain-before.png` — Output of `explain-before.sql` (`SHOW INDEX` + `EXPLAIN` before index creation)
2. `explain-after.png` — Output of `explain-after.sql` (`EXPLAIN` after `idx_auctions_status_endtime` and `idx_bids_auction_amount` are added)
3. `constraints-test-output.png` — Valid insert + expected rejection errors (`1062`, `1048`, `1452`, `3819`) from `mysql -u root -p -f < constraints.sql`
4. `auction-summary-view.png` — Output of `SELECT * FROM auction_summary_view;` and read-only check from `views.sql`
5. `cascade-tests-output.png` — Output of `cascade-tests.sql` demonstrating `CASCADE`, `SET NULL`, and `RESTRICT` (`ERROR 1451`)
