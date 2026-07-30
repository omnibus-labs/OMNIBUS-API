ALTER TABLE omnibus.relation
    MODIFY COLUMN status ENUM ('ACCEPTED', 'PENDING', 'REJECTED', 'EXPIRED')
        COLLATE utf8mb4_unicode_ci NOT NULL,
    MODIFY COLUMN relation_name VARCHAR(20)
        COLLATE utf8mb4_unicode_ci NOT NULL;
