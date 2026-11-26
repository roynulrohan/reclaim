ALTER TABLE inquiries ADD COLUMN candidate_item_id BIGINT REFERENCES found_items (id);
