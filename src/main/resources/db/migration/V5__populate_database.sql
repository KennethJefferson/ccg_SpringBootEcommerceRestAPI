-- V5: Populate Database with Seed Data
-- Lesson 100 - Populating the Database:
-- "Our production database is currently empty. We do not have any products and categories.
-- So in this lesson, we are going to use ChatGPT to generate some sample data."
--
-- Adds initial categories and sample products for development/testing
-- This migration runs when the application starts and Flyway detects a new version

-- Insert Categories
-- Lesson 100: "First we need to give ChatGPT the schema of our database so it
-- knows how to generate the right SQL statements."
INSERT INTO categories (name, description, image_url) VALUES
('Electronics', 'Electronic devices and gadgets including phones, laptops, and accessories', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400'),
('Clothing', 'Fashion apparel for men, women, and children', 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=400'),
('Books', 'Physical and digital books across all genres', 'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=400'),
('Home & Garden', 'Home decor, furniture, and gardening supplies', 'https://images.unsplash.com/photo-1484101403633-562f891dc89a?w=400'),
('Sports & Outdoors', 'Sports equipment and outdoor gear', 'https://images.unsplash.com/photo-1461896836934-28f0bdf76bd2?w=400');

-- Insert Products for Electronics Category (category_id = 1)
-- Lesson 100: "Here is the script for creating different products."
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, is_active) VALUES
('Wireless Bluetooth Headphones', 'Premium noise-canceling wireless headphones with 30-hour battery life', 149.99, 50, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400', 1, TRUE),
('Smartphone Stand', 'Adjustable aluminum smartphone and tablet stand', 29.99, 100, 'https://images.unsplash.com/photo-1586105251261-72a756497a11?w=400', 1, TRUE),
('USB-C Hub', '7-in-1 USB-C hub with HDMI, USB 3.0, and SD card reader', 49.99, 75, 'https://images.unsplash.com/photo-1625723044792-44de16ccb4e9?w=400', 1, TRUE),
('Mechanical Keyboard', 'RGB mechanical gaming keyboard with Cherry MX switches', 129.99, 40, 'https://images.unsplash.com/photo-1511467687858-23d96c32e4ae?w=400', 1, TRUE),
('Wireless Mouse', 'Ergonomic wireless mouse with precision tracking', 39.99, 80, 'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400', 1, TRUE);

-- Insert Products for Clothing Category (category_id = 2)
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, is_active) VALUES
('Classic Cotton T-Shirt', 'Comfortable 100% cotton t-shirt available in multiple colors', 24.99, 200, 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400', 2, TRUE),
('Denim Jeans', 'Classic fit denim jeans with stretch comfort', 59.99, 120, 'https://images.unsplash.com/photo-1542272454315-4c01d7abdf4a?w=400', 2, TRUE),
('Hoodie Sweatshirt', 'Cozy fleece-lined hoodie with kangaroo pocket', 44.99, 90, 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=400', 2, TRUE),
('Running Sneakers', 'Lightweight running shoes with cushioned sole', 89.99, 60, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400', 2, TRUE);

-- Insert Products for Books Category (category_id = 3)
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, is_active) VALUES
('The Art of Programming', 'Comprehensive guide to software development best practices', 34.99, 150, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400', 3, TRUE),
('Spring Boot in Action', 'Hands-on guide to building applications with Spring Boot', 44.99, 100, 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400', 3, TRUE),
('Clean Code', 'A handbook of agile software craftsmanship', 39.99, 120, 'https://images.unsplash.com/photo-1589998059171-988d887df646?w=400', 3, TRUE);

-- Insert Products for Home & Garden Category (category_id = 4)
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, is_active) VALUES
('Ceramic Plant Pot Set', 'Set of 3 modern ceramic plant pots with drainage', 34.99, 70, 'https://images.unsplash.com/photo-1485955900006-10f4d324d411?w=400', 4, TRUE),
('LED Desk Lamp', 'Adjustable LED desk lamp with multiple brightness levels', 54.99, 55, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400', 4, TRUE),
('Throw Blanket', 'Soft knitted throw blanket for couch or bed', 39.99, 85, 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400', 4, TRUE);

-- Insert Products for Sports & Outdoors Category (category_id = 5)
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id, is_active) VALUES
('Yoga Mat', 'Non-slip exercise yoga mat with carrying strap', 29.99, 100, 'https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400', 5, TRUE),
('Water Bottle', 'Insulated stainless steel water bottle - 32oz', 24.99, 150, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400', 5, TRUE),
('Dumbbell Set', 'Adjustable dumbbell set with stand - 5-25 lbs', 149.99, 30, 'https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=400', 5, TRUE),
('Camping Tent', '4-person waterproof camping tent with easy setup', 199.99, 25, 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400', 5, TRUE);

-- Insert a test admin user (password: admin123 - BCrypt hashed)
INSERT INTO users (email, password, role, first_name, last_name) VALUES
('admin@store.com', '\$2a\$10\$N.zmdr9k7uOCQb.l5Q6/r.Z6O1Z6e9qKEuCGC5VHrEO8cGW.YO9Oe', 'ADMIN', 'Admin', 'User');

-- Insert a test regular user (password: user123 - BCrypt hashed)
INSERT INTO users (email, password, role, first_name, last_name) VALUES
('user@store.com', '\$2a\$10\$EqKcp1WFKs2i8KLXq.EP4ON/B5mHzd4PFR7qQvH8CJG0C1I5q7vVS', 'USER', 'Test', 'User');

-- Insert profile for test user
INSERT INTO profiles (user_id, phone_number, bio) VALUES
(2, '555-123-4567', 'Just a regular shopper looking for great deals!');

-- Insert address for test user
INSERT INTO addresses (user_id, street, city, state, zip_code, country, is_default, address_type) VALUES
(2, '123 Main Street', 'San Francisco', 'CA', '94102', 'USA', TRUE, 'BOTH');
