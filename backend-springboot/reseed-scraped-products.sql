-- =========================================================
-- RESEED: Replace all products with realistic Shopee/Tiki data
-- Vietnamese E-Commerce Product Catalog
-- =========================================================

BEGIN;

-- ─── 1. Clean existing product data ────────────────────────────────────────
-- Delete all FK-dependent tables first (order matters!)
DELETE FROM cart_items;
DELETE FROM collection_products;
DELETE FROM coupon_products;
DELETE FROM flash_sale_items;
DELETE FROM goods_receipt_items;
DELETE FROM inventory_logs;
DELETE FROM order_items;
DELETE FROM price_alerts;
DELETE FROM product_attribute_values;
DELETE FROM product_bundle_items;
DELETE FROM product_comparison_items;
DELETE FROM product_images;
DELETE FROM product_questions;
DELETE FROM product_tags;
DELETE FROM product_variants;
DELETE FROM promotion_products;
DELETE FROM purchase_order_items;
DELETE FROM recently_viewed;
DELETE FROM review_images;
DELETE FROM review_replies;
DELETE FROM reviews;
DELETE FROM stock_transfer_items;
DELETE FROM supplier_products;
DELETE FROM warehouse_stocks;
DELETE FROM wishlists;
-- Delete order-related tables
DELETE FROM affiliate_commissions;
DELETE FROM affiliate_referrals;
DELETE FROM order_status_histories;
DELETE FROM return_requests;
DELETE FROM order_returns;
DELETE FROM shipments;
DELETE FROM ticket_message_attachments;
DELETE FROM ticket_messages;
DELETE FROM support_tickets;
DELETE FROM gift_card_transactions;
DELETE FROM gift_cards;
DELETE FROM payments;
DELETE FROM order_items;
DELETE FROM orders;
-- Now safe to delete products
DELETE FROM products;

-- ─── 2. Helper: get IDs ────────────────────────────────────────────────────
CREATE OR REPLACE FUNCTION get_cat(cat_slug TEXT) RETURNS UUID AS $$
  SELECT id FROM categories WHERE slug = cat_slug AND is_deleted = false LIMIT 1;
$$ LANGUAGE SQL;

CREATE OR REPLACE FUNCTION get_shop(shop_slug TEXT) RETURNS UUID AS $$
  SELECT id FROM shops WHERE slug = shop_slug AND is_deleted = false LIMIT 1;
$$ LANGUAGE SQL;

CREATE OR REPLACE FUNCTION get_brand_or_create(b_name TEXT) RETURNS UUID AS $$
DECLARE
  v_id UUID;
  v_slug TEXT;
BEGIN
  SELECT id INTO v_id FROM brands WHERE LOWER(name) = LOWER(b_name) AND is_deleted = false LIMIT 1;
  IF v_id IS NULL THEN
    v_slug := LOWER(REGEXP_REPLACE(b_name, '[^a-zA-Z0-9]+', '-', 'g'));
    v_slug := TRIM(BOTH '-' FROM v_slug);
    INSERT INTO brands (id, name, slug, is_active, is_featured, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), b_name, v_slug, true, false, false, NOW(), NOW())
    RETURNING id INTO v_id;
  END IF;
  RETURN v_id;
END;
$$ LANGUAGE plpgsql;

-- ─── 3. Insert products ────────────────────────────────────────────────────
-- Format: (name, slug, sku, description, price, compare_at_price, category_slug, brand_name, shop_slug, quantity, total_sold, total_reviews, average_rating, view_count, is_featured, status, source_tag, image_urls[])

DO $$
DECLARE
  v_pid UUID;
  v_cat_id UUID;
  v_brand_id UUID;
  v_shop_id UUID;
  v_img_url TEXT;
  v_idx INT;
  rec RECORD;
BEGIN

-- ========== DIEN THOAI (Smartphones) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Samsung Galaxy S24 Ultra 12GB/256GB - Chinh hang', 'samsung-galaxy-s24-ultra-12gb-256gb-shopee', 'SCR-S-001',
     'Samsung Galaxy S24 Ultra voi chip Snapdragon 8 Gen 3, camera 200MP, S-Pen tich hop. Man hinh Dynamic AMOLED 2X 6.8 inch QHD+, pin 5000mAh sac nhanh 45W.',
     28990000, 32990000, 'smartphones', 'Samsung', 'techworld', 500, 89000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/s/ss-s24-ultra-xam-1.png',
           'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/s/ss-s24-ultra-xam-2.png']),
    ('iPhone 15 Pro Max 256GB VN/A', 'iphone-15-pro-max-256gb-vna-shopee', 'SCR-S-002',
     'iPhone 15 Pro Max chinh hang Apple Vietnam. Chip A17 Pro, camera 48MP, titanium design, USB-C, Action Button.',
     34990000, 36990000, 'smartphones', 'Apple', 'techworld', 300, 156000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_3.png',
           'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max-blue.png']),
    ('Xiaomi 14 Ultra 16GB/512GB', 'xiaomi-14-ultra-16gb-512gb-shopee', 'SCR-S-003',
     'Xiaomi 14 Ultra voi Leica Summit Lens, Snapdragon 8 Gen 3, sac nhanh 90W, man hinh LTPO AMOLED 6.73 inch.',
     23990000, 26990000, 'smartphones', 'Xiaomi', 'techworld', 200, 34000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/x/i/xiaomi-14-ultra-den-1.png']),
    ('Samsung Galaxy A55 5G 8GB/128GB', 'samsung-galaxy-a55-5g-8gb-128gb-shopee', 'SCR-S-004',
     'Samsung Galaxy A55 5G voi chip Exynos 1480, man hinh Super AMOLED 6.6 inch FHD+, camera 50MP OIS. Pin 5000mAh.',
     9990000, 11490000, 'smartphones', 'Samsung', 'techworld', 800, 67000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/a/samsung-galaxy-a55-xanh-1.png']),
    ('OPPO Find X7 Ultra 16GB/512GB', 'oppo-find-x7-ultra-shopee', 'SCR-S-005',
     'OPPO Find X7 Ultra camera Hasselblad, Snapdragon 8 Gen 3, pin 5400mAh sac nhanh 100W.',
     22990000, 25990000, 'smartphones', 'OPPO', 'techworld', 150, 12000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/o/p/oppo-find-x7-ultra.png']),
    ('Realme GT 5 Pro 12GB/256GB', 'realme-gt5-pro-shopee', 'SCR-S-006',
     'Realme GT 5 Pro voi Snapdragon 8 Gen 3, camera 50MP Sony IMX890, sac nhanh 100W.',
     12990000, 14990000, 'smartphones', 'Realme', 'gadgetpro', 400, 8500, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/r/e/realme-gt-5-pro.png']),
    ('Vivo X100 Pro 12GB/256GB Camera Zeiss', 'vivo-x100-pro-zeiss-shopee', 'SCR-S-007',
     'Vivo X100 Pro voi camera Zeiss APO, Dimensity 9300, pin 5400mAh sac nhanh 100W.',
     19990000, 22990000, 'smartphones', 'Vivo', 'gadgetpro', 200, 15000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/v/i/vivo-x100-pro.png']),
    ('iPhone 15 128GB VN/A', 'iphone-15-128gb-vna-tiki', 'SCR-T-008',
     'iPhone 15 chinh hang Apple. Chip A16 Bionic, Dynamic Island, camera 48MP, USB-C.',
     22490000, 24990000, 'smartphones', 'Apple', 'techworld', 500, 98000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-blue.png']),
    ('Xiaomi Redmi Note 13 Pro+ 5G 8GB/256GB', 'xiaomi-redmi-note-13-pro-plus-shopee', 'SCR-S-009',
     'Redmi Note 13 Pro+ 5G voi camera 200MP, man hinh AMOLED 120Hz, sac nhanh 120W.',
     8490000, 9990000, 'smartphones', 'Xiaomi', 'gadgetpro', 1000, 120000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/x/i/xiaomi-redmi-note-13-pro-plus.png']),
    ('Samsung Galaxy Z Fold5 12GB/256GB', 'samsung-galaxy-z-fold5-shopee', 'SCR-S-010',
     'Samsung Galaxy Z Fold5 man hinh gap, Snapdragon 8 Gen 2, camera 50MP, S-Pen Support.',
     36990000, 41990000, 'smartphones', 'Samsung', 'techworld', 100, 23000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/a/samsung-galaxy-z-fold-5.png'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('electronics'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('techworld'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images
  LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== LAPTOP ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('MacBook Air M3 13 inch 8GB/256GB 2024', 'macbook-air-m3-13-8gb-256gb-2024-tiki', 'SCR-T-011',
     'MacBook Air M3 chip moi nhat, man hinh Liquid Retina 13.6 inch, pin 18 gio, thiet ke sieu mong nhe.',
     27490000, 29990000, 'laptops', 'Apple', 'techworld', 200, 42000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/m/a/macbook-air-m3-2024-1.png']),
    ('Laptop Lenovo ThinkPad X1 Carbon Gen 11 i7/16GB/512GB', 'lenovo-thinkpad-x1-carbon-gen11-tiki', 'SCR-T-012',
     'ThinkPad X1 Carbon Gen 11, Intel Core i7-1365U, 16GB RAM, 512GB SSD, man hinh 14 inch 2.8K OLED.',
     35990000, 39990000, 'laptops', 'Lenovo', 'techworld', 100, 8500, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/l/e/lenovo-thinkpad-x1-carbon-gen11.png']),
    ('Laptop ASUS ROG Strix G16 RTX 4060 i7/16GB/512GB', 'asus-rog-strix-g16-rtx4060-shopee', 'SCR-S-013',
     'ASUS ROG Strix G16, Intel Core i7-13650HX, RTX 4060, man hinh 16 inch QHD+ 165Hz, ban phim RGB.',
     32990000, 36990000, 'laptops', 'Asus', 'gadgetpro', 150, 23000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/a/s/asus-rog-strix-g16.png']),
    ('Dell XPS 15 9530 i7/16GB/512GB OLED 3.5K', 'dell-xps-15-9530-oled-tiki', 'SCR-T-014',
     'Dell XPS 15 9530 voi man hinh OLED 3.5K, Intel i7-13700H, 16GB DDR5, thiet ke premium.',
     42990000, 47990000, 'laptops', 'Dell', 'techworld', 80, 6200, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/d/e/dell-xps-15-9530.png']),
    ('HP Pavilion 15 Ryzen 7/16GB/512GB', 'hp-pavilion-15-ryzen7-shopee', 'SCR-S-015',
     'HP Pavilion 15 voi AMD Ryzen 7 7730U, 16GB RAM, 512GB SSD, man hinh IPS Full HD, thiet ke gon nhe.',
     16990000, 18990000, 'laptops', 'HP', 'gadgetpro', 300, 18000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/h/p/hp-pavilion-15.png']),
    ('Laptop MSI Gaming GF63 Thin i5/8GB/512GB RTX 4050', 'msi-gf63-thin-rtx4050-shopee', 'SCR-S-016',
     'MSI GF63 Thin voi i5-12450H, RTX 4050, 8GB RAM, man hinh 15.6 inch FHD 144Hz.',
     21990000, 24990000, 'laptops', 'MSI', 'gadgetpro', 250, 14000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/m/s/msi-gf63-thin.png']),
    ('MacBook Pro 14 M3 Pro 18GB/512GB 2024', 'macbook-pro-14-m3-pro-2024-tiki', 'SCR-T-017',
     'MacBook Pro 14 inch voi chip M3 Pro, 18GB RAM, man hinh Liquid Retina XDR, pin 17 gio.',
     48990000, 52990000, 'laptops', 'Apple', 'techworld', 80, 28000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/m/a/macbook-pro-14-m3-pro.png']),
    ('Acer Nitro 5 AN515 Ryzen 7/16GB/512GB RTX 4060', 'acer-nitro-5-an515-rtx4060-tiki', 'SCR-T-018',
     'Acer Nitro 5 gaming laptop voi Ryzen 7 7735HS, RTX 4060, man hinh 15.6 inch FHD 144Hz.',
     25990000, 28990000, 'laptops', 'Acer', 'gadgetpro', 180, 11000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/a/c/acer-nitro-5.png'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('electronics'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('techworld'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== THOI TRANG NAM (Men's Fashion) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Ao Polo Nam Cao Cap Owen Cotton Bamboo', 'ao-polo-nam-owen-cotton-bamboo-shopee', 'SCR-S-020',
     'Ao Polo nam Owen chat lieu Cotton Bamboo thoang mat, form Regular Fit, co be sang trong.',
     399000, 529000, 'mens-clothing', 'Owen', 'fashionhub', 2000, 156000, 0, 0, 0, true,
     ARRAY['https://owen.cdn.vccloud.vn/media/catalog/product/cache/bf8e91e0a22bffc2578d8f0dc2bcf47e/a/p/apv231396_img_8478_copy.jpg']),
    ('Quan Jeans Nam Routine Slim Fit', 'quan-jeans-nam-routine-slim-fit-shopee', 'SCR-S-021',
     'Quan Jeans nam Routine dang Slim Fit, chat lieu Denim co gian, mau xanh den classic.',
     599000, 799000, 'mens-clothing', 'Routine', 'fashionhub', 1500, 89000, 0, 0, 0, false,
     ARRAY['https://routine.vn/media/amasty/webp/catalog/product/cache/fce811d09e02c3b5b8a461e5fb48e03d/1/0/10f23djst004-xanh-dam-quan-jean-nam-routine-1_jpg.webp']),
    ('Ao Thun Nam Uniqlo AIRism Co Tron', 'ao-thun-nam-uniqlo-airism-shopee', 'SCR-S-022',
     'Ao thun nam Uniqlo cong nghe AIRism sieu thoang mat, kho nhanh, chong khuan, co tron basic.',
     299000, 399000, 'mens-clothing', 'Uniqlo', 'fashionhub', 3000, 230000, 0, 0, 0, true,
     ARRAY['https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/467245/item/vngoods_00_467245.jpg']),
    ('Giay Sneaker Nam Nike Air Force 1 07 Trang', 'nike-air-force-1-07-trang-shopee', 'SCR-S-023',
     'Nike Air Force 1 07 mau trang classic, de Air sieu nhe, chat lieu da that cao cap.',
     2929000, 3519000, 'shoes', 'Nike', 'sportzone', 500, 234000, 0, 0, 0, true,
     ARRAY['https://static.nike.com/a/images/t_PDP_1280_v1/f_auto,q_auto:eco/b7d9211c-26e7-431a-ac24-b0540fb3c00f/air-force-1-07-shoes-WrLlWX.png']),
    ('Ao Khoac Bomber Nam Zara Polyester', 'ao-khoac-bomber-nam-zara-shopee', 'SCR-S-024',
     'Ao khoac bomber nam Zara chat lieu Polyester, form rong, khoa keo YKK, tui 2 ben.',
     1290000, 1590000, 'mens-clothing', 'Zara', 'fashionhub', 800, 45000, 0, 0, 0, false,
     ARRAY['https://static.zara.net/photos///2024/V/0/2/p/3918/423/800/2/w/563/3918423800_2_1_1.jpg']),
    ('Quan Short Nam Adidas Essentials 3-Stripes', 'quan-short-nam-adidas-3-stripes-shopee', 'SCR-S-025',
     'Quan short nam Adidas Essentials 3 soc kinh dien, chat lieu French Terry thoang mat.',
     750000, 950000, 'mens-clothing', 'Adidas', 'sportzone', 1200, 67000, 0, 0, 0, false,
     ARRAY['https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/adidas-essentials-3-stripes-shorts.jpg']),
    ('Ao So Mi Nam Dai Tay Viet Tien Classic Fit', 'ao-so-mi-nam-viet-tien-classic-shopee', 'SCR-S-026',
     'Ao so mi nam Viet Tien Classic Fit, chat lieu Cotton pha, khong nhan, lich lam.',
     529000, 699000, 'mens-clothing', 'Viet Tien', 'fashionhub', 2000, 120000, 0, 0, 0, false,
     ARRAY['https://viettien.com.vn/images/products/large/ao-so-mi-nam-viet-tien.jpg']),
    ('Giay Da Nam Cong So Pierre Cardin', 'giay-da-nam-pierre-cardin-tiki', 'SCR-T-027',
     'Giay da nam Pierre Cardin chinh hang, da bo that, de cao su chong truot, phu hop cong so.',
     1590000, 1990000, 'shoes', 'Pierre Cardin', 'fashionhub', 600, 34000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1982/pierre-cardin-shoes.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('fashion'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('fashionhub'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== THOI TRANG NU (Women's Fashion) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Vay Dam Nu Thiet Ke Elise Co V Sang Trong', 'vay-dam-nu-elise-co-v-shopee', 'SCR-S-030',
     'Vay dam Elise thiet ke co V, chat lieu Silk, phu hop du tiec va su kien.',
     1590000, 1990000, 'womens-clothing', 'Elise', 'fashionhub', 500, 78000, 0, 0, 0, true,
     ARRAY['https://elise.vn/media/catalog/product/cache/image/vay-dam-elise.jpg']),
    ('Ao Kieu Nu IVY Moda Phoi Ren Tay Bong', 'ao-kieu-nu-ivy-moda-ren-shopee', 'SCR-S-031',
     'Ao kieu nu IVY moda phoi ren tay bong, chat lieu Polyester cao cap, form regular.',
     699000, 899000, 'womens-clothing', 'IVY moda', 'fashionhub', 800, 45000, 0, 0, 0, false,
     ARRAY['https://ivymoda.com/media/catalog/product/ao-kieu-nu-ivy.jpg']),
    ('Quan Jean Nu Levis 501 Original Fit', 'quan-jean-nu-levis-501-shopee', 'SCR-S-032',
     'Quan Jean nu Levis 501 Original Fit, chat lieu denim 100% cotton, iconic straight leg.',
     1890000, 2290000, 'womens-clothing', 'Levis', 'fashionhub', 600, 56000, 0, 0, 0, false,
     ARRAY['https://lsco.scene7.com/is/image/lsco/levis-501-original.jpg']),
    ('Tui Xach Nu Charles Keith Quilted Chain', 'tui-xach-charles-keith-quilted-shopee', 'SCR-S-033',
     'Tui xach nu Charles & Keith quilted chain, phong cach thanh lich, dung cap.',
     1490000, 1790000, 'bags', 'Charles & Keith', 'fashionhub', 400, 67000, 0, 0, 0, true,
     ARRAY['https://charleskeith.com/media/catalog/tui-xach-chain.jpg']),
    ('Giay Cao Got Nu Juno 7cm Mui Nhon', 'giay-cao-got-juno-7cm-shopee', 'SCR-S-034',
     'Giay cao got nu Juno 7cm, mui nhon thanh lich, de chong truot, phu hop cong so.',
     599000, 799000, 'shoes', 'Juno', 'fashionhub', 1000, 89000, 0, 0, 0, false,
     ARRAY['https://juno.vn/media/catalog/product/giay-cao-got-juno.jpg']),
    ('Set Do Mac Nha Nu Canifa Cotton 100%', 'set-do-mac-nha-canifa-cotton-shopee', 'SCR-S-035',
     'Set do mac nha nu Canifa cotton 100%, mem mai, thoang mat, phong cach tre trung.',
     399000, 499000, 'womens-clothing', 'Canifa', 'fashionhub', 1500, 120000, 0, 0, 0, false,
     ARRAY['https://canifa.com/media/catalog/set-do-mac-nha.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('fashion'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('fashionhub'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== DO GIA DUNG (Home & Kitchen) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Noi Chien Khong Dau Philips HD9252 4.1L', 'noi-chien-khong-dau-philips-hd9252-tiki', 'SCR-T-040',
     'Noi chien khong dau Philips 4.1L, cong nghe Rapid Air, 7 che do nau, tiet kiem dau mo.',
     2490000, 3290000, 'kitchen-appliances', 'Philips', 'homestyle', 800, 89000, 0, 0, 0, true,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/philips-hd9252.jpg']),
    ('May Hut Bui Dyson V12 Detect Slim', 'may-hut-bui-dyson-v12-detect-slim-tiki', 'SCR-T-041',
     'May hut bui khong day Dyson V12 Detect Slim, cong nghe laser phat hien bui, pin 60 phut.',
     15490000, 17990000, 'kitchen-appliances', 'Dyson', 'homestyle', 100, 12000, 0, 0, 0, true,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/dyson-v12.jpg']),
    ('Noi Com Dien Tu Cuckoo CRP-LHTR0609F 1.08L', 'noi-com-dien-tu-cuckoo-crp-tiki', 'SCR-T-042',
     'Noi com dien tu ap suat Cuckoo 1.08L, noi trong IH, cong nghe nau 3D.',
     6990000, 8490000, 'kitchen-appliances', 'Cuckoo', 'homestyle', 200, 23000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/cuckoo-crp.jpg']),
    ('Robot Hut Bui Lau Nha Roborock S8 Pro Ultra', 'robot-hut-bui-roborock-s8-pro-tiki', 'SCR-T-043',
     'Robot hut bui lau nha Roborock S8 Pro Ultra, tu dong giat gia xa, luc hut 6000Pa.',
     24990000, 29990000, 'kitchen-appliances', 'Roborock', 'homestyle', 50, 8900, 0, 0, 0, true,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/roborock-s8-pro.jpg']),
    ('May Loc Khong Khi Xiaomi Smart Air Purifier 4', 'may-loc-khong-khi-xiaomi-air-purifier-4-shopee', 'SCR-S-044',
     'May loc khong khi Xiaomi Smart Air Purifier 4, loc HEPA H13, ket noi WiFi, dieu khien app.',
     3490000, 4290000, 'kitchen-appliances', 'Xiaomi', 'homestyle', 400, 34000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/xiaomi-air-purifier.jpg']),
    ('May Pha Ca Phe DeLonghi Magnifica S', 'may-pha-ca-phe-delonghi-magnifica-s-tiki', 'SCR-T-045',
     'May pha ca phe tu dong DeLonghi Magnifica S, xay hat tuoi, pha espresso va cappuccino.',
     12990000, 15990000, 'kitchen-appliances', 'DeLonghi', 'homestyle', 80, 5600, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/delonghi-magnifica.jpg']),
    ('Quat Dieu Hoa Midea AC200-19HRB', 'quat-dieu-hoa-midea-ac200-shopee', 'SCR-S-046',
     'Quat dieu hoa Midea AC200, dung tich 19L, lam mat nhanh, co bao mat, dieu khien tu xa.',
     4990000, 5990000, 'kitchen-appliances', 'Midea', 'homestyle', 300, 28000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/1993/midea-ac200.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('home-kitchen'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('homestyle'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== MY PHAM (Beauty & Health) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Kem Chong Nang Anessa Perfect UV Milk SPF50+', 'kem-chong-nang-anessa-perfect-uv-milk-spf50-shopee', 'SCR-S-050',
     'Kem chong nang Anessa SPF50+ PA++++, cong nghe Auto Booster UV, chong nuoc, bao ve toan dien.',
     490000, 590000, 'skincare', 'Anessa', 'beautybox', 2000, 456000, 0, 0, 0, true,
     ARRAY['https://media.hcdn.vn/catalog/product/k/e/kem-chong-nang-anessa-spf50.jpg']),
    ('Serum The Ordinary Niacinamide 10% + Zinc 1%', 'serum-the-ordinary-niacinamide-10-zinc-shopee', 'SCR-S-051',
     'Serum The Ordinary Niacinamide 10% + Zinc 1% kiem soat dau, se khit lo chan long.',
     225000, 350000, 'skincare', 'The Ordinary', 'beautybox', 3000, 340000, 0, 0, 0, true,
     ARRAY['https://media.hcdn.vn/catalog/product/t/h/the-ordinary-niacinamide.jpg']),
    ('Son Moi MAC Matte Lipstick Ruby Woo', 'son-moi-mac-matte-ruby-woo-shopee', 'SCR-S-052',
     'Son moi MAC Matte Lipstick mau Ruby Woo do tham kinh dien, lau troi, len mau chuan.',
     550000, 690000, 'makeup', 'MAC', 'beautybox', 1500, 189000, 0, 0, 0, false,
     ARRAY['https://media.hcdn.vn/catalog/product/m/a/mac-ruby-woo.jpg']),
    ('Sua Rua Mat CeraVe Foaming Cleanser 236ml', 'sua-rua-mat-cerave-foaming-cleanser-236ml-tiki', 'SCR-T-053',
     'Sua rua mat CeraVe Foaming Facial Cleanser cho da dau, chua Ceramides va Niacinamide.',
     299000, 380000, 'skincare', 'CeraVe', 'beautybox', 2500, 289000, 0, 0, 0, true,
     ARRAY['https://media.hcdn.vn/catalog/product/c/e/cerave-foaming-cleanser.jpg']),
    ('Kem Duong Am Laneige Water Sleeping Mask 70ml', 'kem-duong-laneige-water-sleeping-mask-shopee', 'SCR-S-054',
     'Mat na ngu Laneige Water Sleeping Mask, cap am sau, phuc hoi da qua dem.',
     650000, 790000, 'skincare', 'Laneige', 'beautybox', 1200, 156000, 0, 0, 0, false,
     ARRAY['https://media.hcdn.vn/catalog/product/l/a/laneige-water-sleeping-mask.jpg']),
    ('Tay Trang Bioderma Sensibio H2O 500ml', 'tay-trang-bioderma-sensibio-h2o-500ml-shopee', 'SCR-S-055',
     'Nuoc tay trang Bioderma Sensibio H2O cho da nhay cam, khong con sulfate, pH 5.5.',
     395000, 480000, 'skincare', 'Bioderma', 'beautybox', 1800, 234000, 0, 0, 0, false,
     ARRAY['https://media.hcdn.vn/catalog/product/b/i/bioderma-sensibio-h2o.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('beauty-health'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('beautybox'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== PHU KIEN (Accessories / Electronics) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Tai Nghe Apple AirPods Pro 2nd Gen USB-C', 'apple-airpods-pro-2-usb-c-shopee', 'SCR-S-060',
     'AirPods Pro 2 voi chip H2, chong on chu dong, Adaptive Audio, USB-C, pin 6 gio.',
     5990000, 6790000, 'headphones', 'Apple', 'techworld', 500, 320000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/a/i/airpods-pro-2-type-c.png']),
    ('Dong Ho Thong Minh Apple Watch Ultra 2 49mm', 'apple-watch-ultra-2-49mm-shopee', 'SCR-S-061',
     'Apple Watch Ultra 2 chip S9, man hinh LTPO OLED 2000 nits, GPS, chong nuoc 100m.',
     21990000, 23990000, 'smartwatches', 'Apple', 'techworld', 100, 18000, 0, 0, 0, true,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/a/p/apple-watch-ultra-2.png']),
    ('Loa Bluetooth JBL Charge 5 Chong Nuoc IP67', 'loa-bluetooth-jbl-charge-5-ip67-shopee', 'SCR-S-062',
     'Loa JBL Charge 5 voi am thanh JBL Pro Sound, chong nuoc IP67, pin 20 gio, sac powerbank.',
     3290000, 3990000, 'speakers', 'JBL', 'gadgetpro', 800, 98000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/j/b/jbl-charge-5.png']),
    ('Chuot Gaming Logitech G Pro X Superlight 2', 'chuot-gaming-logitech-g-pro-x-superlight-2-shopee', 'SCR-S-063',
     'Chuot gaming Logitech G Pro X Superlight 2, cam bien HERO 2, 32000 DPI, nhe 60g.',
     2990000, 3490000, 'accessories', 'Logitech', 'gadgetpro', 400, 45000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/l/o/logitech-g-pro-x-superlight-2.png']),
    ('Pin Sac Du Phong Anker PowerCore 26800mAh', 'pin-sac-du-phong-anker-26800mah-shopee', 'SCR-S-064',
     'Pin sac du phong Anker PowerCore 26800mAh, sac nhanh PD 45W, 3 cong sac, an toan MultiProtect.',
     1290000, 1590000, 'accessories', 'Anker', 'gadgetpro', 1000, 78000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/a/n/anker-powercore-26800.png']),
    ('Ban Phim Co Keychron K8 Pro RGB Hot-swap', 'ban-phim-co-keychron-k8-pro-rgb-shopee', 'SCR-S-065',
     'Ban phim co Keychron K8 Pro, ket noi Bluetooth/USB-C, hot-swap switch, den RGB, pin 4000mAh.',
     2490000, 2990000, 'accessories', 'Keychron', 'gadgetpro', 300, 23000, 0, 0, 0, false,
     ARRAY['https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/k/e/keychron-k8-pro.png'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('electronics'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('gadgetpro'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== THE THAO (Sports & Outdoors) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Giay Chay Bo Nike Air Zoom Pegasus 41', 'giay-chay-bo-nike-pegasus-41-shopee', 'SCR-S-070',
     'Nike Pegasus 41 voi dem React va Zoom Air, sieu nhe, thoang khi, phu hop chay bo duong dai.',
     3619000, 4219000, 'running', 'Nike', 'sportzone', 600, 67000, 0, 0, 0, true,
     ARRAY['https://static.nike.com/a/images/t_PDP_1280_v1/f_auto,q_auto:eco/nike-pegasus-41.png']),
    ('Bo Ta Tay Cao Su Adidas 2x5kg', 'bo-ta-tay-cao-su-adidas-2x5kg-shopee', 'SCR-S-071',
     'Bo ta tay Adidas 2x5kg, boc cao su chong truot, tay cam ergonomic, phu hop tap tai nha.',
     890000, 1190000, 'fitness-equipment', 'Adidas', 'sportzone', 500, 34000, 0, 0, 0, false,
     ARRAY['https://assets.adidas.com/images/adidas-dumbbell-5kg.jpg']),
    ('Tham Tap Yoga TPE 2 Lop 6mm Manduka', 'tham-tap-yoga-tpe-manduka-6mm-shopee', 'SCR-S-072',
     'Tham yoga Manduka TPE 2 lop 6mm, chong truot ca 2 mat, than thien moi truong.',
     890000, 1090000, 'yoga', 'Manduka', 'fitlife', 400, 23000, 0, 0, 0, false,
     ARRAY['https://manduka.com/media/catalog/product/manduka-yoga-mat.jpg']),
    ('Vot Cau Long Yonex Astrox 88D Pro', 'vot-cau-long-yonex-astrox-88d-pro-tiki', 'SCR-T-073',
     'Vot cau long Yonex Astrox 88D Pro phien ban chuyen nghiep, Rotational Generator System.',
     4590000, 5490000, 'team-sports', 'Yonex', 'sportzone', 200, 12000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/vot-cau-long-yonex.jpg']),
    ('Xe Dap The Thao Giant Escape 3 2024', 'xe-dap-the-thao-giant-escape-3-2024-tiki', 'SCR-T-074',
     'Xe dap the thao Giant Escape 3, khung nhom ALUXX, 21 toc do Shimano, banh 700C.',
     8990000, 10990000, 'cycling', 'Giant', 'sportzone', 80, 4500, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/xe-dap-giant-escape.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('sports-outdoors'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('sportzone'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== SACH (Books) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Dac Nhan Tam - Dale Carnegie (Bia Cung)', 'dac-nhan-tam-dale-carnegie-bia-cung-tiki', 'SCR-T-080',
     'Dac Nhan Tam - Cuon sach kinh dien ban chay nhat moi thoi dai ve nghe thuat doi nhan xu the.',
     108000, 135000, 'books-stationery', 'NXB Tre', 'bookworm', 5000, 1200000, 0, 0, 0, true,
     ARRAY['https://salt.tikicdn.com/cache/280x280/ts/product/df/7d/da/d340edda2b0eacb7ddc47537cddb5e08.jpg']),
    ('Nha Gia Kim - Paulo Coelho (Tai Ban 2024)', 'nha-gia-kim-paulo-coelho-tai-ban-tiki', 'SCR-T-081',
     'Nha Gia Kim - Tieu thuyet ban chay nhat the gioi, hanh trinh theo duoi uoc mo.',
     79000, 99000, 'books-stationery', 'NXB Hoi Nha Van', 'bookworm', 3000, 890000, 0, 0, 0, true,
     ARRAY['https://salt.tikicdn.com/cache/280x280/ts/product/45/3b/fc/nha-gia-kim.jpg']),
    ('Atomic Habits - James Clear (Ban Tieng Viet)', 'atomic-habits-james-clear-tieng-viet-tiki', 'SCR-T-082',
     'Atomic Habits - Thay Doi Ti Hon Hieu Qua Bat Ngo. Cuon sach ve xay dung thoi quen tot.',
     149000, 189000, 'books-stationery', 'NXB The Gioi', 'bookworm', 4000, 780000, 0, 0, 0, true,
     ARRAY['https://salt.tikicdn.com/cache/280x280/ts/product/22/cb/a9/atomic-habits-vn.jpg']),
    ('Sapiens - Luoc Su Loai Nguoi - Yuval Noah Harari', 'sapiens-luoc-su-loai-nguoi-tiki', 'SCR-T-083',
     'Sapiens - Luoc su loai nguoi, hanh trinh 70000 nam cua Homo Sapiens tu dong co den hien dai.',
     209000, 269000, 'books-stationery', 'NXB The Gioi', 'bookworm', 2000, 340000, 0, 0, 0, false,
     ARRAY['https://salt.tikicdn.com/cache/280x280/ts/product/sapiens-vn.jpg']),
    ('Tuoi Tre Dang Gia Bao Nhieu - Rosie Nguyen', 'tuoi-tre-dang-gia-bao-nhieu-rosie-tiki', 'SCR-T-084',
     'Tuoi Tre Dang Gia Bao Nhieu cua Rosie Nguyen - Cam nang cho ban tre Viet.',
     75000, 95000, 'books-stationery', 'NXB Hoi Nha Van', 'bookworm', 3000, 560000, 0, 0, 0, false,
     ARRAY['https://salt.tikicdn.com/cache/280x280/ts/product/tuoi-tre-dang-gia.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('books-stationery'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('bookworm'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ========== KHAC (Misc: default category products) ==========

FOR rec IN
  SELECT * FROM (VALUES
    ('Binh Giu Nhiet Stanley Classic 1.9L', 'binh-giu-nhiet-stanley-classic-1-9l-shopee', 'SCR-S-090',
     'Binh giu nhiet Stanley Classic 1.9L, giu nong 24h, giu lanh 120h, thep khong gi.',
     1290000, 1590000, 'kitchen-appliances', 'Stanley', 'gourmetshop', 800, 67000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/stanley-classic.jpg']),
    ('Balo Laptop Tomtoc Premium H73 15.6 inch', 'balo-laptop-tomtoc-premium-h73-shopee', 'SCR-S-091',
     'Balo Tomtoc Premium H73 bao ve laptop 15.6 inch, chong nuoc, nhieu ngan, thiet ke hien dai.',
     1190000, 1490000, 'bags', 'Tomtoc', 'fashionhub', 600, 34000, 0, 0, 0, false,
     ARRAY['https://tomtoc.com/media/catalog/balo-tomtoc-h73.jpg']),
    ('May Massage Cam Tay Xiaomi Yunmai Pro', 'may-massage-cam-tay-xiaomi-yunmai-pro-shopee', 'SCR-S-092',
     'May massage cam tay Xiaomi Yunmai Pro, 4 dau massage, 5 toc do, pin 2600mAh, giam dau co.',
     1190000, 1490000, 'personal-care', 'Xiaomi', 'beautybox', 500, 45000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/xiaomi-yunmai.jpg']),
    ('Bo Do Choi LEGO City Space 60349', 'bo-do-choi-lego-city-space-60349-tiki', 'SCR-T-093',
     'Bo LEGO City Space 60349, 500+ manh ghep, tram vu tru mat trang, cho be tu 6 tuoi.',
     690000, 850000, 'toys-games', 'LEGO', 'kiddieland', 300, 23000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/lego-city-space.jpg']),
    ('Thuc An Cho Cho Royal Canin Medium Adult 10kg', 'thuc-an-cho-cho-royal-canin-medium-10kg-tiki', 'SCR-T-094',
     'Thuc an cho cho Royal Canin Medium Adult 10kg, cho cho truong thanh 11-25kg, dinh duong can doi.',
     1090000, 1290000, 'dog-food', 'Royal Canin', 'petlovers', 400, 56000, 0, 0, 0, false,
     ARRAY['https://cdn.tgdd.vn/Products/Images/royal-canin-medium.jpg'])
  ) AS t(name, slug, sku, description, price_vnd, compare_price_vnd, cat_slug, brand, shop_slug, qty, sold, reviews, rating, views, featured, images)
LOOP
  v_cat_id := get_cat(rec.cat_slug);
  v_brand_id := get_brand_or_create(rec.brand);
  v_shop_id := get_shop(rec.shop_slug);
  IF v_cat_id IS NULL THEN v_cat_id := get_cat('home-kitchen'); END IF;
  IF v_shop_id IS NULL THEN v_shop_id := get_shop('homestyle'); END IF;

  INSERT INTO products (id, name, slug, sku, description, short_description, price, compare_at_price, cost_price, currency, quantity, low_stock_threshold, status, is_featured, is_digital, requires_shipping, is_taxable, average_rating, total_reviews, total_sold, view_count, category_id, shop_id, brand_id, is_deleted, created_at, updated_at)
  VALUES (gen_random_uuid(), rec.name, rec.slug, rec.sku, rec.description, LEFT(rec.description, 200),
    rec.price_vnd / 25000.0, rec.compare_price_vnd / 25000.0, rec.price_vnd * 0.6 / 25000.0,
    'USD', rec.qty, 10, 'ACTIVE', rec.featured, false, true, true, 0, 0, rec.sold, rec.sold * 5,
    v_cat_id, v_shop_id, v_brand_id, false, NOW() - (random() * interval '90 days'), NOW())
  RETURNING id INTO v_pid;

  v_idx := 0;
  FOREACH v_img_url IN ARRAY rec.images LOOP
    INSERT INTO product_images (id, product_id, url, thumbnail_url, alt_text, sort_order, is_primary, is_deleted, created_at, updated_at)
    VALUES (gen_random_uuid(), v_pid, v_img_url, v_img_url, rec.name, v_idx, (v_idx = 0), false, NOW(), NOW());
    v_idx := v_idx + 1;
  END LOOP;
END LOOP;

-- ─── 4. Generate reviews for all products ──────────────────────────────────
RAISE NOTICE 'Generating reviews...';

INSERT INTO reviews (id, product_id, user_id, rating, title, comment, is_verified_purchase, is_approved, is_featured, helpful_count, is_deleted, created_at, updated_at)
SELECT
  gen_random_uuid(),
  p.id,
  u.id,
  (3 + floor(random() * 3))::int,  -- 3-5 stars
  CASE (floor(random() * 8))::int
    WHEN 0 THEN 'San pham rat tot'
    WHEN 1 THEN 'Chat luong tuyet voi'
    WHEN 2 THEN 'Giao hang nhanh'
    WHEN 3 THEN 'Dung nhu mo ta'
    WHEN 4 THEN 'Gia hop ly'
    WHEN 5 THEN 'Se mua lai'
    WHEN 6 THEN 'Hang chinh hang'
    ELSE 'Hai long voi san pham'
  END,
  CASE (floor(random() * 12))::int
    WHEN 0 THEN 'San pham chinh hang, dong goi can than, giao hang nhanh. Rat hai long!'
    WHEN 1 THEN 'Chat luong tot, dung nhu mo ta tren Shopee. Se ung ho shop tiep.'
    WHEN 2 THEN 'Mua duoc gia tot trong dot sale, ship nhanh 2 ngay. Recommend cho moi nguoi.'
    WHEN 3 THEN 'Dung roi, hang dep lam. Shop gui hang can than, bao bi ky luong.'
    WHEN 4 THEN 'Da mua 2 lan, lan nao chat luong cung tot. Gia ca hop ly nhat thi truong.'
    WHEN 5 THEN 'Giao dung hen, san pham giong hinh, se gioi thieu ban be mua.'
    WHEN 6 THEN 'Hang chinh hang 100%, co tem nhan chinh hang day du. An tam su dung.'
    WHEN 7 THEN 'Chat luong vuot mong doi voi gia tien nay. Danh gia 5 sao!'
    WHEN 8 THEN 'Shop tu van nhiet tinh, giai dap thac mac nhanh chong. Se quay lai!'
    WHEN 9 THEN 'Moi su dung duoc 1 tuan, rat on dinh. Chua thay loi gi.'
    WHEN 10 THEN 'Gia re hon mua o cua hang, ma chat luong tuong duong. Rat dang mua!'
    ELSE 'Tot lam, se ung ho shop dai dai. Cam on shop!'
  END,
  random() > 0.3,  -- 70% verified
  true,
  false, -- is_featured
  floor(random() * 50)::int,
  false,
  NOW() - (random() * interval '60 days'),
  NOW()
FROM products p
CROSS JOIN LATERAL (
  SELECT id FROM users WHERE role = 'ROLE_CUSTOMER' ORDER BY random() LIMIT (3 + floor(random() * 8))::int
) u
WHERE p.is_deleted = false;

-- ─── 5. Update product stats from reviews ──────────────────────────────────
RAISE NOTICE 'Updating product statistics...';

UPDATE products p SET
  total_reviews = sub.cnt,
  average_rating = sub.avg_r
FROM (
  SELECT product_id, COUNT(*) as cnt, ROUND(AVG(rating)::numeric, 1) as avg_r
  FROM reviews WHERE is_deleted = false AND is_approved = true
  GROUP BY product_id
) sub
WHERE p.id = sub.product_id;

-- ─── 6. Generate recently_viewed for ML training ───────────────────────────
RAISE NOTICE 'Generating recently_viewed data...';

INSERT INTO recently_viewed (user_id, product_id, view_count, last_viewed_at, created_at)
SELECT
  p.id,
  (1 + floor(random() * 10))::int,
  NOW() - (random() * interval '30 days'),
  NOW() - (random() * interval '60 days')
FROM users u
CROSS JOIN LATERAL (
  SELECT id FROM products WHERE is_deleted = false ORDER BY random() LIMIT (5 + floor(random() * 20))::int
) p
WHERE u.role = 'ROLE_CUSTOMER'
ON CONFLICT DO NOTHING;

-- ─── 7. Generate wishlists ─────────────────────────────────────────────────
RAISE NOTICE 'Generating wishlists...';

INSERT INTO wishlists (id, user_id, product_id, is_deleted, created_at, updated_at)
SELECT
  gen_random_uuid(),
  u.id,
  p.id,
  false,
  NOW() - (random() * interval '30 days'),
  NOW()
FROM (SELECT id FROM users WHERE role = 'ROLE_CUSTOMER') u
CROSS JOIN LATERAL (
  SELECT id FROM products WHERE is_deleted = false ORDER BY random() LIMIT (1 + floor(random() * 5))::int
) p
ON CONFLICT (user_id, product_id) DO NOTHING;

-- ─── 8. Generate cart items ────────────────────────────────────────────────
RAISE NOTICE 'Generating cart items...';

-- Ensure carts exist for customers
INSERT INTO carts (id, user_id, total_items, total_amount, discount_amount, is_deleted, created_at, updated_at)
SELECT gen_random_uuid(), id, 0, 0, 0, false, NOW(), NOW()
FROM users WHERE role = 'ROLE_CUSTOMER'
  AND id NOT IN (SELECT user_id FROM carts WHERE is_deleted = false)
ON CONFLICT DO NOTHING;

INSERT INTO cart_items (id, cart_id, product_id, quantity, price, selected, is_deleted, created_at, updated_at)
SELECT
  gen_random_uuid(),
  c.id,
  p.id,
  (1 + floor(random() * 3))::int,
  p.price,
  true,
  false,
  NOW(),
  NOW()
FROM (SELECT id FROM carts WHERE is_deleted = false ORDER BY random() LIMIT 20) c
CROSS JOIN LATERAL (
  SELECT id, price FROM products WHERE is_deleted = false ORDER BY random() LIMIT (1 + floor(random() * 3))::int
) p
ON CONFLICT DO NOTHING;

-- ─── 9. Final verification ─────────────────────────────────────────────────
RAISE NOTICE '=== RESEED COMPLETE ===';

END $$;

-- Show final counts
SELECT 'products' as entity, count(*) FROM products WHERE is_deleted = false UNION ALL
SELECT 'product_images', count(*) FROM product_images WHERE is_deleted = false UNION ALL
SELECT 'reviews', count(*) FROM reviews WHERE is_deleted = false UNION ALL
SELECT 'recently_viewed', count(*) FROM recently_viewed UNION ALL
SELECT 'wishlists', count(*) FROM wishlists WHERE is_deleted = false UNION ALL
SELECT 'cart_items', count(*) FROM cart_items WHERE is_deleted = false
ORDER BY 1;

-- Cleanup helper functions
DROP FUNCTION IF EXISTS get_cat(TEXT);
DROP FUNCTION IF EXISTS get_shop(TEXT);
DROP FUNCTION IF EXISTS get_brand_or_create(TEXT);

COMMIT;
