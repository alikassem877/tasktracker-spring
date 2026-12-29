ALTER TABLE tasks
ADD CONSTRAINT tasks_priority_check
CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH'));