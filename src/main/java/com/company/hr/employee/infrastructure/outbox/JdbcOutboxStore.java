package com.company.hr.employee.infrastructure.outbox;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Leitura com {@code FOR UPDATE SKIP LOCKED}: instâncias concorrentes não publicam o mesmo evento. */
@Repository
class JdbcOutboxStore implements OutboxStore {

    private final JdbcTemplate jdbc;

    JdbcOutboxStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PendingOutboxEvent> lockPending(int limit) {
        return jdbc.query("""
                select id, aggregate_type, aggregate_id, event_type, payload::text as payload
                from outbox_event
                where published_at is null
                order by created_at, id
                limit ?
                for update skip locked
                """,
                (rs, row) -> new PendingOutboxEvent(
                        rs.getObject("id", UUID.class),
                        rs.getString("aggregate_type"),
                        rs.getObject("aggregate_id", UUID.class),
                        rs.getString("event_type"),
                        rs.getString("payload")),
                limit);
    }

    @Override
    public void markPublished(UUID id, Instant when) {
        jdbc.update("update outbox_event set published_at = ? where id = ?", Timestamp.from(when), id);
    }
}
