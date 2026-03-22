-- =========================================================
-- FIXED SEED DATA FOR ML & TESTING
-- =========================================================

-- 1. SHIPPING METHODS
INSERT INTO shipping_methods (id, name, code, description, carrier, type, base_rate, per_item_rate, per_weight_rate, min_delivery_days, max_delivery_days, free_shipping_threshold, is_active, tracking_available, insurance_available, signature_required, sort_order, max_height, max_length, max_weight, max_width, created_at, updated_at)
VALUES
(1, 'Standard Shipping', 'STANDARD', 'Delivery in 5-7 business days', 'USPS', 'STANDARD', 5.99, 1.00, 0.50, 5, 7, 50.00, true, true, false, false, 1, 100, 100, 30, 100, NOW(), NOW()),
(2, 'Express Shipping', 'EXPRESS', 'Delivery in 2-3 business days', 'FedEx', 'EXPRESS', 12.99, 2.00, 1.00, 2, 3, 100.00, true, true, true, false, 2, 100, 100, 50, 100, NOW(), NOW()),
(3, 'Overnight Shipping', 'OVERNIGHT', 'Next business day delivery', 'UPS', 'OVERNIGHT', 24.99, 3.00, 2.00, 1, 1, 200.00, true, true, true, true, 3, 100, 100, 50, 100, NOW(), NOW()),
(4, 'Free Shipping', 'FREE', 'Free shipping on qualifying orders', 'USPS', 'STANDARD', 0.00, 0.00, 0.00, 7, 14, 0.00, true, true, false, false, 0, 100, 100, 30, 100, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- 2. ORDER ITEMS
DO $$
DECLARE
    ord RECORD;
    prod RECORD;
    item_count INTEGER;
    i INTEGER;
    item_price NUMERIC;
    item_qty INTEGER;
    ord_time TIMESTAMP;
BEGIN
    FOR ord IN SELECT o.id, o.total_amount, o.user_id, o.created_at as order_date 
               FROM orders o 
               WHERE o.id NOT IN (SELECT DISTINCT order_id FROM order_items) LOOP
        item_count := 1 + floor(random() * 4)::int;
        ord_time := ord.order_date;
        FOR i IN 1..item_count LOOP
            SELECT p.id, p.name, p.price
            INTO prod
            FROM products p
            WHERE p.status = 'ACTIVE' AND p.is_deleted = false
            ORDER BY random()
            LIMIT 1;
            
            IF prod.id IS NOT NULL THEN
                item_qty := 1 + floor(random() * 3)::int;
                item_price := prod.price;
                
                INSERT INTO order_items (id, created_at, is_deleted, is_reviewed, price, quantity, product_name, product_sku, subtotal, order_id, product_id)
                VALUES (
                    gen_random_uuid(), 
                    ord_time, false, false,
                    item_price, item_qty,
                    prod.name, 'SKU-' || substr(prod.id::text, 1, 8),
                    item_price * item_qty,
                    ord.id, prod.id
                );
            END IF;
        END LOOP;
    END LOOP;
END $$;

-- 3. CARTS AND CART ITEMS
DO $$
DECLARE
    usr RECORD;
    prod RECORD;
    v_cart_id UUID;
    item_count INTEGER;
    i INTEGER;
BEGIN
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' ORDER BY random() LIMIT 30 LOOP
        SELECT id INTO v_cart_id FROM carts WHERE user_id = usr.id AND is_deleted = false LIMIT 1;
        IF v_cart_id IS NULL THEN
            v_cart_id := gen_random_uuid();
            INSERT INTO carts (id, created_at, is_deleted, updated_at, version, total_items, total_amount, discount_amount, user_id)
            VALUES (v_cart_id, NOW(), false, NOW(), 0, 0, 0, 0, usr.id);
        END IF;
        
        item_count := 1 + floor(random() * 5)::int;
        FOR i IN 1..item_count LOOP
            SELECT p.id, p.price INTO prod FROM products p WHERE p.status = 'ACTIVE' AND p.is_deleted = false ORDER BY random() LIMIT 1;
            IF prod.id IS NOT NULL THEN
                INSERT INTO cart_items (id, created_at, is_deleted, updated_at, version, price, quantity, selected, cart_id, product_id)
                VALUES (gen_random_uuid(), NOW(), false, NOW(), 0, prod.price, 1 + floor(random() * 3)::int, true, v_cart_id, prod.id);
            END IF;
        END LOOP;
        
        UPDATE carts SET 
            total_items = (SELECT COALESCE(SUM(ci.quantity), 0) FROM cart_items ci WHERE ci.cart_id = v_cart_id AND ci.is_deleted = false),
            total_amount = (SELECT COALESCE(SUM(ci.price * ci.quantity), 0) FROM cart_items ci WHERE ci.cart_id = v_cart_id AND ci.is_deleted = false),
            updated_at = NOW()
        WHERE id = v_cart_id;
    END LOOP;
END $$;

-- 4. Update product statistics
UPDATE products p SET
    total_sold = COALESCE((SELECT SUM(oi.quantity) FROM order_items oi WHERE oi.product_id = p.id), p.total_sold),
    total_reviews = COALESCE((SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id), p.total_reviews),
    average_rating = COALESCE((SELECT AVG(r.rating)::numeric(3,2) FROM reviews r WHERE r.product_id = p.id AND r.is_approved = true), p.average_rating),
    view_count = GREATEST(p.view_count, COALESCE((SELECT SUM(rv.view_count) FROM recently_viewed rv WHERE rv.product_id = p.id), 0)),
    updated_at = NOW()
WHERE status = 'ACTIVE';

-- 5. Verify results
SELECT 'order_items' as entity, count(*) as cnt FROM order_items
UNION ALL SELECT 'payments', count(*) FROM payments
UNION ALL SELECT 'recently_viewed', count(*) FROM recently_viewed
UNION ALL SELECT 'wishlists', count(*) FROM wishlists
UNION ALL SELECT 'carts', count(*) FROM carts
UNION ALL SELECT 'cart_items', count(*) FROM cart_items
UNION ALL SELECT 'product_variants', count(*) FROM product_variants
UNION ALL SELECT 'shipping_methods', count(*) FROM shipping_methods
ORDER BY entity;
