-- Enforce unique restaurant names at the database level for Restaurant Management.
ALTER TABLE restaurants
    ADD CONSTRAINT uk_restaurant_name UNIQUE (name);
