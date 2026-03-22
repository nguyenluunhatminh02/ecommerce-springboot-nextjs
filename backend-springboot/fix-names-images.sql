-- ============================================================================
-- Fix product names (restore Vietnamese diacritics) and product images
-- ============================================================================

-- First, remove the test "Fix Verification" products
DELETE FROM product_images WHERE product_id IN (SELECT id FROM products WHERE name LIKE 'Fix Verification%');
DELETE FROM products WHERE name LIKE 'Fix Verification%';

-- ============================================================================
-- 1. FIX PRODUCT NAMES - Restore Vietnamese diacritics
-- ============================================================================

-- Phones
UPDATE products SET name = 'Samsung Galaxy S24 Ultra 12GB/256GB - Chính hãng' WHERE sku = 'SCR-S-001';
UPDATE products SET name = 'iPhone 15 Pro Max 256GB - VN/A' WHERE sku = 'SCR-S-002';
UPDATE products SET name = 'Xiaomi 14 Ultra 16GB/512GB - Leica Camera' WHERE sku = 'SCR-S-003';
UPDATE products SET name = 'Samsung Galaxy A55 5G 8GB/128GB' WHERE sku = 'SCR-S-004';
UPDATE products SET name = 'OPPO Find X7 Ultra 16GB/512GB' WHERE sku = 'SCR-S-005';
UPDATE products SET name = 'Realme GT 5 Pro 12GB/256GB' WHERE sku = 'SCR-S-006';
UPDATE products SET name = 'Vivo X100 Pro 12GB/256GB - Camera Zeiss' WHERE sku = 'SCR-S-007';
UPDATE products SET name = 'Xiaomi Redmi Note 13 Pro+ 5G 8GB/256GB' WHERE sku = 'SCR-S-009';
UPDATE products SET name = 'Samsung Galaxy Z Fold5 12GB/256GB' WHERE sku = 'SCR-S-010';
UPDATE products SET name = 'iPhone 15 128GB - VN/A' WHERE sku = 'SCR-T-008';

-- Laptops
UPDATE products SET name = 'Laptop ASUS ROG Strix G16 RTX 4060 - i7/16GB/512GB' WHERE sku = 'SCR-S-013';
UPDATE products SET name = 'HP Pavilion 15 - Ryzen 7/16GB/512GB' WHERE sku = 'SCR-S-015';
UPDATE products SET name = 'Laptop MSI Gaming GF63 Thin - i5/8GB/512GB RTX 4050' WHERE sku = 'SCR-S-016';
UPDATE products SET name = 'MacBook Air M3 13 inch 8GB/256GB - 2024' WHERE sku = 'SCR-T-011';
UPDATE products SET name = 'Laptop Lenovo ThinkPad X1 Carbon Gen 11 - i7/16GB/512GB' WHERE sku = 'SCR-T-012';
UPDATE products SET name = 'Dell XPS 15 9530 - i7/16GB/512GB - OLED 3.5K' WHERE sku = 'SCR-T-014';
UPDATE products SET name = 'MacBook Pro 14 M3 Pro 18GB/512GB - 2024' WHERE sku = 'SCR-T-017';
UPDATE products SET name = 'Acer Nitro 5 AN515 - Ryzen 7/16GB/512GB RTX 4060' WHERE sku = 'SCR-T-018';

-- Men's Fashion
UPDATE products SET name = 'Áo Polo nam cao cấp Owen chất liệu Cotton Bamboo' WHERE sku = 'SCR-S-020';
UPDATE products SET name = 'Quần Jeans nam Routine Slim Fit xanh đen' WHERE sku = 'SCR-S-021';
UPDATE products SET name = 'Áo thun nam Uniqlo AIRism cổ tròn' WHERE sku = 'SCR-S-022';
UPDATE products SET name = 'Giày sneaker nam Nike Air Force 1 ''07 trắng' WHERE sku = 'SCR-S-023';
UPDATE products SET name = 'Áo khoác bomber nam Zara chất liệu Polyester' WHERE sku = 'SCR-S-024';
UPDATE products SET name = 'Quần short nam Adidas Essentials 3-Stripes' WHERE sku = 'SCR-S-025';
UPDATE products SET name = 'Áo sơ mi nam dài tay Việt Tiến Classic Fit' WHERE sku = 'SCR-S-026';
UPDATE products SET name = 'Giày da nam công sở Pierre Cardin PCMFWLG 357' WHERE sku = 'SCR-T-027';

-- Women's Fashion
UPDATE products SET name = 'Váy đầm nữ thiết kế Elise cổ V sang trọng' WHERE sku = 'SCR-S-030';
UPDATE products SET name = 'Áo kiểu nữ IVY moda phối ren tay bồng' WHERE sku = 'SCR-S-031';
UPDATE products SET name = 'Quần jean nữ Levi''s 501 Original Fit' WHERE sku = 'SCR-S-032';
UPDATE products SET name = 'Túi xách nữ Charles & Keith quilted chain' WHERE sku = 'SCR-S-033';
UPDATE products SET name = 'Giày cao gót nữ Juno 7cm mũi nhọn' WHERE sku = 'SCR-S-034';
UPDATE products SET name = 'Set đồ mặc nhà nữ Canifa Cotton 100%' WHERE sku = 'SCR-S-035';

-- Home Appliances
UPDATE products SET name = 'Nồi chiên không dầu Philips HD9252 4.1L' WHERE sku = 'SCR-T-040';
UPDATE products SET name = 'Máy hút bụi Dyson V12 Detect Slim' WHERE sku = 'SCR-T-041';
UPDATE products SET name = 'Nồi cơm điện tử Cuckoo CRP-LHTR0609F 1.08L' WHERE sku = 'SCR-T-042';
UPDATE products SET name = 'Robot hút bụi lau nhà Roborock S8 Pro Ultra' WHERE sku = 'SCR-T-043';
UPDATE products SET name = 'Máy lọc không khí Xiaomi Smart Air Purifier 4' WHERE sku = 'SCR-S-044';
UPDATE products SET name = 'Máy pha cà phê DeLonghi Magnifica S' WHERE sku = 'SCR-T-045';
UPDATE products SET name = 'Quạt điều hoà Midea AC200-19HRB' WHERE sku = 'SCR-S-046';

-- Beauty
UPDATE products SET name = 'Kem chống nắng Anessa Perfect UV Milk SPF50+' WHERE sku = 'SCR-S-050';
UPDATE products SET name = 'Serum The Ordinary Niacinamide 10% + Zinc 1%' WHERE sku = 'SCR-S-051';
UPDATE products SET name = 'Son môi MAC Matte Lipstick - Ruby Woo' WHERE sku = 'SCR-S-052';
UPDATE products SET name = 'Sữa rửa mặt CeraVe Foaming Cleanser 236ml' WHERE sku = 'SCR-T-053';
UPDATE products SET name = 'Kem dưỡng ẩm Laneige Water Sleeping Mask 70ml' WHERE sku = 'SCR-S-054';
UPDATE products SET name = 'Tẩy trang Bioderma Sensibio H2O 500ml' WHERE sku = 'SCR-S-055';

-- Accessories / Electronics
UPDATE products SET name = 'Tai nghe Apple AirPods Pro 2nd Gen USB-C' WHERE sku = 'SCR-S-060';
UPDATE products SET name = 'Đồng hồ thông minh Apple Watch Ultra 2 49mm' WHERE sku = 'SCR-S-061';
UPDATE products SET name = 'Loa Bluetooth JBL Charge 5 chống nước IP67' WHERE sku = 'SCR-S-062';
UPDATE products SET name = 'Chuột gaming Logitech G Pro X Superlight 2' WHERE sku = 'SCR-S-063';
UPDATE products SET name = 'Pin sạc dự phòng Anker PowerCore 26800mAh PD' WHERE sku = 'SCR-S-064';
UPDATE products SET name = 'Bàn phím cơ Keychron K8 Pro RGB Hot-swap' WHERE sku = 'SCR-S-065';

-- Sports
UPDATE products SET name = 'Giày chạy bộ Nike Air Zoom Pegasus 41' WHERE sku = 'SCR-S-070';
UPDATE products SET name = 'Bộ tạ tay cao su Adidas 2x5kg' WHERE sku = 'SCR-S-071';
UPDATE products SET name = 'Thảm tập Yoga TPE 2 lớp 6mm Manduka' WHERE sku = 'SCR-S-072';
UPDATE products SET name = 'Vợt cầu lông Yonex Astrox 88D Pro' WHERE sku = 'SCR-T-073';
UPDATE products SET name = 'Xe đạp thể thao Giant Escape 3 2024' WHERE sku = 'SCR-T-074';

-- Books
UPDATE products SET name = 'Đắc Nhân Tâm - Dale Carnegie (Bìa cứng)' WHERE sku = 'SCR-T-080';
UPDATE products SET name = 'Nhà Giả Kim - Paulo Coelho (Tái bản 2024)' WHERE sku = 'SCR-T-081';
UPDATE products SET name = 'Atomic Habits - James Clear (Bản tiếng Việt)' WHERE sku = 'SCR-T-082';
UPDATE products SET name = 'Sapiens - Lược Sử Loài Người - Yuval Noah Harari' WHERE sku = 'SCR-T-083';
UPDATE products SET name = 'Tuổi Trẻ Đáng Giá Bao Nhiêu - Rosie Nguyễn' WHERE sku = 'SCR-T-084';

-- Others
UPDATE products SET name = 'Bình giữ nhiệt Stanley Classic 1.9L' WHERE sku = 'SCR-S-090';
UPDATE products SET name = 'Balo laptop Tomtoc Premium H73 15.6 inch' WHERE sku = 'SCR-S-091';
UPDATE products SET name = 'Máy massage cầm tay Xiaomi Yunmai Pro Basic' WHERE sku = 'SCR-S-092';
UPDATE products SET name = 'Bộ đồ chơi LEGO City Space 60349' WHERE sku = 'SCR-T-093';
UPDATE products SET name = 'Thức ăn cho chó Royal Canin Medium Adult 10kg' WHERE sku = 'SCR-T-094';


-- ============================================================================
-- 2. FIX PRODUCT IMAGES - Replace loremflickr with real product images
-- ============================================================================

-- Phones
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/a/samsung-galaxy-s24-ultra_1_.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-001') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_3_.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-002') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/x/i/xiaomi-14-ultra.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-003') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/a/samsung-galaxy-a55-5g.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-004') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/o/p/oppo-find-x7-ultra.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-005') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/r/e/realme-gt5-pro.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-006') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/v/i/vivo-x100-pro.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-007') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/x/i/xiaomi-redmi-note-13-pro-plus.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-009') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/s/a/samsung-galaxy-z-fold5_1_.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-010') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15_2_.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-008') AND is_primary = true;

-- Laptops
UPDATE product_images SET url = 'https://dlcdnwebimgs.asus.com/gain/F20E54BD-B454-4CCB-8B58-92F489CA4C0A/w800' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-013') AND is_primary = true;
UPDATE product_images SET url = 'https://ssl-product-images.www8-hp.com/digmedialib/prodimg/lowres/c08909846.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-015') AND is_primary = true;
UPDATE product_images SET url = 'https://asset.msi.com/resize/image/global/product/product_165403841157e7bcc23cfc58b4a0d94bb4dd8f5e33.png62405b165cda29526c702b.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-016') AND is_primary = true;
UPDATE product_images SET url = 'https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/mba13-midnight-select-202402?wid=904&hei=840' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-011') AND is_primary = true;
UPDATE product_images SET url = 'https://p4-ofp.static.pub/fes/cms/2023/06/05/fwhlhbmyqk4wdmdvvqw6y5cl14hkib385816.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-012') AND is_primary = true;
UPDATE product_images SET url = 'https://i.dell.com/is/image/DellContent/content/dam/ss2/product-images/dell-client-products/notebooks/xps-notebooks/xps-15-9530/media-gallery/silver/notebook-xps-15-9530-t-silver-gallery-1.psd?fmt=png-alpha&pscan=auto&scl=1&wid=800' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-014') AND is_primary = true;
UPDATE product_images SET url = 'https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/mbp14-spacegray-select-202310?wid=904&hei=840' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-017') AND is_primary = true;
UPDATE product_images SET url = 'https://images.acer.com/is/image/acer/acer-nitro-5-an515-58-with-fingerprint-black-01-1?$Line-item-lg$' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-018') AND is_primary = true;

-- Men's Fashion
UPDATE product_images SET url = 'https://owen.cdn.vccloud.vn/media/catalog/product/cache/01755bf1108aaa5f790480b8e97b3a2a/a/p/apv231267.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-020') AND is_primary = true;
UPDATE product_images SET url = 'https://routine.vn/media/amasty/webp/catalog/product/cache/465fc98e4342f3daf795fe95f18cdbe6/1/0/10f23dpa012_-_quan_jeans_nam_xanh_dam_-_routine_2_jpg.webp' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-021') AND is_primary = true;
UPDATE product_images SET url = 'https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/455357/item/vngoods_09_455357.jpg?width=494' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-022') AND is_primary = true;
UPDATE product_images SET url = 'https://static.nike.com/a/images/t_PDP_1728_v1/f_auto,q_auto:eco/b7d9211c-26e7-431a-ac24-b0540fb3c00f/air-force-1-07-shoes-WrLlWX.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-023') AND is_primary = true;
UPDATE product_images SET url = 'https://static.zara.net/photos///2024/V/0/2/p/6861/423/800/2/w/800/6861423800_1_1_1.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-024') AND is_primary = true;
UPDATE product_images SET url = 'https://assets.adidas.com/images/w_600,f_auto,q_auto/4b2eb1e0443843b09ed7af1601133aba_9366/Essentials_3-Stripes_Shorts_Black_IC9382_01_laydown.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-025') AND is_primary = true;
UPDATE product_images SET url = 'https://viettien.com.vn/cdn-cgi/image/width=600/uploads/product/2024/06/ao-so-mi-nam-viet-tien-regular-fit-1.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-026') AND is_primary = true;
UPDATE product_images SET url = 'https://product.hstatic.net/1000230642/product/giay-da-nam-pierre-cardin-pcmfwlg357_1_d2c7b34b5e9f4c42a6fc0d25f8def9d5_large.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-027') AND is_primary = true;

-- Women's Fashion
UPDATE product_images SET url = 'https://elise.vn/media/catalog/product/cache/900x/040ec09b1e35df139433887a97daa66f/e/v/evxz2405014-n.webp' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-030') AND is_primary = true;
UPDATE product_images SET url = 'https://ivymoda.com/ig/0/0/ao-kieu-nu-ren-tay-bong-ms-51h5405-9.webp' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-031') AND is_primary = true;
UPDATE product_images SET url = 'https://levi.com.vn/media/catalog/product/1/2/12501-0383_1.jpg?optimize=medium&bg-color=255,255,255&fit=bounds&height=616&width=462' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-032') AND is_primary = true;
UPDATE product_images SET url = 'https://www.charleskeith.com/dw/image/v2/BCWJ_PRD/on/demandware.static/-/Sites-charleskeith-vn-Library/default/dw26bcc03e/images/plp/bags-quilted.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-033') AND is_primary = true;
UPDATE product_images SET url = 'https://juno.vn/cdn/images/product/2024/SD07099_XAD_1.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-034') AND is_primary = true;
UPDATE product_images SET url = 'https://media.canifa.com/Sicommerce/images/11/2023/2PT24S001-SJ821-S-1-u.webp' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-035') AND is_primary = true;

-- Home Appliances
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/1990/234702/philips-hd9252-01-170322-113159-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-040') AND is_primary = true;
UPDATE product_images SET url = 'https://dyson-h.assetsadobe2.com/is/image/content/dam/dyson/images/products/primary/448798-01.png?$responsive$&cropPathE=desktop&fit=stretch,1&wid=800' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-041') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/1940/289289/cuckoo-crp-lhtr0609f-151222-031254-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-042') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/12685/303003/roborock-s8-pro-ultra-trang-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-043') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/12167/262498/xiaomi-smart-air-purifier-4-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-044') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/1988/225625/delonghi-ecam250-33-tb-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-045') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/1992/249684/midea-ac200-19hrb-thumb-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-046') AND is_primary = true;

-- Beauty
UPDATE product_images SET url = 'https://product.hstatic.net/200000551679/product/anessa_perfect_uv_sunscreen_skincare_milk_n_spf50_pa_60ml_1_4c6a02f1b31f472f91c5dd51b3a83f0c_grande.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-050') AND is_primary = true;
UPDATE product_images SET url = 'https://theordinary.com/dw/image/v2/BFKJ_PRD/on/demandware.static/-/Sites-deciem-Library/default/dw4f4e73dd/products/The-Ordinary/Niacinamide-10-Zinc-1/QUENCH-1-TONiacinamide10Zinc1-30ml-Packshot.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-051') AND is_primary = true;
UPDATE product_images SET url = 'https://sdcdn.io/mac/vn/mac_sku_M2LP01_1x1_0.png?width=600' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-052') AND is_primary = true;
UPDATE product_images SET url = 'https://www.cerave.com/-/media/project/loreal/brand-sites/cerave/americas/us/products-v3/foaming-facial-cleanser/700x875/foaming-facial-cleanser-702x875.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-053') AND is_primary = true;
UPDATE product_images SET url = 'https://www.laneige.com/content/dam/laneige/kr/en/skincare/cream/water-sleeping-mask/Water-Sleeping-Mask-70ml-Package.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-054') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/8073/224537/bioderma-sensibio-h2o-500ml-224537-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-055') AND is_primary = true;

-- Accessories / Electronics
UPDATE product_images SET url = 'https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/MTJV3?wid=572&hei=572&fmt=jpeg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-060') AND is_primary = true;
UPDATE product_images SET url = 'https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/MQDY3ref_FV98_VW_34FR+watch-49-titanium-702702_VW_34FR?wid=750&hei=712' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-061') AND is_primary = true;
UPDATE product_images SET url = 'https://www.jbl.com/dw/image/v2/AAUJ_PRD/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw28e43416/JBL_CHARGE5_HERO_BLUE_0077_x1.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-062') AND is_primary = true;
UPDATE product_images SET url = 'https://resource.logitechg.com/w_692,c_lpad,ar_4:3,q_auto,f_auto,dpr_1.0/d_transparent.gif/content/dam/gaming/en/products/pro-x2-lightspeed/gallery/pro-x2-lightspeed-gaming-mouse-gallery-1-white.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-063') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/57/239747/anker-powercore-26800mah-a1277-den-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-064') AND is_primary = true;
UPDATE product_images SET url = 'https://www.keychron.com/cdn/shop/files/Keychron-K8-Pro-wireless-mechanical-keyboard-QMK-VIA-hot-swappable-RGB-backlight-Gateron-G-Pro-brown-switch.jpg?v=1690518289&width=600' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-065') AND is_primary = true;

-- Sports
UPDATE product_images SET url = 'https://static.nike.com/a/images/t_PDP_1728_v1/f_auto,q_auto:eco/cbb0d81c-71d4-4e67-822d-f3e0c7be9e84/pegasus-41-road-running-shoes-Rp2GGv.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-070') AND is_primary = true;
UPDATE product_images SET url = 'https://assets.adidas.com/images/w_600,f_auto,q_auto/01c1bc7cbb3940f4939daf1400b3e98e_9366/Neoprene_Dumbbell_5kg_Pair_Black_ADWT-10025.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-071') AND is_primary = true;
UPDATE product_images SET url = 'https://www.manduka.com/dw/image/v2/ABKL_PRD/on/demandware.static/-/Sites-manduka-master/default/dw3c1d6b5e/images/products/141023/141023_Thunder_A.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-072') AND is_primary = true;
UPDATE product_images SET url = 'https://www.yonex.com/media/catalog/product/a/s/astrox88dpro_4_nf.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-073') AND is_primary = true;
UPDATE product_images SET url = 'https://www.giant-bicycles.com/cdn-cgi/image/format=auto,quality=85,width=800/https://dgassets-v2.giant-bicycles.com/image/upload/f_auto,q_auto/v1717632067/Bikes/escape-3-2025/MY25Escape3_ColorA.png' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-074') AND is_primary = true;

-- Books
UPDATE product_images SET url = 'https://cdn0.fahasa.com/media/catalog/product/d/a/dac-nhan-tam-bia-cung-2023.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-080') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn0.fahasa.com/media/catalog/product/n/h/nha-gia-kim-tai-ban-2020.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-081') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn0.fahasa.com/media/catalog/product/a/t/atomic-habits.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-082') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn0.fahasa.com/media/catalog/product/s/a/sapiens-luoc-su-loai-nguoi.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-083') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn0.fahasa.com/media/catalog/product/t/u/tuoi-tre-dang-gia-bao-nhieu.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-084') AND is_primary = true;

-- Others
UPDATE product_images SET url = 'https://www.stanley1913.com/cdn/shop/files/10-07933-052-H1_1024x.png?v=1693329704' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-090') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tomtoc.com/cdn/resource/product/h73-e03d/tomtoc-h73-premium-laptop-backpack-1.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-091') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.tgdd.vn/Products/Images/2686/253826/xiaomi-yunmai-pro-basic-600x600.jpg' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-S-092') AND is_primary = true;
UPDATE product_images SET url = 'https://www.lego.com/cdn/cs/set/assets/bltff85a1b8ba66f10c/60349.png?format=png&width=600' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-093') AND is_primary = true;
UPDATE product_images SET url = 'https://cdn.royalcanin.com/product-images/MEDIUM-ADULT-BHN18-PACKSHOT-B1.png?auto=compress,format&w=600' WHERE product_id = (SELECT id FROM products WHERE sku = 'SCR-T-094') AND is_primary = true;

-- ============================================================================
-- 3. Also update the product descriptions to have diacritics
-- ============================================================================

UPDATE products SET description = 'Samsung Galaxy S24 Ultra với chip Snapdragon 8 Gen 3, camera 200MP, S-Pen tích hợp', short_description = 'Samsung Galaxy S24 Ultra 12GB/256GB chính hãng' WHERE sku = 'SCR-S-001';
UPDATE products SET description = 'iPhone 15 Pro Max với chip A17 Pro, camera 48MP, USB-C, thiết kế titanium', short_description = 'iPhone 15 Pro Max 256GB chính hãng VN/A' WHERE sku = 'SCR-S-002';
UPDATE products SET description = 'Xiaomi 14 Ultra với Leica Summit Lens, Snapdragon 8 Gen 3, sạc nhanh 90W', short_description = 'Xiaomi 14 Ultra 16GB/512GB Leica Camera' WHERE sku = 'SCR-S-003';
UPDATE products SET description = 'Áo Polo nam Owen chất liệu Cotton Bamboo thoáng mát, form Regular Fit', short_description = 'Áo Polo nam cao cấp Owen Cotton Bamboo' WHERE sku = 'SCR-S-020';
UPDATE products SET description = 'Quần Jeans nam Routine form Slim Fit, chất liệu denim co giãn thoải mái', short_description = 'Quần Jeans nam Routine Slim Fit' WHERE sku = 'SCR-S-021';
UPDATE products SET description = 'Áo thun nam Uniqlo AIRism cổ tròn, chất liệu thoáng khí, mát mẻ phù hợp mùa hè', short_description = 'Áo thun nam Uniqlo AIRism cổ tròn' WHERE sku = 'SCR-S-022';
UPDATE products SET description = 'Máy hút bụi không dây Dyson V12 Detect Slim với laser phát hiện bụi mịn', short_description = 'Máy hút bụi Dyson V12 Detect Slim không dây' WHERE sku = 'SCR-T-041';
UPDATE products SET description = 'Nồi chiên không dầu Philips 4.1L, công nghệ Rapid Air, 7 chế độ nấu', short_description = 'Nồi chiên không dầu Philips HD9252 4.1L' WHERE sku = 'SCR-T-040';
UPDATE products SET description = 'Kem chống nắng Anessa SPF50+ PA++++, công nghệ Auto Booster UV, chống nước', short_description = 'Kem chống nắng Anessa Perfect UV Milk SPF50+' WHERE sku = 'SCR-S-050';
UPDATE products SET description = 'Serum The Ordinary Niacinamide 10% + Zinc 1% giúp kiểm soát dầu, se khít lỗ chân lông', short_description = 'Serum The Ordinary Niacinamide 10% + Zinc 1%' WHERE sku = 'SCR-S-051';
UPDATE products SET description = 'Giày chạy bộ Nike Pegasus 41 với đệm React và Zoom Air, siêu nhẹ, thoáng khí', short_description = 'Giày chạy bộ Nike Air Zoom Pegasus 41' WHERE sku = 'SCR-S-070';
UPDATE products SET description = 'Bộ tạ tay cao su Adidas 2x5kg, chất liệu neoprene cao cấp, phù hợp tập tại nhà', short_description = 'Bộ tạ tay cao su Adidas 2x5kg' WHERE sku = 'SCR-S-071';
UPDATE products SET description = 'Đắc Nhân Tâm - Cuốn sách kinh điển bán chạy nhất mọi thời đại của Dale Carnegie', short_description = 'Đắc Nhân Tâm - Dale Carnegie (Bìa cứng)' WHERE sku = 'SCR-T-080';
UPDATE products SET description = 'Nhà Giả Kim - Tác phẩm kinh điển của Paulo Coelho, tái bản 2024', short_description = 'Nhà Giả Kim - Paulo Coelho' WHERE sku = 'SCR-T-081';
UPDATE products SET description = 'Tai nghe AirPods Pro 2 với chip H2, chống ồn chủ động, Adaptive Audio, USB-C', short_description = 'Apple AirPods Pro 2nd Gen USB-C' WHERE sku = 'SCR-S-060';
UPDATE products SET description = 'Apple Watch Ultra 2 49mm, chip S9, màn hình sáng nhất, pin 36 giờ', short_description = 'Apple Watch Ultra 2 49mm' WHERE sku = 'SCR-S-061';
UPDATE products SET description = 'Váy đầm Elise thiết kế cổ V, chất liệu Silk, phù hợp dự tiệc', short_description = 'Váy đầm nữ Elise cổ V sang trọng' WHERE sku = 'SCR-S-030';
UPDATE products SET description = 'MacBook Air M3 chip mới nhất, màn hình Liquid Retina, pin 18 giờ', short_description = 'MacBook Air M3 13 inch 8GB/256GB' WHERE sku = 'SCR-T-011';
UPDATE products SET description = 'Robot hút bụi lau nhà Roborock S8 Pro Ultra với trạm tự giặt khăn, sấy nóng', short_description = 'Robot Roborock S8 Pro Ultra' WHERE sku = 'SCR-T-043';
UPDATE products SET description = 'Loa Bluetooth JBL Charge 5 chống nước IP67, pin 20 giờ, PartyBoost', short_description = 'Loa JBL Charge 5 chống nước IP67' WHERE sku = 'SCR-S-062';
