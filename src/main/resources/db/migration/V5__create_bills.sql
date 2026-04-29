CREATE TABLE bills (
    id             BIGSERIAL     PRIMARY KEY,
    appointment_id BIGINT        NOT NULL UNIQUE,
    patient_id     BIGINT        NOT NULL,
    amount         NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
    tax            NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_amount   NUMERIC(10,2) NOT NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                   CHECK (status IN ('PENDING','PAID','CANCELLED')),
    payment_method VARCHAR(30)   CHECK (payment_method IN ('CASH','CARD','UPI')),
    paid_at        TIMESTAMPTZ,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_bills_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bills_patient
        FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE RESTRICT
);

CREATE INDEX idx_bills_appointment_id ON bills(appointment_id);
CREATE INDEX idx_bills_status         ON bills(status);