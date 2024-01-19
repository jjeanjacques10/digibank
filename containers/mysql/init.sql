CREATE TABLE digibankbd.payment (
    id VARCHAR(255) PRIMARY KEY,
    created_at DATETIME,
    processed_at DATETIME,
    value DECIMAL(10, 2),
    description VARCHAR(255),
    recurrence_final_date DATETIME,
    recurrence_frequency VARCHAR(255),
    destination_pix_key VARCHAR(255),
    destination_type_pix_key VARCHAR(255),
    status VARCHAR(255)
);
