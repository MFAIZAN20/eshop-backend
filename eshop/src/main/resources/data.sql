-- Demo seed data (idempotent; guarded by EXISTS checks)

-- Users
INSERT INTO users (email, password, name, roles, created_at)
SELECT 'demo@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Demo User', 'ROLE_USER', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo@example.com');

INSERT INTO users (email, password, name, roles, created_at)
SELECT 'owner@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Owner User', 'ROLE_STORE_OWNER', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'owner@example.com');

INSERT INTO users (email, password, name, roles, created_at)
SELECT 'customer@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Customer User', 'ROLE_USER', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'customer@example.com');

INSERT INTO users (email, password, name, roles, created_at)
SELECT 'driver@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Driver User', 'ROLE_DRIVER', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'driver@example.com');

SELECT setval(pg_get_serial_sequence('users','id'), GREATEST((SELECT MAX(id) FROM users),1), true);

-- Stores (use owner@example.com as owner)
INSERT INTO stores (name, description, owner_id, category, address, latitude, longitude, phone, email, image_url, rating, is_active)
SELECT 'Downtown Market', 'All-day essentials and fresh picks.', u.id, 'Groceries', '123 Demo Street', 31.5204, 74.3587, '111-222-3333', 'contact@downtown.market', 'https://picsum.photos/300?1', 4.6, true
FROM users u
WHERE u.email = 'owner@example.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.name = 'Downtown Market');

INSERT INTO stores (name, description, owner_id, category, address, latitude, longitude, phone, email, image_url, rating, is_active)
SELECT 'City Bites', 'Quick eats, coffee, and snacks.', u.id, 'Food & Beverage', '45 City Plaza', 31.5100, 74.3400, '222-333-4444', 'hello@citybites.com', 'https://picsum.photos/300?2', 4.3, true
FROM users u
WHERE u.email = 'owner@example.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.name = 'City Bites');

SELECT setval(pg_get_serial_sequence('stores','id'), GREATEST((SELECT MAX(id) FROM stores),1), true);

-- Products for each store
INSERT INTO products (name, description, price, image_url, category, stock_quantity, store_id, is_active)
SELECT 'Apples', 'Fresh, crisp apples.', 2.99, 'https://picsum.photos/200?apple', 'Fruit', 80, s.id, true
FROM stores s WHERE s.name = 'Downtown Market'
AND NOT EXISTS (SELECT 1 FROM products p WHERE p.name = 'Apples' AND p.store_id = s.id);

INSERT INTO products (name, description, price, image_url, category, stock_quantity, store_id, is_active)
SELECT 'Bananas', 'Sweet ripe bananas.', 1.49, 'https://picsum.photos/200?banana', 'Fruit', 120, s.id, true
FROM stores s WHERE s.name = 'Downtown Market'
AND NOT EXISTS (SELECT 1 FROM products p WHERE p.name = 'Bananas' AND p.store_id = s.id);

INSERT INTO products (name, description, price, image_url, category, stock_quantity, store_id, is_active)
SELECT 'Cold Brew Coffee', 'Smooth cold brew, 300ml bottle.', 3.99, 'https://picsum.photos/200?coffee', 'Beverages', 60, s.id, true
FROM stores s WHERE s.name = 'City Bites'
AND NOT EXISTS (SELECT 1 FROM products p WHERE p.name = 'Cold Brew Coffee' AND p.store_id = s.id);

INSERT INTO products (name, description, price, image_url, category, stock_quantity, store_id, is_active)
SELECT 'Granola Bar', 'Almond & honey energy bar.', 1.99, 'https://picsum.photos/200?bar', 'Snacks', 150, s.id, true
FROM stores s WHERE s.name = 'City Bites'
AND NOT EXISTS (SELECT 1 FROM products p WHERE p.name = 'Granola Bar' AND p.store_id = s.id);

SELECT setval(pg_get_serial_sequence('products','id'), GREATEST((SELECT MAX(id) FROM products),1), true);

-- Sample order for customer@example.com at Downtown Market
DO $$
DECLARE
    customerId BIGINT;
    storeId BIGINT;
    product1 BIGINT;
    product2 BIGINT;
BEGIN
    SELECT id INTO customerId FROM users WHERE email = 'customer@example.com';
    SELECT id INTO storeId FROM stores WHERE name = 'Downtown Market';
    SELECT id INTO product1 FROM products WHERE name = 'Apples' AND store_id = storeId;
    SELECT id INTO product2 FROM products WHERE name = 'Bananas' AND store_id = storeId;

    IF customerId IS NOT NULL AND storeId IS NOT NULL THEN
        INSERT INTO orders (customer_id, store_id, driver_id, total_amount, status, delivery_address)
        SELECT customerId, storeId, NULL, 12.45, 'OUT_FOR_DELIVERY', '123 Demo Street'
        WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = customerId AND o.store_id = storeId);

        PERFORM setval(pg_get_serial_sequence('orders','id'), GREATEST((SELECT MAX(id) FROM orders),1), true);

        IF EXISTS (SELECT 1 FROM orders WHERE customer_id = customerId AND store_id = storeId) THEN
            INSERT INTO order_items (order_id, product_id, quantity, price)
            SELECT o.id, product1, 2, 2.99 FROM orders o
            WHERE o.customer_id = customerId AND o.store_id = storeId
              AND NOT EXISTS (SELECT 1 FROM order_items oi WHERE oi.order_id = o.id AND oi.product_id = product1);

            INSERT INTO order_items (order_id, product_id, quantity, price)
            SELECT o.id, product2, 3, 1.49 FROM orders o
            WHERE o.customer_id = customerId AND o.store_id = storeId
              AND NOT EXISTS (SELECT 1 FROM order_items oi WHERE oi.order_id = o.id AND oi.product_id = product2);
        END IF;
    END IF;
END $$;

SELECT setval(pg_get_serial_sequence('order_items','id'), GREATEST((SELECT MAX(id) FROM order_items),1), true);
