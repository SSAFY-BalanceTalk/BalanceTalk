-- Existing databases only. Preserve the foreign key and all previously selected topics.
ALTER TABLE rooms MODIFY COLUMN selected_topic_id BIGINT NULL;
