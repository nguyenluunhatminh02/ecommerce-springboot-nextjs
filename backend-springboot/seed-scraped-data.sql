-- =========================================================
-- REALISTIC SEED DATA FROM SHOPEE/TIKI STYLE PRODUCTS
-- Vietnamese E-Commerce Product Catalog
-- =========================================================
-- This script inserts realistic product data mimicking
-- what would be scraped from Shopee.vn and Tiki.vn

-- ─── Helper function ───────────────────────────────────────────────────────
CREATE OR REPLACE FUNCTION get_random_shop_id() RETURNS UUID AS $$
BEGIN
    RETURN (SELECT id FROM shops WHERE is_active = true AND is_deleted = false ORDER BY random() LIMIT 1);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION get_category_id(cat_name TEXT) RETURNS UUID AS $$
BEGIN
    RETURN (SELECT id FROM categories WHERE LOWER(name) = LOWER(cat_name) AND is_deleted = false LIMIT 1);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION get_brand_id(brand_name TEXT) RETURNS UUID AS $$
DECLARE
    v_id UUID;
BEGIN
    SELECT id INTO v_id FROM brands WHERE LOWER(name) = LOWER(brand_name) AND is_deleted = false LIMIT 1;
    IF v_id IS NULL THEN
        INSERT INTO brands (id, created_at, is_deleted, updated_at, version, name, slug, description, is_active, is_featured, sort_order)
        VALUES (gen_random_uuid(), NOW(), false, NOW(), 0, brand_name, LOWER(REPLACE(brand_name, ' ', '-')), brand_name || ' - Premium Brand', true, false, 100)
        ON CONFLICT DO NOTHING
        RETURNING id INTO v_id;
        IF v_id IS NULL THEN
            SELECT id INTO v_id FROM brands WHERE LOWER(name) = LOWER(brand_name) LIMIT 1;
        END IF;
    END IF;
    RETURN v_id;
END;
$$ LANGUAGE plpgsql;

-- ─── Insert Scraped Products ───────────────────────────────────────────────

DO $$
DECLARE
    v_shop_id UUID;
    v_category_id UUID;
    v_brand_id UUID;
    v_product_id UUID;
    v_slug TEXT;
    v_sku TEXT;
    v_now TIMESTAMP := NOW();
BEGIN
    -- ═════════════════ ELECTRONICS - Smartphones ═════════════════
    v_category_id := get_category_id('Smartphones');
    IF v_category_id IS NULL THEN
        v_category_id := get_category_id('Electronics');
    END IF;
    v_shop_id := get_random_shop_id();
    
    -- Samsung Galaxy S24 Ultra
    v_slug := 'samsung-galaxy-s24-ultra-12gb-256gb-shopee-001';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Samsung');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '30 days', false, v_now, 0,
            'Samsung Galaxy S24 Ultra 12GB/256GB - Chính hãng', v_slug, 'SCR-S-S24U256',
            'Samsung Galaxy S24 Ultra với chip Snapdragon 8 Gen 3, camera 200MP, S-Pen tích hợp',
            'Samsung Galaxy S24 Ultra - Flagship đỉnh cao với chip Snapdragon 8 Gen 3 for Galaxy, màn hình Dynamic AMOLED 2X 6.8 inch QHD+, camera 200MP AI, S-Pen tích hợp, pin 5000mAh. Trải nghiệm Galaxy AI với Circle to Search, Live Translate và Chat Assist.',
            1159.60, 1399.00, 750.00, 'USD', 200, 10, 'ACTIVE', true, false, true, true,
            4.8, 15234, 89000, 445000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/s24ultra/800/800', 'Samsung Galaxy S24 Ultra', 0, true, v_product_id);
    END IF;

    -- iPhone 15 Pro Max
    v_slug := 'iphone-15-pro-max-256gb-vna-shopee-002';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Apple');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '45 days', false, v_now, 0,
            'iPhone 15 Pro Max 256GB - VN/A Chính hãng Apple', v_slug, 'SCR-S-IP15PM256',
            'iPhone 15 Pro Max với chip A17 Pro, camera 48MP, USB-C, thiết kế Titanium',
            'iPhone 15 Pro Max - Chip A17 Pro mạnh mẽ nhất, camera chính 48MP với cảm biến lớn hơn, zoom quang 5x tetraprism, quay video ProRes 4K 60fps. Thiết kế Titanium Grade 5 nhẹ nhất từ trước đến nay. Action Button tùy chỉnh, USB-C Thunderbolt.',
            1399.60, 1599.00, 900.00, 'USD', 150, 10, 'ACTIVE', true, false, true, true,
            4.9, 28456, 156000, 780000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/ip15pm/800/800', 'iPhone 15 Pro Max', 0, true, v_product_id);
    END IF;

    -- Xiaomi 14 Ultra
    v_slug := 'xiaomi-14-ultra-16gb-512gb-shopee-003';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Xiaomi');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '20 days', false, v_now, 0,
            'Xiaomi 14 Ultra 16GB/512GB - Camera Leica Summit Lens', v_slug, 'SCR-S-MI14U512',
            'Xiaomi 14 Ultra với ống kính Leica Summit, Snapdragon 8 Gen 3, sạc nhanh 90W',
            'Xiaomi 14 Ultra - Camera Leica Professional Optical Institute với cảm biến Sony LYT-900 1 inch, ống kính 75mm Floating telephoto. Chip Snapdragon 8 Gen 3, RAM 16GB LPDDR5X, bộ nhớ 512GB UFS 4.0. Sạc nhanh 90W, sạc không dây 50W.',
            959.60, 1099.00, 600.00, 'USD', 100, 10, 'ACTIVE', true, false, true, true,
            4.7, 8920, 34000, 170000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/mi14u/800/800', 'Xiaomi 14 Ultra', 0, true, v_product_id);
    END IF;

    -- Samsung Galaxy A55
    v_slug := 'samsung-galaxy-a55-5g-8gb-128gb-shopee-004';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Samsung');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '15 days', false, v_now, 0,
            'Samsung Galaxy A55 5G 8GB/128GB - Pin trâu, camera sắc nét', v_slug, 'SCR-S-A55128',
            'Samsung Galaxy A55 5G với chip Exynos 1480, camera OIS 50MP, pin 5000mAh',
            'Samsung Galaxy A55 5G - Chip Exynos 1480 mạnh mẽ, màn hình Super AMOLED 6.6 inch FHD+ 120Hz, camera chính 50MP OIS. Thiết kế Key Island sang trọng, kháng nước IP67, pin 5000mAh sạc nhanh 25W.',
            399.60, 459.00, 250.00, 'USD', 500, 20, 'ACTIVE', false, false, true, true,
            4.5, 12450, 67000, 335000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/a55/800/800', 'Samsung Galaxy A55', 0, true, v_product_id);
    END IF;

    -- ═════════════════ ELECTRONICS - Laptops ═════════════════
    v_category_id := get_category_id('Laptops');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Electronics'); END IF;
    
    -- MacBook Air M3
    v_slug := 'macbook-air-m3-13-inch-8gb-256gb-2024-tiki-001';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Apple');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '60 days', false, v_now, 0,
            'MacBook Air M3 13 inch 8GB/256GB - 2024 Chính hãng Apple', v_slug, 'SCR-T-MBAM3256',
            'MacBook Air M3 chip mới nhất, màn hình Liquid Retina, pin 18 giờ',
            'MacBook Air M3 2024 - Chip Apple M3 với 8 nhân CPU và 10 nhân GPU, Neural Engine 16 nhân. Màn hình Liquid Retina 13.6 inch 500 nits. 18 giờ pin, sạc MagSafe, 2 cổng Thunderbolt/USB 4. Chỉ 1.24kg, mỏng 11.3mm. macOS Sonoma với Apple Intelligence.',
            1099.60, 1299.00, 750.00, 'USD', 120, 10, 'ACTIVE', true, false, true, true,
            4.8, 9870, 42000, 210000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/mbairm3/800/800', 'MacBook Air M3', 0, true, v_product_id);
    END IF;

    -- ASUS ROG Strix
    v_slug := 'asus-rog-strix-g16-rtx4060-i7-16gb-shopee-005';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Asus');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '40 days', false, v_now, 0,
            'ASUS ROG Strix G16 2024 RTX 4060 - i7-13650HX/16GB/512GB', v_slug, 'SCR-S-ROGG16',
            'Laptop gaming ASUS ROG Strix G16 với RTX 4060, i7 Gen 13, màn hình 165Hz',
            'ASUS ROG Strix G16 - Intel Core i7-13650HX, NVIDIA RTX 4060 8GB GDDR6, 16GB DDR5, SSD 512GB NVMe. Màn hình 16 inch WQXGA 165Hz Adaptive-Sync. Tản nhiệt ROG Intelligent Cooling. Bàn phím RGB per-key.',
            1319.60, 1499.00, 850.00, 'USD', 80, 10, 'ACTIVE', true, false, true, true,
            4.6, 5670, 23000, 115000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/rogg16/800/800', 'ASUS ROG Strix G16', 0, true, v_product_id);
    END IF;

    -- ═════════════════ FASHION - Men's Clothing ═════════════════
    v_category_id := get_category_id('Men''s Clothing');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Fashion'); END IF;

    -- Nike Air Force 1
    v_slug := 'nike-air-force-1-07-white-shopee-010';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Nike');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '90 days', false, v_now, 0,
            'Giày Nike Air Force 1 ''07 Trắng - Chính hãng Nike Vietnam', v_slug, 'SCR-S-NAF1W',
            'Nike Air Force 1 07 trắng classic, da thật, đế Air cushioning',
            'Nike Air Force 1 ''07 - Biểu tượng sneaker huyền thoại từ năm 1982. Chất liệu da thật cao cấp, đế Air cushioning êm ái. Thiết kế cổ thấp clean, phù hợp mọi outfit. Đế ngoài bền bỉ với pattern pivot point. Size 38-45.',
            117.16, 139.00, 65.00, 'USD', 300, 20, 'ACTIVE', true, false, true, true,
            4.8, 45230, 234000, 1170000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/af1/800/800', 'Nike Air Force 1', 0, true, v_product_id);
    END IF;

    -- Áo Polo Owen
    v_slug := 'ao-polo-nam-owen-cotton-bamboo-shopee-011';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Owen');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '25 days', false, v_now, 0,
            'Áo Polo Nam Owen Cao Cấp Cotton Bamboo - Regular Fit', v_slug, 'SCR-S-OWENPOLO',
            'Áo Polo nam Owen chất liệu Cotton Bamboo thoáng mát, form Regular Fit',
            'Áo Polo nam Owen - Chất liệu Cotton Bamboo kháng khuẩn tự nhiên, thấm hút mồ hôi tốt. Form Regular Fit thoải mái. Cổ bẻ chắc chắn, không bai nhão sau giặt. Logo Owen thêu tinh tế. Size M-3XL, nhiều màu sắc.',
            15.96, 19.90, 8.00, 'USD', 1000, 50, 'ACTIVE', false, false, true, true,
            4.6, 23400, 156000, 780000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/polo-owen/800/800', 'Áo Polo Owen', 0, true, v_product_id);
    END IF;

    -- ═════════════════ HOME & KITCHEN ═════════════════
    v_category_id := get_category_id('Kitchen Appliances');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Home & Kitchen'); END IF;

    -- Nồi chiên không dầu Philips
    v_slug := 'noi-chien-khong-dau-philips-hd9252-4-1l-tiki-010';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Philips');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '50 days', false, v_now, 0,
            'Nồi Chiên Không Dầu Philips HD9252/90 Essential 4.1L', v_slug, 'SCR-T-PLAF41',
            'Nồi chiên không dầu Philips 4.1L, công nghệ Rapid Air, 7 chế độ nấu',
            'Philips Essential Airfryer HD9252 - Dung tích 4.1L cho 2-3 người. Công nghệ Rapid Air luồng khí nóng xoáy 360°, giảm 90% chất béo. 7 chế độ nấu preset. Nhiệt độ 80-200°C, hẹn giờ 60 phút. Rổ chiên chống dính, dễ vệ sinh. Công suất 1400W.',
            99.60, 129.00, 55.00, 'USD', 250, 20, 'ACTIVE', true, false, true, true,
            4.7, 18900, 89000, 445000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/philips-af/800/800', 'Philips Air Fryer', 0, true, v_product_id);
    END IF;

    -- Dyson V12
    v_slug := 'may-hut-bui-dyson-v12-detect-slim-tiki-011';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Dyson');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '35 days', false, v_now, 0,
            'Máy Hút Bụi Không Dây Dyson V12 Detect Slim Absolute', v_slug, 'SCR-T-DYSONV12',
            'Dyson V12 Detect Slim với laser phát hiện bụi mịn, lọc HEPA',
            'Dyson V12 Detect Slim - Máy hút bụi không dây thông minh. Laser Slim Fluffy phát hiện bụi mịn. Lực hút 150AW, bộ lọc HEPA 5 lớp. Cảm biến piezo đo bụi real-time. Pin 60 phút, sạc treo tường. Trọng lượng chỉ 2.2kg.',
            619.60, 699.00, 380.00, 'USD', 60, 5, 'ACTIVE', true, false, true, true,
            4.8, 4560, 12000, 60000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/dyson-v12/800/800', 'Dyson V12', 0, true, v_product_id);
    END IF;

    -- ═════════════════ BEAUTY & HEALTH ═════════════════
    v_category_id := get_category_id('Skincare');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Beauty & Health'); END IF;

    -- Anessa Sunscreen
    v_slug := 'kem-chong-nang-anessa-perfect-uv-milk-spf50-shopee-020';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Anessa');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '10 days', false, v_now, 0,
            'Kem Chống Nắng Anessa Perfect UV Sunscreen Milk SPF50+ PA++++', v_slug, 'SCR-S-ANESSA50',
            'Kem chống nắng Anessa SPF50+ PA++++, công nghệ Auto Booster UV, chống nước',
            'Anessa Perfect UV Sunscreen Skincare Milk - Bảo vệ chống nắng mạnh nhất. SPF50+ PA++++ với công nghệ Auto Booster UV tăng cường bảo vệ khi tiếp xúc nhiệt, mồ hôi, nước. 50% thành phần dưỡng da. Super waterproof. Dạng sữa mỏng nhẹ, không bết dính.',
            19.60, 24.90, 10.00, 'USD', 800, 50, 'ACTIVE', false, false, true, true,
            4.9, 67800, 456000, 2280000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/anessa/800/800', 'Anessa Sunscreen', 0, true, v_product_id);
    END IF;

    -- CeraVe Cleanser
    v_slug := 'sua-rua-mat-cerave-foaming-cleanser-236ml-tiki-020';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('CeraVe');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '8 days', false, v_now, 0,
            'Sữa Rửa Mặt CeraVe Foaming Facial Cleanser 236ml', v_slug, 'SCR-T-CERAVE236',
            'Sữa rửa mặt CeraVe tạo bọt, chứa Ceramides, Niacinamide, Hyaluronic Acid',
            'CeraVe Foaming Facial Cleanser - Da dầu, da hỗn hợp. Chứa 3 loại Ceramides thiết yếu phục hồi hàng rào bảo vệ da. Niacinamide giảm viêm, Hyaluronic Acid dưỡng ẩm. Công nghệ MVE giải phóng thành phần suốt 24h. pH cân bằng, không gây khô da.',
            11.96, 15.90, 6.00, 'USD', 600, 30, 'ACTIVE', false, false, true, true,
            4.7, 34500, 189000, 945000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/cerave-fc/800/800', 'CeraVe Foaming Cleanser', 0, true, v_product_id);
    END IF;

    -- ═════════════════ ACCESSORIES / ELECTRONICS ═════════════════
    v_category_id := get_category_id('Headphones');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Electronics'); END IF;

    -- AirPods Pro 2
    v_slug := 'apple-airpods-pro-2nd-gen-usb-c-shopee-030';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Apple');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '55 days', false, v_now, 0,
            'Apple AirPods Pro 2nd Gen USB-C - Chống ồn chủ động ANC', v_slug, 'SCR-S-APP2USBC',
            'AirPods Pro 2 với chip H2, chống ồn chủ động, Adaptive Audio, USB-C',
            'Apple AirPods Pro 2nd Generation (USB-C) - Chip H2 với chống ồn chủ động gấp 2 lần. Adaptive Audio tự điều chỉnh theo môi trường. Conversation Awareness. Personalized Spatial Audio. Pin 6h (30h với case). IP54 chống nước. Hộp sạc USB-C, có loa tìm kiếm.',
            239.60, 279.00, 150.00, 'USD', 200, 15, 'ACTIVE', true, false, true, true,
            4.8, 56700, 320000, 1600000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/airpods-pro2/800/800', 'AirPods Pro 2', 0, true, v_product_id);
    END IF;

    -- JBL Charge 5
    v_slug := 'loa-bluetooth-jbl-charge-5-chong-nuoc-ip67-shopee-031';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('JBL');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '70 days', false, v_now, 0,
            'Loa Bluetooth JBL Charge 5 - Chống nước IP67, Pin 20h', v_slug, 'SCR-S-JBLCH5',
            'Loa JBL Charge 5 công suất 40W, bass mạnh, chống nước IP67, pin 20 giờ',
            'JBL Charge 5 - Loa Bluetooth di động, công suất 40W với JBL Pro Sound. Driver racetrack + tweeter riêng biệt. Bass Radiator kép. Chống nước chống bụi IP67. Pin 20 giờ, sạc nhanh USB-C. Kết nối JBL PartyBoost. Powerbank tích hợp.',
            131.60, 159.00, 75.00, 'USD', 180, 15, 'ACTIVE', false, false, true, true,
            4.7, 28900, 98000, 490000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/jbl-charge5/800/800', 'JBL Charge 5', 0, true, v_product_id);
    END IF;

    -- ═════════════════ SPORTS ═════════════════
    v_category_id := get_category_id('Running');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Sports & Outdoors'); END IF;

    -- Nike Pegasus 41
    v_slug := 'giay-chay-bo-nike-air-zoom-pegasus-41-shopee-040';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_brand_id := get_brand_id('Nike');
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '80 days', false, v_now, 0,
            'Giày Chạy Bộ Nike Air Zoom Pegasus 41 - Siêu nhẹ thoáng khí', v_slug, 'SCR-S-NPEG41',
            'Nike Pegasus 41 với đệm React và Zoom Air, siêu nhẹ, thoáng khí',
            'Nike Air Zoom Pegasus 41 - Đệm React foam mới siêu nhẹ kết hợp Zoom Air unit trước chân. Upper Engineered Mesh thoáng khí. Đế ngoài Waffle pattern bám đường. Phù hợp chạy hàng ngày, tập gym. Trọng lượng 273g. Size 38-45.',
            144.76, 169.00, 80.00, 'USD', 250, 20, 'ACTIVE', true, false, true, true,
            4.7, 12340, 67000, 335000, v_category_id, v_shop_id, v_brand_id);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/pegasus41/800/800', 'Nike Pegasus 41', 0, true, v_product_id);
    END IF;

    -- ═════════════════ BOOKS ═════════════════
    v_category_id := get_category_id('Non-Fiction');
    IF v_category_id IS NULL THEN v_category_id := get_category_id('Books & Stationery'); END IF;

    -- Đắc Nhân Tâm
    v_slug := 'dac-nhan-tam-dale-carnegie-bia-cung-tiki-040';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '365 days', false, v_now, 0,
            'Đắc Nhân Tâm - Dale Carnegie (Bìa cứng) - Sách kinh điển', v_slug, 'SCR-T-DACNHANTAM',
            'Đắc Nhân Tâm - Cuốn sách kinh điển bán chạy nhất mọi thời đại',
            'Đắc Nhân Tâm (How to Win Friends and Influence People) - Dale Carnegie. Bản dịch tiếng Việt, bìa cứng sang trọng. Cuốn sách tự hoàn thiện bản thân bán chạy nhất mọi thời đại với hơn 30 triệu bản. Hướng dẫn nghệ thuật giao tiếp và ứng xử trong cuộc sống.',
            4.32, 5.90, 2.00, 'USD', 2000, 100, 'ACTIVE', true, false, true, true,
            4.9, 89000, 1200000, 6000000, v_category_id, v_shop_id, NULL);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/dacnhantam/800/800', 'Đắc Nhân Tâm', 0, true, v_product_id);
    END IF;

    -- Atomic Habits
    v_slug := 'atomic-habits-james-clear-tieng-viet-tiki-041';
    IF NOT EXISTS (SELECT 1 FROM products WHERE slug = v_slug) THEN
        v_product_id := gen_random_uuid();
        INSERT INTO products (id, created_at, is_deleted, updated_at, version, name, slug, sku, short_description, description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id)
        VALUES (v_product_id, v_now - interval '180 days', false, v_now, 0,
            'Atomic Habits - Thay Đổi Tí Hon Hiệu Quả Bất Ngờ - James Clear', v_slug, 'SCR-T-ATOMICH',
            'Atomic Habits - Bản tiếng Việt, phương pháp xây dựng thói quen tốt',
            'Atomic Habits (Thay Đổi Tí Hon, Hiệu Quả Bất Ngờ) - James Clear. Phương pháp dễ áp dụng để xây dựng thói quen tốt và loại bỏ thói quen xấu. Hệ thống 4 bước: Gợi nhớ, Hấp dẫn, Dễ dàng, Thỏa mãn. Bản tiếng Việt.',
            5.96, 7.90, 3.00, 'USD', 1500, 80, 'ACTIVE', true, false, true, true,
            4.8, 45600, 780000, 3900000, v_category_id, v_shop_id, NULL);
        INSERT INTO product_images (id, created_at, is_deleted, updated_at, version, url, alt_text, sort_order, is_primary, product_id)
        VALUES (gen_random_uuid(), v_now, false, v_now, 0, 'https://picsum.photos/seed/atomichabits/800/800', 'Atomic Habits', 0, true, v_product_id);
    END IF;

    RAISE NOTICE 'Scraped product seeding complete!';
END $$;

-- ─── Generate ML interaction data for new products ────────────────────────
DO $$
DECLARE
    usr RECORD;
    prod RECORD;
    view_count INTEGER;
    i INTEGER;
BEGIN
    -- Recently Viewed for scraped products
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' LOOP
        view_count := 3 + floor(random() * 12)::int;
        FOR i IN 1..view_count LOOP
            SELECT id INTO prod FROM products
            WHERE status = 'ACTIVE' AND is_deleted = false AND sku LIKE 'SCR-%'
            ORDER BY random() LIMIT 1;

            IF prod.id IS NOT NULL THEN
                INSERT INTO recently_viewed (created_at, last_viewed_at, view_count, view_duration, product_id, user_id)
                VALUES (
                    NOW() - (random() * interval '120 days'),
                    NOW() - (random() * interval '14 days'),
                    1 + floor(random() * 15)::int,
                    floor(30 + random() * 600)::bigint,
                    prod.id, usr.id
                )
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;

    -- Wishlists for scraped products
    FOR usr IN SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' LOOP
        FOR i IN 1..floor(random() * 5)::int LOOP
            SELECT id INTO prod FROM products
            WHERE status = 'ACTIVE' AND is_deleted = false AND sku LIKE 'SCR-%'
            ORDER BY random() LIMIT 1;

            IF prod.id IS NOT NULL THEN
                INSERT INTO wishlists (id, created_at, is_deleted, updated_at, version, product_id, user_id)
                VALUES (gen_random_uuid(), NOW() - (random() * interval '60 days'), false, NOW(), 0, prod.id, usr.id)
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;

    RAISE NOTICE 'ML interaction data for scraped products created!';
END $$;

-- ─── Generate Reviews for scraped products ────────────────────────────────
DO $$
DECLARE
    prod RECORD;
    usr RECORD;
    rev_count INTEGER;
    i INTEGER;
    v_rating INTEGER;
    v_comments TEXT[] := ARRAY[
        'Sản phẩm rất tốt, đúng như mô tả. Giao hàng nhanh!',
        'Chất lượng tuyệt vời, đáng đồng tiền bỏ ra',
        'Hàng chính hãng, đóng gói cẩn thận',
        'Rất hài lòng với sản phẩm này. Sẽ mua thêm!',
        'Good quality, fast delivery. Recommended!',
        'Dùng được 1 tháng rồi, rất ổn, pin trâu',
        'Mình mua cho gia đình, mọi người đều thích',
        'Giá cả hợp lý, chất lượng tốt so với tầm giá',
        'Shop giao hàng đúng hẹn, sản phẩm nguyên seal',
        'Đã mua lần 2, vẫn rất hài lòng',
        'Sản phẩm chính hãng, có tem xác nhận',
        'Dùng rất mượt, thiết kế đẹp, đáng mua',
        'Tốt hơn mong đợi, cảm ơn shop!',
        'Giá sale rất rẻ, chất lượng vẫn đảm bảo',
        'Mua tặng bạn, bạn rất thích!'
    ];
BEGIN
    FOR prod IN SELECT id, name FROM products WHERE sku LIKE 'SCR-%' AND is_deleted = false LOOP
        rev_count := 3 + floor(random() * 8)::int;
        FOR i IN 1..rev_count LOOP
            SELECT id INTO usr FROM users WHERE role = 'ROLE_CUSTOMER' ORDER BY random() LIMIT 1;
            v_rating := CASE
                WHEN random() < 0.5 THEN 5
                WHEN random() < 0.8 THEN 4
                WHEN random() < 0.95 THEN 3
                ELSE 2
            END;

            IF usr.id IS NOT NULL THEN
                INSERT INTO reviews (id, created_at, is_deleted, updated_at, version, rating, title, comment, is_verified_purchase, is_approved, is_featured, helpful_count, not_helpful_count, product_id, user_id)
                VALUES (
                    gen_random_uuid(),
                    NOW() - (random() * interval '90 days'),
                    false, NOW(), 0,
                    v_rating,
                    CASE WHEN v_rating >= 4 THEN 'Rất hài lòng' WHEN v_rating = 3 THEN 'Tạm ổn' ELSE 'Cần cải thiện' END,
                    v_comments[1 + floor(random() * array_length(v_comments, 1))::int],
                    random() > 0.3,
                    true,
                    v_rating = 5 AND random() > 0.7,
                    floor(random() * 100)::int,
                    floor(random() * 10)::int,
                    prod.id, usr.id
                )
                ON CONFLICT DO NOTHING;
            END IF;
        END LOOP;
    END LOOP;

    RAISE NOTICE 'Reviews for scraped products created!';
END $$;

-- ─── Update product statistics ────────────────────────────────────────────
UPDATE products p SET
    total_reviews = COALESCE((SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id AND r.is_approved = true AND r.is_deleted = false), p.total_reviews),
    average_rating = COALESCE((SELECT AVG(r.rating)::numeric(3,2) FROM reviews r WHERE r.product_id = p.id AND r.is_approved = true AND r.is_deleted = false), p.average_rating),
    view_count = GREATEST(p.view_count, COALESCE((SELECT SUM(rv.view_count) FROM recently_viewed rv WHERE rv.product_id = p.id), 0)),
    updated_at = NOW()
WHERE sku LIKE 'SCR-%' AND is_deleted = false;

-- ─── Verify ───────────────────────────────────────────────────────────────
SELECT 'scraped_products' as entity, count(*) as cnt FROM products WHERE sku LIKE 'SCR-%'
UNION ALL SELECT 'scraped_reviews', count(*) FROM reviews r JOIN products p ON r.product_id = p.id WHERE p.sku LIKE 'SCR-%'
UNION ALL SELECT 'scraped_views', count(*) FROM recently_viewed rv JOIN products p ON rv.product_id = p.id WHERE p.sku LIKE 'SCR-%'
UNION ALL SELECT 'scraped_wishlists', count(*) FROM wishlists w JOIN products p ON w.product_id = p.id WHERE p.sku LIKE 'SCR-%'
ORDER BY entity;

-- Cleanup functions
DROP FUNCTION IF EXISTS get_random_shop_id();
DROP FUNCTION IF EXISTS get_category_id(TEXT);
DROP FUNCTION IF EXISTS get_brand_id(TEXT);
