-- =========================================================
-- COMPREHENSIVE SEED DATA FOR ML RECOMMENDATIONS & TESTING
-- =========================================================

-- 1. SHIPPING METHODS
INSERT INTO shipping_methods (id, name, code, description, carrier, type, base_rate, per_item_rate, per_weight_rate, min_delivery_days, max_delivery_days, free_shipping_threshold, is_active, tracking_available, insurance_available, signature_required, sort_order, created_at, updated_at)
VALUES
(1, 'Standard Shipping', 'STANDARD', 'Delivery in 5-7 business days', 'USPS', 'STANDARD', 5.99, 1.00, 0.50, 5, 7, 50.00, true, true, false, false, 1, NOW(), NOW()),
(2, 'Express Shipping', 'EXPRESS', 'Delivery in 2-3 business days', 'FedEx', 'EXPRESS', 12.99, 2.00, 1.00, 2, 3, 100.00, true, true, true, false, 2, NOW(), NOW()),
(3, 'Overnight Shipping', 'OVERNIGHT', 'Next business day delivery', 'UPS', 'OVERNIGHT', 24.99, 3.00, 2.00, 1, 1, 200.00, true, true, true, true, 3, NOW(), NOW()),
(4, 'Free Shipping', 'FREE', 'Free shipping on qualifying orders', 'USPS', 'STANDARD', 0.00, 0.00, 0.00, 7, 14, 0.00, true, true, false, false, 0, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- 2. ORDER ITEMS - Link existing orders to products
-- Generate order_items for all existing orders
DO $$
DECLARE
    ord RECORD;
    prod RECORD;
    item_count INTEGER;
    i INTEGER;
    item_price NUMERIC;
    item_qty INTEGER;
BEGIN
    FOR ord IN SELECT id, total_amount, user_id FROM orders WHERE id NOT IN (SELECT DISTINCT order_id FROM order_items) LOOP
        -- Each order gets 1-4 items
        item_count := 1 + floor(random() * 4)::int;
        FOR i IN 1..item_count LOOP
            -- Pick a random product
            SELECT id, name, price, 
                   COALESCE((SELECT url FROM product_images pi WHERE pi.product_id = p.id LIMIT 1), '/images/placeholder.png') as img
            INTO prod
            FROM products p
            WHERE status = 'ACTIVE' AND is_deleted = false
            ORDER BY random()
            LIMIT 1;
            
            IF prod.id IS NOT NULL THEN
                item_qty := 1 + floor(random() * 3)::int;
                item_price := prod.price;
                
                INSERT INTO order_items (id, created_at, is_deleted, updated_at, version, price, quantity, product_name, product_sku, product_image, subtotal, tax_amount, discount_amount, is_reviewed, order_id, product_id)
                VALUES (
                    gen_random_uuid(), 
                    ord.created_at, false, ord.created_at, 0,
                    item_price, item_qty,
                    prod.name, 'SKU-' || substr(prod.id::text, 1, 8),
                    prod.img,
                    item_price * item_qty,
                    item_price * item_qty * 0.08,
                    0, false,
                    ord.id, prod.id
                )
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;
END $$;

-- Verify
-- SELECT count(*) FROM order_items;

-- 3. PAYMENTS for all orders
DO $$
DECLARE
    ord RECORD;
    pay_method TEXT;
    pay_status TEXT;
    methods TEXT[] := ARRAY['STRIPE', 'COD', 'STRIPE', 'STRIPE', 'COD'];
BEGIN
    FOR ord IN SELECT id, total_amount, payment_method, payment_status, status, created_at 
                FROM orders 
                WHERE id NOT IN (SELECT DISTINCT order_id FROM payments) LOOP
        
        pay_method := methods[1 + floor(random() * array_length(methods, 1))::int];
        
        IF ord.status IN ('DELIVERED', 'COMPLETED') THEN
            pay_status := 'COMPLETED';
        ELSIF ord.status = 'CANCELLED' THEN
            pay_status := 'FAILED';
        ELSE
            pay_status := 'PENDING';
        END IF;
        
        INSERT INTO payments (id, created_at, is_deleted, updated_at, version, amount, currency, method, status, transaction_id, payment_intent_id, paid_at, order_id)
        VALUES (
            gen_random_uuid(),
            ord.created_at, false, ord.created_at, 0,
            ord.total_amount, 'USD',
            pay_method, pay_status,
            'txn_' || substr(md5(random()::text), 1, 24),
            CASE WHEN pay_method = 'STRIPE' THEN 'pi_' || substr(md5(random()::text), 1, 24) ELSE NULL END,
            CASE WHEN pay_status = 'COMPLETED' THEN ord.created_at + interval '5 minutes' ELSE NULL END,
            ord.id
        )
        ON CONFLICT DO NOTHING;
    END LOOP;
END $$;

-- 4. RECENTLY VIEWED - Generate view data for ML
DO $$
DECLARE
    usr RECORD;
    prod RECORD;
    view_count INTEGER;
    i INTEGER;
BEGIN
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' LOOP
        -- Each user views 5-25 products
        view_count := 5 + floor(random() * 21)::int;
        FOR i IN 1..view_count LOOP
            SELECT id INTO prod FROM products WHERE status = 'ACTIVE' AND is_deleted = false ORDER BY random() LIMIT 1;
            
            IF prod.id IS NOT NULL THEN
                INSERT INTO recently_viewed (created_at, last_viewed_at, view_count, view_duration, product_id, user_id)
                VALUES (
                    NOW() - (random() * interval '180 days'),
                    NOW() - (random() * interval '30 days'),
                    1 + floor(random() * 10)::int,
                    floor(random() * 300)::bigint,
                    prod.id, usr.id
                )
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;
END $$;

-- 5. CART ITEMS - Add items to carts for active users
DO $$
DECLARE
    usr RECORD;
    prod RECORD;
    cart_id UUID;
    item_count INTEGER;
    i INTEGER;
BEGIN
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' ORDER BY random() LIMIT 30 LOOP
        -- Create or find cart
        SELECT id INTO cart_id FROM carts WHERE user_id = usr.id AND is_deleted = false LIMIT 1;
        IF cart_id IS NULL THEN
            cart_id := gen_random_uuid();
            INSERT INTO carts (id, created_at, is_deleted, updated_at, version, total_items, total_amount, discount_amount, user_id)
            VALUES (cart_id, NOW(), false, NOW(), 0, 0, 0, 0, usr.id);
        END IF;
        
        -- Add 1-5 items
        item_count := 1 + floor(random() * 5)::int;
        FOR i IN 1..item_count LOOP
            SELECT id, price INTO prod FROM products WHERE status = 'ACTIVE' AND is_deleted = false ORDER BY random() LIMIT 1;
            IF prod.id IS NOT NULL THEN
                INSERT INTO cart_items (id, created_at, is_deleted, updated_at, version, price, quantity, selected, note, cart_id, product_id)
                VALUES (gen_random_uuid(), NOW(), false, NOW(), 0, prod.price, 1 + floor(random() * 3)::int, true, NULL, cart_id, prod.id)
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
        
        -- Update cart totals
        UPDATE carts SET 
            total_items = (SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE cart_id = carts.id AND is_deleted = false),
            total_amount = (SELECT COALESCE(SUM(price * quantity), 0) FROM cart_items WHERE cart_id = carts.id AND is_deleted = false),
            updated_at = NOW()
        WHERE id = cart_id;
    END LOOP;
END $$;

-- 6. ADDITIONAL WISHLISTS for more ML coverage
DO $$
DECLARE
    usr RECORD;
    prod RECORD;
    wish_count INTEGER;
    i INTEGER;
BEGIN
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' LOOP
        wish_count := floor(random() * 8)::int;
        FOR i IN 1..wish_count LOOP
            SELECT id INTO prod FROM products WHERE status = 'ACTIVE' AND is_deleted = false ORDER BY random() LIMIT 1;
            IF prod.id IS NOT NULL THEN
                INSERT INTO wishlists (id, created_at, is_deleted, updated_at, version, product_id, user_id)
                VALUES (gen_random_uuid(), NOW() - (random() * interval '90 days'), false, NOW(), 0, prod.id, usr.id)
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;
END $$;

-- 7. PRODUCT VARIANTS for some products
DO $$
DECLARE
    prod RECORD;
    colors TEXT[] := ARRAY['Black', 'White', 'Silver', 'Gold', 'Blue', 'Red', 'Green'];
    sizes TEXT[] := ARRAY['S', 'M', 'L', 'XL', '64GB', '128GB', '256GB', '512GB'];
    i INTEGER;
    color_idx INTEGER;
    sort INTEGER := 1;
BEGIN
    FOR prod IN SELECT id, price, name FROM products WHERE status = 'ACTIVE' AND is_deleted = false 
                AND id NOT IN (SELECT DISTINCT product_id FROM product_variants) LIMIT 80 LOOP
        -- Add 2-4 variants per product
        FOR i IN 1..2 + floor(random() * 3)::int LOOP
            color_idx := 1 + floor(random() * array_length(colors, 1))::int;
            INSERT INTO product_variants (id, created_at, is_deleted, updated_at, version, name, sku, price, compare_at_price, cost_price, quantity, is_active, sort_order, weight, product_id)
            VALUES (
                gen_random_uuid(), NOW(), false, NOW(), 0,
                colors[color_idx] || ' - ' || sizes[1 + floor(random() * array_length(sizes, 1))::int],
                'VAR-' || substr(md5(random()::text), 1, 10),
                prod.price + (random() * 50 - 25),
                prod.price * 1.2,
                prod.price * 0.6,
                10 + floor(random() * 100)::int,
                true, sort,
                0.2 + random() * 5,
                prod.id
            )
            ON CONFLICT DO NOTHING;
            sort := sort + 1;
        END LOOP;
        sort := 1;
    END LOOP;
END $$;

-- 8. Update product aggregate statistics to reflect actual data
UPDATE products p SET
    total_sold = COALESCE((SELECT SUM(oi.quantity) FROM order_items oi WHERE oi.product_id = p.id), p.total_sold),
    total_reviews = COALESCE((SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id), p.total_reviews),
    average_rating = COALESCE((SELECT AVG(r.rating)::numeric(3,2) FROM reviews r WHERE r.product_id = p.id AND r.is_approved = true), p.average_rating),
    view_count = COALESCE((SELECT SUM(rv.view_count) FROM recently_viewed rv WHERE rv.product_id = p.id), p.view_count),
    updated_at = NOW()
WHERE status = 'ACTIVE';

-- 9. Approve all reviews (needed for ML)
UPDATE reviews SET is_approved = true WHERE is_approved = false;

-- 10. Verify data counts
SELECT 'users' as entity, count(*) as cnt FROM users
UNION ALL SELECT 'products', count(*) FROM products WHERE status = 'ACTIVE'
UNION ALL SELECT 'orders', count(*) FROM orders
UNION ALL SELECT 'order_items', count(*) FROM order_items
UNION ALL SELECT 'payments', count(*) FROM payments
UNION ALL SELECT 'reviews', count(*) FROM reviews WHERE is_approved = true
UNION ALL SELECT 'wishlists', count(*) FROM wishlists
UNION ALL SELECT 'recently_viewed', count(*) FROM recently_viewed
UNION ALL SELECT 'carts', count(*) FROM carts
UNION ALL SELECT 'cart_items', count(*) FROM cart_items
UNION ALL SELECT 'product_variants', count(*) FROM product_variants
UNION ALL SELECT 'shipping_methods', count(*) FROM shipping_methods
ORDER BY entity;
