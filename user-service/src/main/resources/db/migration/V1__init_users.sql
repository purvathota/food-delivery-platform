CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    street VARCHAR(255),
    city VARCHAR(255),
    state VARCHAR(255),
    zip_code VARCHAR(255),
    country VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE food_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    vegetarian BOOLEAN DEFAULT FALSE,
    vegan BOOLEAN DEFAULT FALSE,
    gluten_free BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE favorite_cuisines (
    preference_id BIGINT NOT NULL,
    cuisine VARCHAR(255),
    FOREIGN KEY (preference_id) REFERENCES food_preferences(id)
);

CREATE TABLE dietary_restrictions (
    preference_id BIGINT NOT NULL,
    restriction VARCHAR(255),
    FOREIGN KEY (preference_id) REFERENCES food_preferences(id)
);

CREATE TABLE allergies (
    preference_id BIGINT NOT NULL,
    allergy VARCHAR(255),
    FOREIGN KEY (preference_id) REFERENCES food_preferences(id)
);
