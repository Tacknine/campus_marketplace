CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    category_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

CREATE TABLE stock_movements (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    type VARCHAR(20) NOT NULL, -- 'IN', 'OUT'
    reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Seed basic campus marketplace categories
INSERT INTO categories (name, description) VALUES ('Snacks & Sweets', 'Biscuits, sweets, chocolates, chips, etc.');
INSERT INTO categories (name, description) VALUES ('Drinks', 'Soda, water, energy drinks, juices, etc.');
INSERT INTO categories (name, description) VALUES ('Clothing & Shoes', 'Hoodies, t-shirts, sneakers, slippers, etc.');
INSERT INTO categories (name, description) VALUES ('Stationery & Books', 'Notebooks, pens, markers, textbooks, etc.');
INSERT INTO categories (name, description) VALUES ('Electronics', 'Earphones, chargers, powerbanks, phone cases, etc.');
