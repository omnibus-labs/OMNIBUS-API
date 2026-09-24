-- LSH
ALTER TABLE omnibus.relation
    ADD COLUMN dismissed TINYINT(1) NOT NULL DEFAULT 0;
