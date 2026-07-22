CREATE TABLE tasks (
                       id BIGSERIAL PRIMARY KEY,
                       title VARCHAR(100) NOT NULL,
                       status VARCHAR(50) NOT NULL,
                       priority INTEGER NOT NULL,
                       user_id BIGINT,
                       CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);