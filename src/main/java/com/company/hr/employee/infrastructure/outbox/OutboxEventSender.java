package com.company.hr.employee.infrastructure.outbox;

/** Porta de saída para o broker. Lança exceção não verificada se a publicação não for confirmada. */
interface OutboxEventSender {

    void send(String topic, String key, String payload);
}
