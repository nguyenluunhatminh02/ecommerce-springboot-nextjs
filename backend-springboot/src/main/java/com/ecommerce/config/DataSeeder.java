package com.ecommerce.config;

import com.ecommerce.entity.*;
import com.ecommerce.enums.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ShopRepository shopRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final BannerRepository bannerRepository;
    private final BlogCategoryRepository blogCategoryRepository;
    private final BlogPostRepository blogPostRepository;
    private final NotificationRepository notificationRepository;
    private final WishlistRepository wishlistRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42);

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Normalizing catalog and ensuring category coverage...");
            List<Category> categories = categoryRepository.findAll();
            normalizeSeededCatalog(categories);
            ensureRootCategoryCoverage(
                categories,
                brandRepository.findAll(),
                shopRepository.findAll()
            );
            return;
        }

        log.info("========== SEEDING DATABASE ==========");

        List<User> users = seedUsers();
        List<Category> categories = seedCategories();
        List<Brand> brands = seedBrands();
        List<Shop> shops = seedShops(users);
        List<Product> products = seedProducts(categories, brands, shops);
        seedProductImages(products);
        seedAddresses(users);
        seedOrders(users, shops, products);
        seedReviews(users, products);
        seedCoupons(shops);
        seedBanners();
        seedBlogPosts(users);
        seedNotifications(users);
        seedWishlists(users, products);

        log.info("========== SEEDING COMPLETE ==========");
    }

    // ======================== USERS ========================

    private List<User> seedUsers() {
        log.info("Seeding users...");
        List<User> users = new ArrayList<>();

        // Admin users
        users.add(createUser("admin@ecommerce.com", "Admin123!", "Admin", "System", Role.ROLE_ADMIN, "0901000000"));
        users.add(createUser("superadmin@ecommerce.com", "Admin123!", "Super", "Admin", Role.ROLE_SUPER_ADMIN, "0901000001"));

        // 15 Sellers
        String[][] sellers = {
            {"Nguyen", "Van A"}, {"Tran", "Thi B"}, {"Le", "Van C"}, {"Pham", "Minh D"},
            {"Hoang", "Duc E"}, {"Vu", "Thi F"}, {"Dang", "Van G"}, {"Bui", "Thi H"},
            {"Do", "Quoc I"}, {"Ngo", "Thi J"}, {"Dinh", "Van K"}, {"Ly", "Thi L"},
            {"Truong", "Van M"}, {"Cao", "Thi N"}, {"Duong", "Van O"}
        };
        for (int i = 0; i < sellers.length; i++) {
            users.add(createUser("seller" + (i + 1) + "@ecommerce.com", "Seller123!",
                sellers[i][0], sellers[i][1], Role.ROLE_SELLER, "090200000" + i));
        }

        // 50 Customers
        String[][] customers = {
            {"Minh", "Nguyen"}, {"Hoa", "Tran"}, {"Duc", "Le"}, {"Lan", "Pham"},
            {"Tuan", "Hoang"}, {"Mai", "Vu"}, {"Hung", "Dang"}, {"Linh", "Bui"},
            {"Khanh", "Do"}, {"Thu", "Ngo"}, {"Long", "Dinh"}, {"Nga", "Ly"},
            {"Phong", "Truong"}, {"Hanh", "Cao"}, {"Duy", "Duong"}, {"Yen", "Lam"},
            {"Hieu", "Ha"}, {"Trang", "Vo"}, {"Son", "Trinh"}, {"Loan", "Tang"},
            {"Tai", "Luong"}, {"Thao", "Ma"}, {"Binh", "Chau"}, {"Huong", "Tong"},
            {"Cuong", "Bach"}, {"Nhung", "Luu"}, {"Dat", "Quach"}, {"Phuong", "Vuong"},
            {"Nam", "To"}, {"Van", "Thai"}, {"Anh", "Nghiem"}, {"Quynh", "Doan"},
            {"Thanh", "Trinh"}, {"Huy", "Lam"}, {"Thi", "Phan"}, {"Khoa", "Ha"},
            {"Nhi", "Dam"}, {"Tien", "Huynh"}, {"Vy", "Mac"}, {"Khang", "Au"},
            {"Ha", "Chu"}, {"Linh", "Tieu"}, {"Quang", "Su"}, {"Uyen", "Luc"},
            {"An", "Kieu"}, {"Bao", "Nhan"}, {"Chi", "Tu"}, {"Dan", "Phung"},
            {"Em", "Quang"}, {"Giang", "Trieu"}
        };
        for (int i = 0; i < customers.length; i++) {
            users.add(createUser("customer" + (i + 1) + "@gmail.com", "Customer123!",
                customers[i][0], customers[i][1], Role.ROLE_CUSTOMER, "090300" + String.format("%04d", i)));
        }

        List<User> savedUsers = userRepository.saveAll(users);
        log.info("Seeded {} users (2 admin, {} sellers, {} customers)", savedUsers.size(), sellers.length, customers.length);
        return savedUsers;
    }

    private User createUser(String email, String password, String firstName, String lastName, Role role, String phone) {
        return User.builder()
            .email(email)
            .password(passwordEncoder.encode(password))
            .firstName(firstName)
            .lastName(lastName)
            .phone(phone)
            .role(role)
            .authProvider(AuthProvider.LOCAL)
            .isEmailVerified(true)
            .isPhoneVerified(role != Role.ROLE_CUSTOMER || random.nextBoolean())
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();
    }

    // ======================== CATEGORIES ========================

    private List<Category> seedCategories() {
        log.info("Seeding categories...");
        List<Category> all = new ArrayList<>();

        String[][] categoryData = {
            {"Electronics", "Smartphones", "Laptops", "Tablets", "Headphones", "Cameras", "Smartwatches", "Speakers", "Gaming Consoles"},
            {"Fashion", "Men's Clothing", "Women's Clothing", "Shoes", "Accessories", "Jewelry", "Bags", "Underwear"},
            {"Home & Kitchen", "Furniture", "Kitchen Appliances", "Home Decor", "Bedding", "Lighting", "Storage", "Cleaning"},
            {"Sports & Outdoors", "Fitness Equipment", "Camping Gear", "Cycling", "Running", "Yoga", "Swimming", "Team Sports"},
            {"Beauty & Health", "Skincare", "Makeup", "Hair Care", "Supplements", "Personal Care", "Perfumes", "Medical Devices"},
            {"Books & Stationery", "Fiction", "Non-Fiction", "Textbooks", "Notebooks", "Art Supplies", "Office Supplies"},
            {"Toys & Games", "Board Games", "Action Figures", "Puzzles", "Educational Toys", "Dolls", "Outdoor Toys"},
            {"Automotive", "Car Electronics", "Car Care", "Interior Accessories", "Exterior Parts", "Tools", "Tires"},
            {"Food & Beverages", "Snacks", "Coffee & Tea", "Organic Food", "Dried Fruits", "Sauces", "Beverages"},
            {"Baby & Kids", "Baby Clothing", "Diapers", "Baby Toys", "Strollers", "Feeding", "Nursery"},
            {"Pet Supplies", "Dog Food", "Cat Food", "Pet Accessories", "Pet Toys", "Aquarium", "Pet Health"},
            {"Garden & Outdoor", "Plants", "Garden Tools", "Outdoor Furniture", "Grills", "Irrigation", "Pest Control"}
        };

        for (int idx = 0; idx < categoryData.length; idx++) {
            String[] catGroup = categoryData[idx];
            Category parent = Category.builder()
                .name(catGroup[0])
                .slug(slugify(catGroup[0]))
                .description("Discover the best " + catGroup[0].toLowerCase() + " products at amazing prices")
                .imageUrl("https://picsum.photos/seed/cat-" + idx + "/400/300")
                .level(0)
                .isActive(true)
                .isFeatured(idx < 6)
                .sortOrder(idx)
                .build();
            parent = categoryRepository.save(parent);
            all.add(parent);

            for (int i = 1; i < catGroup.length; i++) {
                Category child = Category.builder()
                    .name(catGroup[i])
                    .slug(slugify(catGroup[i]))
                    .description(catGroup[i] + " - Premium " + catGroup[0] + " collection")
                    .imageUrl("https://picsum.photos/seed/subcat-" + idx + "-" + i + "/400/300")
                    .parent(parent)
                    .level(1)
                    .isActive(true)
                    .isFeatured(i <= 3)
                    .sortOrder(i)
                    .build();
                child = categoryRepository.save(child);
                all.add(child);
            }
        }

        log.info("Seeded {} categories ({} parent + {} sub)", all.size(), categoryData.length, all.size() - categoryData.length);
        return all;
    }

    // ======================== BRANDS ========================

    private List<Brand> seedBrands() {
        log.info("Seeding brands...");
        String[][] brandData = {
            {"Apple", "Premium electronics and devices", "https://logo.clearbit.com/apple.com"},
            {"Samsung", "Innovation for a connected world", "https://logo.clearbit.com/samsung.com"},
            {"Sony", "Be moved - electronics and entertainment", "https://logo.clearbit.com/sony.com"},
            {"Nike", "Just do it - sports and fitness", "https://logo.clearbit.com/nike.com"},
            {"Adidas", "Impossible is nothing", "https://logo.clearbit.com/adidas.com"},
            {"IKEA", "Affordable home furnishing solutions", "https://logo.clearbit.com/ikea.com"},
            {"Uniqlo", "Made for all - casual wear", "https://logo.clearbit.com/uniqlo.com"},
            {"L'Oréal", "Because you are worth it", "https://logo.clearbit.com/loreal.com"},
            {"Canon", "Delighting you always - imaging", "https://logo.clearbit.com/canon.com"},
            {"Bosch", "Invented for life - technology", "https://logo.clearbit.com/bosch.com"},
            {"Dyson", "Re-thinking everything", "https://logo.clearbit.com/dyson.com"},
            {"Xiaomi", "Innovation for everyone", "https://logo.clearbit.com/xiaomi.com"},
            {"LG", "Life is good - electronics", "https://logo.clearbit.com/lg.com"},
            {"Asus", "In search of incredible", "https://logo.clearbit.com/asus.com"},
            {"Dell", "Technologies that drive human progress", "https://logo.clearbit.com/dell.com"},
            {"Lenovo", "Smarter technology for all", "https://logo.clearbit.com/lenovo.com"},
            {"Panasonic", "A better life, a better world", "https://logo.clearbit.com/panasonic.com"},
            {"Philips", "Innovation and you", "https://logo.clearbit.com/philips.com"},
            {"Zara", "Fast fashion for everyone", "https://logo.clearbit.com/zara.com"},
            {"H&M", "Fashion and quality at the best price", "https://logo.clearbit.com/hm.com"},
            {"Gucci", "Italian luxury fashion house", "https://logo.clearbit.com/gucci.com"},
            {"North Face", "Never stop exploring", "https://logo.clearbit.com/thenorthface.com"},
            {"Puma", "Forever faster", "https://logo.clearbit.com/puma.com"},
            {"New Balance", "Fearlessly independent since 1906", "https://logo.clearbit.com/newbalance.com"},
            {"JBL", "Dare to listen", "https://logo.clearbit.com/jbl.com"},
            {"Logitech", "Designed to move you", "https://logo.clearbit.com/logitech.com"},
            {"Intel", "Driving innovation and technology", "https://logo.clearbit.com/intel.com"},
            {"AMD", "Together we advance", "https://logo.clearbit.com/amd.com"},
            {"MSI", "True Gaming - computing", "https://logo.clearbit.com/msi.com"},
            {"Razer", "For gamers by gamers", "https://logo.clearbit.com/razer.com"}
        };

        List<Brand> brands = new ArrayList<>();
        for (int i = 0; i < brandData.length; i++) {
            brands.add(Brand.builder()
                .name(brandData[i][0])
                .slug(slugify(brandData[i][0]))
                .description(brandData[i][1])
                .logoUrl(brandData[i][2])
                .isActive(true)
                .isFeatured(i < 15)
                .sortOrder(i)
                .build());
        }
        List<Brand> saved = brandRepository.saveAll(brands);
        log.info("Seeded {} brands", saved.size());
        return saved;
    }

    // ======================== SHOPS ========================

    private List<Shop> seedShops(List<User> users) {
        log.info("Seeding shops...");
        String[][] shopData = {
            {"TechWorld", "Premium electronics and gadgets store", "Ho Chi Minh City"},
            {"FashionHub", "Trendy clothing and accessories for all", "Hanoi"},
            {"HomeStyle", "Beautiful home decor and furniture", "Da Nang"},
            {"SportZone", "Sports equipment and activewear", "Ho Chi Minh City"},
            {"BeautyBox", "Skincare, makeup, and beauty essentials", "Hanoi"},
            {"BookWorm", "Books, stationery, and learning materials", "Can Tho"},
            {"KiddieLand", "Toys, games, and kids essentials", "Hai Phong"},
            {"AutoParts Plus", "Car accessories and automotive parts", "Ho Chi Minh City"},
            {"GourmetShop", "Premium food and beverages", "Da Lat"},
            {"BabyParadise", "Everything for babies and kids", "Hanoi"},
            {"GadgetPro", "Latest tech gadgets and accessories", "Ho Chi Minh City"},
            {"StyleVault", "Designer fashion at great prices", "Hanoi"},
            {"GreenGarden", "Plants, garden tools, and outdoor living", "Da Nang"},
            {"PetLovers", "Premium pet food and accessories", "Ho Chi Minh City"},
            {"FitLife", "Fitness and wellness products", "Hanoi"}
        };

        List<Shop> shops = new ArrayList<>();
        List<User> sellers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_SELLER)
            .toList();

        for (int i = 0; i < shopData.length && i < sellers.size(); i++) {
            Shop shop = Shop.builder()
                .user(sellers.get(i))
                .name(shopData[i][0])
                .slug(slugify(shopData[i][0]))
                .description(shopData[i][1])
                .logoUrl("https://picsum.photos/seed/shop-" + i + "/200/200")
                .bannerUrl("https://picsum.photos/seed/shop-banner-" + i + "/1200/400")
                .email(sellers.get(i).getEmail())
                .phone("09" + (10000000 + random.nextInt(90000000)))
                .city(shopData[i][2])
                .country("Vietnam")
                .isActive(true)
                .isVerified(i < 10)
                .isFeatured(i < 6)
                .averageRating(BigDecimal.valueOf(3.5 + random.nextDouble() * 1.5).setScale(2, RoundingMode.HALF_UP))
                .totalProducts(0)
                .totalFollowers(100 + random.nextInt(10000))
                .totalOrders(0L)
                .totalRevenue(BigDecimal.ZERO)
                .commissionRate(BigDecimal.valueOf(3.0 + random.nextDouble() * 7.0).setScale(2, RoundingMode.HALF_UP))
                .build();
            shops.add(shop);
        }

        List<Shop> saved = shopRepository.saveAll(shops);
        log.info("Seeded {} shops", saved.size());
        return saved;
    }

    // ======================== PRODUCTS ========================

    private List<Product> seedProducts(List<Category> categories, List<Brand> brands, List<Shop> shops) {
        log.info("Seeding products...");
        List<Product> products = new ArrayList<>();

        Map<String, List<Category>> subcatByParent = new LinkedHashMap<>();
        for (Category c : categories) {
            if (c.getLevel() == 1 && c.getParent() != null) {
                subcatByParent.computeIfAbsent(c.getParent().getName(), k -> new ArrayList<>()).add(c);
            }
        }

        // Electronics products (30)
        String[][] electronicsProducts = {
            {"iPhone 15 Pro Max 256GB", "The most advanced iPhone ever with titanium design and A17 Pro chip", "1199", "1499"},
            {"Samsung Galaxy S24 Ultra", "Next-gen AI phone with S Pen and 200MP camera", "1099", "1399"},
            {"MacBook Pro 14 M3 Pro", "Pro laptop with M3 Pro chip delivers extraordinary performance", "1999", "2499"},
            {"iPad Air M2 2024", "Supercharged by M2 chip, redesigned for versatility", "599", "799"},
            {"Sony WH-1000XM5", "Industry-leading noise cancelling wireless headphones", "349", "399"},
            {"Canon EOS R6 Mark II", "Full-frame mirrorless camera for photo and video", "2299", "2499"},
            {"Apple Watch Series 9", "The most powerful Apple Watch yet with double tap", "399", "499"},
            {"Samsung Galaxy Tab S9 Ultra", "The premium Android tablet with 14.6 inch AMOLED", "1099", "1199"},
            {"AirPods Pro 2nd Generation", "Adaptive audio with personalized Spatial Audio", "249", "279"},
            {"Dell XPS 15 2024 OLED", "Performance meets portability in stunning 15-inch form", "1299", "1699"},
            {"Lenovo ThinkPad X1 Carbon Gen 11", "Legendary business ultrabook now AI-ready", "1399", "1799"},
            {"Sony Alpha A7 IV", "The do-it-all full-frame mirrorless camera", "2499", "2699"},
            {"Asus ROG Phone 8 Pro", "Ultimate gaming smartphone with AirTrigger 7", "999", "1199"},
            {"Xiaomi 14 Ultra", "Leica-powered photography flagship phone", "899", "1099"},
            {"Bose QuietComfort Ultra Headphones", "Immersive noise cancelling headphones", "429", "449"},
            {"LG C4 OLED TV 65 inch", "Perfect blacks, infinite contrast OLED TV", "1499", "1799"},
            {"Dyson V15 Detect Absolute", "Intelligent cordless vacuum with laser dust detection", "749", "799"},
            {"Nintendo Switch OLED Model", "Vivid 7-inch OLED screen for gaming", "349", "379"},
            {"Google Pixel 8 Pro", "The best of Google AI in a premium phone", "999", "1099"},
            {"Panasonic Lumix S5 IIX", "Mirrorless camera with phase hybrid AF", "1999", "2199"},
            {"JBL Charge 5 Wi-Fi", "Portable Bluetooth speaker with powerbank", "179", "199"},
            {"Logitech MX Master 3S", "Advanced wireless mouse for productivity", "99", "119"},
            {"Samsung 990 Pro 2TB SSD", "PCIe 4.0 NVMe M.2 solid state drive", "169", "199"},
            {"Razer BlackWidow V4 Pro", "Mechanical gaming keyboard with Razer Green switches", "229", "249"},
            {"MSI GeForce RTX 4070 Ti Super", "Next-gen gaming with DLSS 3 AI rendering", "799", "899"},
            {"Intel Core i9-14900K", "24-core desktop processor for extreme performance", "589", "649"},
            {"Asus ROG Swift PG27AQN", "27 inch 360Hz eSports gaming monitor", "799", "899"},
            {"Sony PlayStation 5 Slim", "Next-gen gaming console with 1TB SSD", "449", "499"},
            {"Meta Quest 3 128GB", "Advanced mixed reality VR headset", "499", "549"},
            {"DJI Air 3", "Dual-camera aerial drone with 46-min flight time", "1099", "1199"}
        };

        // Fashion products (25)
        String[][] fashionProducts = {
            {"Premium Cotton T-Shirt", "Soft breathable 100% organic cotton crew neck tee", "29", "49"},
            {"Slim Fit Stretch Jeans", "Classic slim fit denim with stretch for all-day comfort", "59", "89"},
            {"Running Shoes Ultra Boost 23", "Responsive BOOST cushioning for everyday running", "129", "179"},
            {"Leather Crossbody Bag", "Genuine Italian leather crossbody with adjustable strap", "89", "149"},
            {"18K Gold Plated Necklace", "Premium gold plated stainless steel statement necklace", "39", "69"},
            {"Wool Blend Overcoat", "Elegant double-breasted wool blend winter coat", "199", "299"},
            {"Silk Midi Wrap Dress", "Flowing 100% silk midi dress for elegant occasions", "149", "249"},
            {"Canvas Low-Top Sneakers", "Classic canvas sneakers with rubber sole", "49", "79"},
            {"Polarized Aviator Sunglasses", "UV400 protection titanium frame sunglasses", "59", "99"},
            {"Cashmere Blend Scarf", "Luxuriously soft cashmere blend winter scarf", "79", "129"},
            {"Quick-Dry Athletic Shorts", "Breathable moisture-wicking performance shorts", "34", "54"},
            {"Formal Oxford Dress Shirt", "Wrinkle-free 100% Egyptian cotton dress shirt", "69", "99"},
            {"High-Waist Yoga Leggings", "4-way stretch buttery soft workout leggings", "44", "74"},
            {"Sherpa Lined Denim Jacket", "Classic trucker denim jacket with warm sherpa lining", "89", "139"},
            {"Freshwater Pearl Earrings Set", "Genuine freshwater pearl stud earrings set of 3", "29", "59"},
            {"Merino Wool Sweater", "Premium merino wool crewneck pullover sweater", "89", "119"},
            {"Leather Chelsea Boots", "Handcrafted genuine leather Chelsea boots", "149", "199"},
            {"Linen Summer Shorts", "Relaxed fit pure linen shorts for summer", "39", "59"},
            {"Titanium Wedding Band", "Comfort-fit brushed titanium ring 6mm", "49", "89"},
            {"Waterproof Hiking Backpack 40L", "Durable rip-stop nylon hiking backpack", "79", "129"},
            {"Bamboo Fiber Polo Shirt", "Eco-friendly bamboo blend polo with moisture control", "34", "54"},
            {"Fleece Hoodie Zip-Up", "Heavyweight fleece full-zip hoodie jacket", "59", "89"},
            {"Athletic Compression Socks 6-Pack", "Graduated compression running socks", "24", "39"},
            {"Leather Bifold Wallet", "RFID blocking genuine leather slim wallet", "34", "59"},
            {"Lace Midi Skirt", "Elegant floral lace A-line midi skirt", "49", "79"}
        };

        // Home & Kitchen products (25)
        String[][] homeProducts = {
            {"Modern Scandinavian Coffee Table", "Minimalist oak-finish coffee table with storage", "199", "349"},
            {"Digital Air Fryer 5.8QT", "Touch screen air fryer with 10 preset programs", "89", "129"},
            {"Abstract Canvas Wall Art Set", "3-piece modern abstract canvas prints for living room", "49", "89"},
            {"Bamboo Bed Sheet Set Queen", "Premium 400TC bamboo blend luxury bed sheets", "79", "129"},
            {"LED Smart Desk Lamp", "Touch-control dimmable LED lamp with wireless charging", "39", "59"},
            {"L-Shape Sectional Sofa", "Modern modular L-shape sectional with reversible chaise", "999", "1499"},
            {"Professional Stand Mixer 600W", "6-speed tilt-head stand mixer with 5.5QT bowl", "199", "299"},
            {"Handmade Macrame Wall Hanging", "Bohemian macrame wall art with wooden beads", "29", "59"},
            {"Cooling Gel Memory Foam Pillow 2-Pack", "Ventilated gel-infused memory foam pillows", "49", "79"},
            {"Industrial Pendant Light", "Vintage farmhouse style pendant light fixture", "39", "69"},
            {"Smart Robot Vacuum with Mop", "Laser navigation LiDAR robot vacuum and mop combo", "299", "449"},
            {"15-Bar Espresso Machine", "Semi-automatic espresso and cappuccino maker with steamer", "149", "249"},
            {"Rustic Wood Floating Shelves Set of 3", "Pine wood wall-mounted display shelves", "34", "59"},
            {"Weighted Blanket 15lb Cotton", "Premium cotton weighted blanket for better sleep", "59", "99"},
            {"WiFi RGB LED Strip Lights 10m", "Smart LED strips with app control and music sync", "24", "39"},
            {"Ceramic Non-Stick Cookware Set 12pc", "Healthy ceramic coating pots and pans set", "129", "199"},
            {"Adjustable Standing Desk 48 inch", "Electric sit-stand desk with memory presets", "349", "499"},
            {"HEPA Air Purifier Large Room", "True HEPA H13 filter air purifier 500 sq ft", "149", "199"},
            {"Glass Food Storage Container Set 18pc", "Borosilicate glass containers with bamboo lids", "39", "59"},
            {"Blackout Curtains 84 inch 2-Panel", "Thermal insulated room darkening curtains", "34", "54"},
            {"Stainless Steel Knife Set 15pc", "German steel kitchen knife set with block", "79", "129"},
            {"Smart Doorbell Camera WiFi", "1440p HDR video doorbell with 2-way audio", "99", "149"},
            {"Velvet Accent Chair", "Mid-century modern velvet armchair with gold legs", "249", "349"},
            {"Digital Kitchen Scale", "Precision food scale with tare function 11lb/5kg", "19", "29"},
            {"Portable Countertop Ice Maker", "Self-cleaning bullet ice maker 26lb per day", "99", "149"}
        };

        // Sports & Outdoors (20)
        String[][] sportsProducts = {
            {"Premium Yoga Mat 6mm TPE", "Non-slip eco-friendly TPE exercise mat with carry strap", "29", "49"},
            {"Resistance Bands Set 5-Level", "Latex exercise bands with handles and door anchor", "19", "34"},
            {"4-Person Waterproof Camping Tent", "Double-layer tent with rainfly and vestibule", "149", "229"},
            {"MIPS Cycling Helmet Pro", "Lightweight ventilated road cycling helmet", "79", "129"},
            {"Adjustable Dumbbell Set 52.5lb", "Select-a-weight adjustable dumbbell pair", "249", "349"},
            {"Insulated Water Bottle 32oz", "Vacuum insulated stainless steel water bottle", "24", "39"},
            {"Treadmill with Incline", "Folding electric treadmill with 12 programs", "499", "699"},
            {"Camping Sleeping Bag 0F", "Mummy sleeping bag for cold weather camping", "69", "99"},
            {"Basketball Indoor/Outdoor", "Official size composite leather basketball", "29", "44"},
            {"Swim Goggles Anti-Fog", "UV protection wide-view swimming goggles", "14", "24"},
            {"Foam Roller Set 3-Pack", "High-density EVA foam rollers for recovery", "24", "39"},
            {"Electric Scooter 350W", "Foldable commuter e-scooter 18.6mph range", "399", "549"},
            {"Hiking Poles Carbon Fiber", "Ultralight collapsible trekking poles pair", "39", "69"},
            {"Ab Roller Wheel Pro", "Core exercise wheel with knee pad", "19", "29"},
            {"Table Tennis Paddle Set", "Professional ping pong paddles with 6 balls", "24", "39"},
            {"Compression Arm Sleeves", "UV protection athletic arm sleeves pair", "12", "19"},
            {"Jump Rope Speed Wire", "Adjustable weighted speed jump rope", "14", "24"},
            {"Golf Club Set Complete", "Men's 12-piece golf club set with bag", "299", "449"},
            {"Kayak Inflatable 2-Person", "Portable inflatable tandem kayak with paddles", "299", "399"},
            {"Skateboard Complete 31 inch", "Maple deck pro skateboard with ABEC-7 bearings", "39", "69"}
        };

        // Beauty & Health (15)
        String[][] beautyProducts = {
            {"20% Vitamin C Face Serum", "Vitamin C + Hyaluronic Acid + Vitamin E brightening serum", "24", "39"},
            {"Daily Moisturizer SPF 50", "Lightweight broad spectrum sunscreen moisturizer", "29", "49"},
            {"Ionic Hair Dryer Professional", "2000W fast-dry salon dryer with diffuser", "59", "99"},
            {"Whey Protein Isolate 5lbs", "Premium whey protein chocolate flavor 30g per serving", "49", "69"},
            {"Retinol Night Cream", "Anti-aging retinol cream with peptides and niacinamide", "34", "54"},
            {"Electric Toothbrush Sonic", "40000 VPM sonic cleaning with 5 modes and timer", "39", "69"},
            {"Collagen Peptides Powder", "Grass-fed hydrolyzed collagen unflavored 28 servings", "29", "44"},
            {"Facial Cleansing Brush", "Silicone sonic facial cleanser with 8 speeds", "24", "39"},
            {"Biotin Hair Growth Gummies", "Biotin 10000mcg + Keratin hair vitamins 60 count", "19", "29"},
            {"LED Face Mask Therapy", "7-color LED light therapy mask for skin rejuvenation", "49", "89"},
            {"Tea Tree Shampoo 16oz", "Natural sulfate-free tea tree oil shampoo", "14", "24"},
            {"Luxury Perfume Set 4-Pack", "Designer fragrance mini travel set for women", "49", "79"},
            {"Dental Water Flosser", "Cordless oral irrigator 300ml with 6 jet tips", "34", "54"},
            {"Probiotic Supplement 60 Caps", "50 billion CFU 16 strains daily probiotic", "24", "39"},
            {"Jade Roller and Gua Sha Set", "Natural jade facial massage tools with pouch", "14", "24"}
        };

        // More diverse products (25)
        String[][] moreProducts = {
            {"Best-Selling Novel Collection 2024", "Top 5 best-selling fiction novels box set", "44", "59"},
            {"150-Piece Art Supply Kit", "Complete art set for beginners to professionals", "39", "69"},
            {"Classic Board Game Collection 5-in-1", "Chess, checkers, backgammon, cards, dominoes", "34", "59"},
            {"Lightweight Baby Stroller", "Compact one-hand foldable travel stroller", "199", "349"},
            {"4K Dual Dash Camera with GPS", "Front and rear 4K dash cam with night vision", "89", "149"},
            {"Ethiopian Arabica Coffee Beans 1kg", "Single-origin specialty grade coffee beans", "19", "34"},
            {"WiFi Baby Monitor Camera", "1080p night vision 2-way audio baby cam", "59", "99"},
            {"Portable Bluetooth Speaker IPX7", "Waterproof 360 surround sound outdoor speaker", "49", "89"},
            {"Fitness Smartwatch with GPS", "Heart rate SpO2 GPS sleep tracking smartwatch", "99", "199"},
            {"Wireless Charging Pad 15W", "Qi fast wireless charger for phones and earbuds", "19", "34"},
            {"Mechanical Gaming Keyboard RGB", "Hot-swappable switches with per-key RGB lighting", "79", "129"},
            {"Premium Dog Food 30lb", "Grain-free salmon recipe adult dog food", "49", "69"},
            {"Cat Tower 60 inch", "Multi-level cat tree with scratching posts", "59", "99"},
            {"Indoor Herb Garden Kit", "Self-watering indoor planter with LED grow light", "39", "59"},
            {"Outdoor Solar String Lights 100ft", "Waterproof LED fairy lights for patio and garden", "19", "34"},
            {"Kids Building Blocks 500pc", "STEM construction set for ages 4-12", "29", "49"},
            {"Portable Power Station 300W", "Rechargeable solar generator for camping", "199", "299"},
            {"Stainless Steel Travel Mug 16oz", "Vacuum insulated leak-proof coffee tumbler", "19", "29"},
            {"Noise Cancelling Earbuds", "True wireless ANC earbuds with 30hr battery", "79", "129"},
            {"Smart Home Hub", "Voice-controlled smart home assistant with display", "89", "129"},
            {"Organic Baby Wipes 720 Count", "Plant-based unscented sensitive skin wipes", "24", "34"},
            {"Car Phone Mount", "Wireless charging auto-clamping air vent mount", "19", "29"},
            {"Professional Blender 1400W", "High-speed countertop blender with glass pitcher", "79", "129"},
            {"Memory Foam Dog Bed Large", "Orthopedic waterproof pet bed for large dogs", "49", "79"},
            {"Solar Panel Charger 28W", "Foldable portable solar charger with USB ports", "49", "79"}
        };

        List<Category> electronicsSubcats = subcatByParent.getOrDefault("Electronics", List.of());
        List<Category> fashionSubcats = subcatByParent.getOrDefault("Fashion", List.of());
        List<Category> homeSubcats = subcatByParent.getOrDefault("Home & Kitchen", List.of());
        List<Category> sportsSubcats = subcatByParent.getOrDefault("Sports & Outdoors", List.of());
        List<Category> beautySubcats = subcatByParent.getOrDefault("Beauty & Health", List.of());
        addProducts(products, electronicsProducts, electronicsSubcats, brands, shops, 0, categories);
        addProducts(products, fashionProducts, fashionSubcats, brands, shops, 3, categories);
        addProducts(products, homeProducts, homeSubcats, brands, shops, 5, categories);
        addProducts(products, sportsProducts, sportsSubcats, brands, shops, 3, categories);
        addProducts(products, beautyProducts, beautySubcats, brands, shops, 7, categories);

        List<Category> level1Fallback = categories.stream().filter(c -> c.getLevel() == 1).toList();
        for (int i = 0; i < moreProducts.length; i++) {
            String[] p = moreProducts[i];
            Category cat = inferSupplementalCategory(p[0], categories);
            if (cat == null && !level1Fallback.isEmpty()) {
                cat = level1Fallback.get(i % level1Fallback.size());
            }
            if (cat == null) continue;
            Brand brand = brands.get((i + 10) % brands.size());
            Shop shop = shops.get(i % shops.size());
            products.add(createProduct(p[0], p[1], p[2], p[3], cat, brand, shop, random.nextInt(3) == 0));
        }

        productRepository.saveAll(products);
        normalizeSeededCatalog(categories);
        ensureRootCategoryCoverage(categories, brands, shops);
        List<Product> saved = productRepository.findAll();
        log.info("Seeded {} products", saved.size());
        return saved;
    }

    private void normalizeSeededCatalog(List<Category> categories) {
        List<Product> updates = new ArrayList<>();

        for (Product product : productRepository.findAll()) {
            Category normalizedCategory = inferSupplementalCategory(product.getName(), categories);
            if (product.getCategory() != null && normalizedCategory != null
                && !normalizedCategory.getId().equals(product.getCategory().getId())) {
                product.setCategory(normalizedCategory);
                updates.add(product);
            }
        }

        if (!updates.isEmpty()) {
            productRepository.saveAll(updates);
            log.info("Normalized {} seeded products into matching child categories", updates.size());
        }
    }

    private void ensureRootCategoryCoverage(List<Category> categories, List<Brand> brands, List<Shop> shops) {
        if (categories.isEmpty() || brands.isEmpty() || shops.isEmpty()) {
            return;
        }

        List<Product> coverageProducts = new ArrayList<>();
        List<Category> rootCategories = categories.stream()
            .filter(category -> category.getLevel() == 0)
            .toList();

        for (Category rootCategory : rootCategories) {
            long existingCount = productRepository.countByCategoryIdIncludingChildren(rootCategory.getId());
            if (existingCount > 0) {
                continue;
            }

            List<Category> childCategories = categories.stream()
                .filter(category -> category.getParent() != null && rootCategory.getId().equals(category.getParent().getId()))
                .toList();

            List<Category> targetCategories = childCategories.isEmpty() ? List.of(rootCategory) : childCategories;
            for (int index = 0; index < Math.min(3, targetCategories.size()); index++) {
                Category targetCategory = targetCategories.get(index);
                Brand brand = brands.get(Math.floorMod(rootCategory.getSortOrder() + index, brands.size()));
                Shop shop = shops.get(Math.floorMod(rootCategory.getSortOrder() + index, shops.size()));
                coverageProducts.add(createCoverageProduct(rootCategory, targetCategory, brand, shop, index));
            }
        }

        if (!coverageProducts.isEmpty()) {
            productRepository.saveAll(coverageProducts);
            log.info("Added {} coverage products for empty root categories", coverageProducts.size());
        }
    }

    private Product createCoverageProduct(Category rootCategory, Category targetCategory, Brand brand, Shop shop, int index) {
        String baseName = targetCategory.getName();
        return createProduct(
            baseName + " Essentials " + (index + 1),
            "Starter product for " + rootCategory.getName() + " / " + targetCategory.getName() + " so storefront filters always have visible inventory.",
            String.valueOf(19 + index * 10),
            String.valueOf(59 + index * 20),
            targetCategory,
            brand,
            shop,
            index == 0
        );
    }

    private Category inferSupplementalCategory(String productName, List<Category> categories) {
        String normalizedName = normalizeSeedText(productName);

        Category explicitMatch = categories.stream()
            .filter(category -> category.getLevel() == 1)
            .filter(category -> normalizedName.contains(normalizeSeedText(category.getName())))
            .findFirst()
            .orElse(null);
        if (explicitMatch != null) {
            return explicitMatch;
        }

        String targetCategoryName;
        if (containsAny(normalizedName, "stroller", "baby monitor")) targetCategoryName = "Strollers";
        else if (containsAny(normalizedName, "dash camera", "car phone mount")) targetCategoryName = "Car Electronics";
        else if (containsAny(normalizedName, "smart doorbell")) targetCategoryName = "Lighting";
        else if (containsAny(normalizedName, "dyson", "vacuum", "air purifier")) targetCategoryName = "Cleaning";
        else if (containsAny(normalizedName, "water bottle")) targetCategoryName = "Camping Gear";
        else if (containsAny(normalizedName, "iphone", "galaxy s24", "pixel 8", "rog phone", "xiaomi 14")) targetCategoryName = "Smartphones";
        else if (containsAny(normalizedName, "macbook", "xps 15", "thinkpad")) targetCategoryName = "Laptops";
        else if (containsAny(normalizedName, "ipad", "tablet", "tab s9")) targetCategoryName = "Tablets";
        else if (containsAny(normalizedName, "headphone", "airpods", "earbuds", "wireless charging")) targetCategoryName = "Headphones";
        else if (containsAny(normalizedName, "canon eos", "alpha a7", "lumix", "camera", "drone")) targetCategoryName = "Cameras";
        else if (containsAny(normalizedName, "watch", "smartwatch")) targetCategoryName = "Smartwatches";
        else if (containsAny(normalizedName, "speaker", "jbl charge", "smart home hub", "smart home")) targetCategoryName = "Speakers";
        else if (containsAny(normalizedName, "nintendo switch", "playstation", "quest 3", "gaming keyboard", "gaming monitor", "rtx 4070", "core i9")) targetCategoryName = "Gaming Consoles";
        else if (containsAny(normalizedName, "t shirt", "dress shirt", "polo shirt", "hoodie", "sweater", "overcoat", "denim jacket", "clothing")) targetCategoryName = "Men's Clothing";
        else if (containsAny(normalizedName, "dress", "leggings", "skirt", "women s")) targetCategoryName = "Women's Clothing";
        else if (containsAny(normalizedName, "jeans", "shorts")) targetCategoryName = "Men's Clothing";
        else if (containsAny(normalizedName, "shoes", "sneakers", "boots")) targetCategoryName = "Shoes";
        else if (containsAny(normalizedName, "scarf", "sunglasses", "socks")) targetCategoryName = "Accessories";
        else if (containsAny(normalizedName, "necklace", "earrings", "wedding band", "ring", "pearl")) targetCategoryName = "Jewelry";
        else if (containsAny(normalizedName, "bag", "wallet", "backpack")) targetCategoryName = "Bags";
        else if (containsAny(normalizedName, "coffee table", "sofa", "standing desk", "accent chair", "outdoor furniture")) targetCategoryName = "Furniture";
        else if (containsAny(normalizedName, "air fryer", "mixer", "espresso", "cookware", "knife set", "kitchen scale", "ice maker", "travel mug", "blender")) targetCategoryName = "Kitchen Appliances";
        else if (containsAny(normalizedName, "wall art", "wall hanging", "shelves", "curtains")) targetCategoryName = "Home Decor";
        else if (containsAny(normalizedName, "bed sheet", "pillow", "weighted blanket")) targetCategoryName = "Bedding";
        else if (containsAny(normalizedName, "lamp", "pendant light", "strip lights", "doorbell camera")) targetCategoryName = "Lighting";
        else if (containsAny(normalizedName, "storage container")) targetCategoryName = "Storage";
        else if (containsAny(normalizedName, "dumbbell", "treadmill", "foam roller", "ab roller", "jump rope", "resistance bands")) targetCategoryName = "Fitness Equipment";
        else if (containsAny(normalizedName, "camping", "tent", "sleeping bag", "kayak", "power station", "solar panel charger")) targetCategoryName = "Camping Gear";
        else if (containsAny(normalizedName, "cycling", "helmet", "hiking poles", "scooter")) targetCategoryName = "Cycling";
        else if (containsAny(normalizedName, "running", "arm sleeves")) targetCategoryName = "Running";
        else if (containsAny(normalizedName, "yoga", "yoga mat")) targetCategoryName = "Yoga";
        else if (containsAny(normalizedName, "swim", "goggles")) targetCategoryName = "Swimming";
        else if (containsAny(normalizedName, "basketball", "table tennis", "golf", "skateboard")) targetCategoryName = "Team Sports";
        else if (containsAny(normalizedName, "vitamin c", "moisturizer", "retinol", "cleansing brush", "face serum", "jade roller")) targetCategoryName = "Skincare";
        else if (containsAny(normalizedName, "makeup")) targetCategoryName = "Makeup";
        else if (containsAny(normalizedName, "hair dryer", "shampoo", "biotin")) targetCategoryName = "Hair Care";
        else if (containsAny(normalizedName, "whey protein", "collagen", "probiotic")) targetCategoryName = "Supplements";
        else if (containsAny(normalizedName, "toothbrush", "water flosser", "baby wipes")) targetCategoryName = "Personal Care";
        else if (containsAny(normalizedName, "perfume")) targetCategoryName = "Perfumes";
        else if (containsAny(normalizedName, "led face mask")) targetCategoryName = "Medical Devices";
        else if (containsAny(normalizedName, "novel")) targetCategoryName = "Fiction";
        else if (containsAny(normalizedName, "art supply")) targetCategoryName = "Art Supplies";
        else if (containsAny(normalizedName, "board game", "building blocks")) targetCategoryName = "Board Games";
        else if (containsAny(normalizedName, "coffee beans")) targetCategoryName = "Coffee & Tea";
        else if (containsAny(normalizedName, "dog food")) targetCategoryName = "Dog Food";
        else if (containsAny(normalizedName, "cat food")) targetCategoryName = "Cat Food";
        else if (containsAny(normalizedName, "cat tower", "dog bed")) targetCategoryName = "Pet Accessories";
        else if (containsAny(normalizedName, "herb garden", "solar string lights")) targetCategoryName = "Plants";
        else return null;

        return categories.stream()
            .filter(category -> targetCategoryName.equals(category.getName()))
            .findFirst()
            .orElse(null);
    }

    private String normalizeSeedText(String value) {
        return value == null
            ? ""
            : value.toLowerCase(Locale.ROOT)
                .replace("&", " and ")
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }

    private boolean containsAny(String normalizedValue, String... keywords) {
        for (String keyword : keywords) {
            if (normalizedValue.contains(normalizeSeedText(keyword))) {
                return true;
            }
        }
        return false;
    }

    private void addProducts(List<Product> products, String[][] data, List<Category> subcats,
                              List<Brand> brands, List<Shop> shops, int shopOffset, List<Category> allCategories) {
        List<Category> cats = subcats.isEmpty() ? allCategories.subList(0, Math.min(5, allCategories.size())) : subcats;
        for (int i = 0; i < data.length; i++) {
            String[] p = data[i];
            Category cat = cats.get(i % cats.size());
            Brand brand = brands.get(i % brands.size());
            Shop shop = shops.get((shopOffset + i) % shops.size());
            products.add(createProduct(p[0], p[1], p[2], p[3], cat, brand, shop, i < data.length / 3));
        }
    }

    private Product createProduct(String name, String desc, String minPrice, String maxPrice,
                                   Category category, Brand brand, Shop shop, boolean featured) {
        BigDecimal price = BigDecimal.valueOf(Integer.parseInt(minPrice) + random.nextInt(
            Integer.parseInt(maxPrice) - Integer.parseInt(minPrice) + 1));
        BigDecimal compareAtPrice = price.multiply(BigDecimal.valueOf(1.15 + random.nextDouble() * 0.35))
            .setScale(2, RoundingMode.HALF_UP);

        int totalSold = random.nextInt(1000);
        return Product.builder()
            .name(name)
            .slug(slugify(name) + "-" + UUID.randomUUID().toString().substring(0, 8))
            .sku("SKU-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
            .shortDescription(desc)
            .description("<h2>" + name + "</h2><p>" + desc + "</p>" +
                "<h3>Key Features</h3><ul>" +
                "<li>Premium quality materials and craftsmanship</li>" +
                "<li>Fast free shipping on orders over $50</li>" +
                "<li>30-day hassle-free return policy</li>" +
                "<li>1-year manufacturer warranty included</li>" +
                "<li>Excellent customer support 24/7</li></ul>" +
                "<h3>Specifications</h3><p>Please refer to the product specifications tab for detailed technical information.</p>")
            .price(price)
            .compareAtPrice(compareAtPrice)
            .costPrice(price.multiply(BigDecimal.valueOf(0.5 + random.nextDouble() * 0.2)).setScale(2, RoundingMode.HALF_UP))
            .currency("USD")
            .quantity(20 + random.nextInt(500))
            .lowStockThreshold(10)
            .weight(0.2 + random.nextDouble() * 10)
            .status(ProductStatus.ACTIVE)
            .isFeatured(featured)
            .isDigital(false)
            .requiresShipping(true)
            .isTaxable(true)
            .taxRate(BigDecimal.valueOf(10))
            .averageRating(BigDecimal.valueOf(3.5 + random.nextDouble() * 1.5).setScale(1, RoundingMode.HALF_UP))
            .totalReviews(5 + random.nextInt(200))
            .totalSold(totalSold)
            .viewCount((long)(totalSold * (3 + random.nextInt(10))))
            .category(category)
            .brand(brand)
            .shop(shop)
            .metaTitle(name + " - Buy Online | Best Price Guarantee")
            .metaDescription(desc + " Shop now with free shipping and easy returns.")
            .build();
    }

    // ======================== PRODUCT IMAGES ========================

    private void seedProductImages(List<Product> products) {
        log.info("Seeding product images...");
        List<ProductImage> images = new ArrayList<>();

        for (int p = 0; p < products.size(); p++) {
            Product product = products.get(p);
            int imageCount = 2 + random.nextInt(4); // 2-5 images per product
            for (int i = 0; i < imageCount; i++) {
                images.add(ProductImage.builder()
                    .product(product)
                    .url("https://picsum.photos/seed/prod-" + p + "-" + i + "/800/800")
                    .thumbnailUrl("https://picsum.photos/seed/prod-" + p + "-" + i + "/200/200")
                    .altText(product.getName() + " - Image " + (i + 1))
                    .sortOrder(i)
                    .isPrimary(i == 0)
                    .width(800)
                    .height(800)
                    .build());
            }
        }

        productImageRepository.saveAll(images);
        log.info("Seeded {} product images for {} products", images.size(), products.size());
    }

    // ======================== ADDRESSES ========================

    private void seedAddresses(List<User> users) {
        log.info("Seeding addresses...");
        List<Address> addresses = new ArrayList<>();

        String[][] locationData = {
            {"Ho Chi Minh City", "District 1", "Nguyen Hue", "70000"},
            {"Ho Chi Minh City", "District 3", "Vo Van Tan", "70000"},
            {"Ho Chi Minh City", "District 7", "Nguyen Van Linh", "70000"},
            {"Ho Chi Minh City", "Binh Thanh", "Xo Viet Nghe Tinh", "70000"},
            {"Ho Chi Minh City", "Thu Duc", "Vo Van Ngan", "70000"},
            {"Hanoi", "Hoan Kiem", "Hang Bai", "10000"},
            {"Hanoi", "Ba Dinh", "Doi Can", "10000"},
            {"Hanoi", "Dong Da", "Kham Thien", "10000"},
            {"Hanoi", "Cau Giay", "Xuan Thuy", "10000"},
            {"Da Nang", "Hai Chau", "Bach Dang", "50000"},
            {"Da Nang", "Son Tra", "An Thuong", "50000"},
            {"Hai Phong", "Hong Bang", "Tran Phu", "18000"},
            {"Can Tho", "Ninh Kieu", "Hoa Binh", "94000"},
            {"Nha Trang", "Loc Tho", "Tran Phu", "65000"},
            {"Da Lat", "Ward 1", "Nguyen Thi Minh Khai", "66000"},
            {"Hue", "Phu Hoi", "Le Loi", "49000"}
        };

        List<User> customers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
            .toList();

        for (User customer : customers) {
            int numAddresses = 1 + random.nextInt(3); // 1-3 addresses per customer
            for (int j = 0; j < numAddresses; j++) {
                String[] loc = locationData[random.nextInt(locationData.length)];
                addresses.add(Address.builder()
                    .user(customer)
                    .fullName(customer.getFirstName() + " " + customer.getLastName())
                    .phone("09" + (10000000 + random.nextInt(90000000)))
                    .addressLine1((10 + random.nextInt(990)) + " " + loc[2] + " Street")
                    .district(loc[1])
                    .city(loc[0])
                    .postalCode(loc[3])
                    .country("Vietnam")
                    .isDefault(j == 0)
                    .addressType(j == 0 ? "HOME" : (j == 1 ? "OFFICE" : "OTHER"))
                    .build());
            }
        }

        addressRepository.saveAll(addresses);
        log.info("Seeded {} addresses for {} customers", addresses.size(), customers.size());
    }

    // ======================== ORDERS ========================

    private void seedOrders(List<User> users, List<Shop> shops, List<Product> products) {
        log.info("Seeding orders...");
        List<Order> orders = new ArrayList<>();

        List<User> customers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
            .toList();

        OrderStatus[] statuses = {
            OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PROCESSING,
            OrderStatus.SHIPPED, OrderStatus.DELIVERED, OrderStatus.DELIVERED,
            OrderStatus.DELIVERED, OrderStatus.DELIVERED // bias toward delivered
        };
        PaymentMethod[] methods = {
            PaymentMethod.CREDIT_CARD, PaymentMethod.STRIPE, PaymentMethod.COD,
            PaymentMethod.BANK_TRANSFER, PaymentMethod.MOMO, PaymentMethod.VNPAY
        };

        int orderNum = 10000;
        for (User customer : customers) {
            int numOrders = 3 + random.nextInt(8); // 3-10 orders per customer
            for (int i = 0; i < numOrders; i++) {
                orderNum++;
                // Pick 1-4 products per order
                int numItems = 1 + random.nextInt(4);
                Product mainProduct = products.get(random.nextInt(products.size()));
                Shop shop = mainProduct.getShop();
                OrderStatus status = statuses[random.nextInt(statuses.length)];
                PaymentMethod method = methods[random.nextInt(methods.length)];

                BigDecimal subtotal = BigDecimal.ZERO;
                for (int j = 0; j < numItems; j++) {
                    Product p = (j == 0) ? mainProduct : products.get(random.nextInt(products.size()));
                    int qty = 1 + random.nextInt(3);
                    subtotal = subtotal.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
                }

                BigDecimal shipping = BigDecimal.valueOf(3 + random.nextInt(15));
                BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.1)).setScale(2, RoundingMode.HALF_UP);
                BigDecimal discount = (random.nextInt(4) == 0)
                    ? subtotal.multiply(BigDecimal.valueOf(0.05 + random.nextDouble() * 0.15)).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
                BigDecimal total = subtotal.add(shipping).add(tax).subtract(discount);

                // Create order with dates in the past for realism
                int daysAgo = random.nextInt(180); // orders from last 6 months
                LocalDateTime createdDate = LocalDateTime.now().minusDays(daysAgo);

                Order order = Order.builder()
                    .orderNumber("ORD-" + orderNum)
                    .user(customer)
                    .shop(shop)
                    .status(status)
                    .paymentStatus(status == OrderStatus.DELIVERED ? PaymentStatus.COMPLETED :
                                   status == OrderStatus.CANCELLED ? PaymentStatus.CANCELLED : PaymentStatus.PENDING)
                    .paymentMethod(method)
                    .subtotal(subtotal)
                    .shippingFee(shipping)
                    .taxAmount(tax)
                    .discountAmount(discount)
                    .totalAmount(total)
                    .currency("USD")
                    .shippingName(customer.getFirstName() + " " + customer.getLastName())
                    .shippingPhone("09" + (10000000 + random.nextInt(90000000)))
                    .shippingAddressLine1((10 + random.nextInt(990)) + " Nguyen Hue Street")
                    .shippingCity("Ho Chi Minh City")
                    .shippingCountry("Vietnam")
                    .build();

                // Set timestamps based on status
                if (status.ordinal() >= OrderStatus.CONFIRMED.ordinal()) {
                    order.setConfirmedAt(createdDate.plusHours(2));
                }
                if (status.ordinal() >= OrderStatus.SHIPPED.ordinal()) {
                    order.setShippedAt(createdDate.plusDays(1));
                }
                if (status == OrderStatus.DELIVERED) {
                    order.setDeliveredAt(createdDate.plusDays(3 + random.nextInt(5)));
                    order.setPaidAt(createdDate.plusDays(3 + random.nextInt(5)));
                }

                orders.add(order);
            }
        }

        List<Order> saved = orderRepository.saveAll(orders);
        log.info("Seeded {} orders for {} customers", saved.size(), customers.size());
    }

    // ======================== REVIEWS ========================

    private void seedReviews(List<User> users, List<Product> products) {
        log.info("Seeding reviews...");
        List<Review> reviews = new ArrayList<>();

        List<User> customers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
            .toList();

        String[] comments5Star = {
            "Absolutely outstanding! Exceeded all my expectations. This is hands down the best purchase I've made this year.",
            "Perfect quality and fast delivery. The product looks even better in person than in the photos.",
            "Five stars well deserved! Great build quality, amazing value for money. Will definitely purchase again.",
            "I am extremely impressed with this product. It works flawlessly and the customer service was excellent.",
            "This is exactly what I needed. Premium quality, quick shipping, and beautiful packaging. Highly recommend!",
            "Wow, just wow! The quality is exceptional. My friends are so jealous, they want to buy one too!",
            "Best seller for a reason! Everything from ordering to delivery was a wonderful experience.",
            "I've been looking for this product everywhere. So glad I found it here. Perfect condition, great price!"
        };
        String[] comments4Star = {
            "Great product overall! Minor cosmetic imperfection but functionality is perfect. Would still recommend.",
            "Good quality and reasonable price. Shipping was quick. Only giving 4 stars because of packaging.",
            "Very satisfied with this purchase. The product works well and matches the description accurately.",
            "Nice product! Took a bit longer to ship than expected but the quality makes up for it.",
            "Really good value for money. The product is well-made and performs as advertised. Happy customer!",
            "Almost perfect! Just wish the color was slightly different from what was shown. But overall great."
        };
        String[] comments3Star = {
            "Decent product for the price. Not amazing but gets the job done. Average quality overall.",
            "It's okay, nothing special. Works as expected but I've seen better at similar price points.",
            "Meets basic expectations. Shipping was a bit slow and packaging could be improved.",
            "Average quality product. Does what it says but don't expect premium quality at this price."
        };

        String[] titles5 = {"Amazing!", "Excellent!", "Perfect!", "Love it!", "Outstanding!", "Best ever!", "Incredible!", "Superb!"};
        String[] titles4 = {"Great product", "Very good", "Solid choice", "Recommended", "Happy with it", "Good quality"};
        String[] titles3 = {"It's okay", "Decent", "Average", "Does the job"};

        Set<String> reviewedPairs = new HashSet<>();
        for (Product product : products) {
            int numReviews = 2 + random.nextInt(8); // 2-9 reviews per product
            for (int i = 0; i < numReviews; i++) {
                User customer = customers.get(random.nextInt(customers.size()));
                String key = customer.getId() + "-" + product.getId();
                if (reviewedPairs.contains(key)) continue;
                reviewedPairs.add(key);

                int rating = pickWeightedRating();
                String comment;
                String title;
                if (rating == 5) {
                    comment = comments5Star[random.nextInt(comments5Star.length)];
                    title = titles5[random.nextInt(titles5.length)];
                } else if (rating == 4) {
                    comment = comments4Star[random.nextInt(comments4Star.length)];
                    title = titles4[random.nextInt(titles4.length)];
                } else {
                    comment = comments3Star[random.nextInt(comments3Star.length)];
                    title = titles3[random.nextInt(titles3.length)];
                }

                Review review = Review.builder()
                    .user(customer)
                    .product(product)
                    .rating(rating)
                    .title(title)
                    .comment(comment)
                    .isVerifiedPurchase(random.nextInt(3) != 0)
                    .isApproved(true)
                    .isFeatured(rating == 5 && random.nextInt(5) == 0)
                    .helpfulCount(random.nextInt(100))
                    .notHelpfulCount(random.nextInt(10))
                    .build();

                reviews.add(review);
            }
        }

        reviewRepository.saveAll(reviews);
        log.info("Seeded {} reviews for {} products", reviews.size(), products.size());
    }

    private int pickWeightedRating() {
        int roll = random.nextInt(100);
        if (roll < 40) return 5;
        if (roll < 75) return 4;
        if (roll < 90) return 3;
        if (roll < 97) return 2;
        return 1;
    }

    // ======================== COUPONS ========================

    private void seedCoupons(List<Shop> shops) {
        log.info("Seeding coupons...");
        List<Coupon> coupons = new ArrayList<>();

        // Global coupons
        coupons.add(Coupon.builder()
            .code("WELCOME10").name("Welcome 10% Off").description("10% off for new customers")
            .discountType(DiscountType.PERCENTAGE).discountValue(BigDecimal.TEN)
            .maxDiscountAmount(BigDecimal.valueOf(50)).minOrderAmount(BigDecimal.valueOf(30))
            .maxUses(10000).maxUsesPerUser(1).usedCount(0)
            .startsAt(LocalDateTime.now().minusDays(30)).expiresAt(LocalDateTime.now().plusDays(365))
            .isActive(true).isPublic(true).build());

        coupons.add(Coupon.builder()
            .code("SAVE20").name("Save $20").description("$20 off orders over $100")
            .discountType(DiscountType.FIXED_AMOUNT).discountValue(BigDecimal.valueOf(20))
            .minOrderAmount(BigDecimal.valueOf(100))
            .maxUses(5000).maxUsesPerUser(3).usedCount(0)
            .startsAt(LocalDateTime.now().minusDays(10)).expiresAt(LocalDateTime.now().plusDays(90))
            .isActive(true).isPublic(true).build());

        coupons.add(Coupon.builder()
            .code("FREESHIP").name("Free Shipping").description("Free shipping on all orders")
            .discountType(DiscountType.FREE_SHIPPING).discountValue(BigDecimal.ZERO)
            .minOrderAmount(BigDecimal.valueOf(50))
            .maxUses(20000).maxUsesPerUser(5).usedCount(0)
            .startsAt(LocalDateTime.now()).expiresAt(LocalDateTime.now().plusDays(60))
            .isActive(true).isPublic(true).build());

        coupons.add(Coupon.builder()
            .code("SUMMER25").name("Summer Sale 25%").description("25% off for summer collection")
            .discountType(DiscountType.PERCENTAGE).discountValue(BigDecimal.valueOf(25))
            .maxDiscountAmount(BigDecimal.valueOf(100)).minOrderAmount(BigDecimal.valueOf(50))
            .maxUses(3000).maxUsesPerUser(2).usedCount(random.nextInt(500))
            .startsAt(LocalDateTime.now().minusDays(5)).expiresAt(LocalDateTime.now().plusDays(30))
            .isActive(true).isPublic(true).build());

        coupons.add(Coupon.builder()
            .code("VIP50").name("VIP $50 Off").description("Exclusive $50 off for VIP members")
            .discountType(DiscountType.FIXED_AMOUNT).discountValue(BigDecimal.valueOf(50))
            .minOrderAmount(BigDecimal.valueOf(200))
            .maxUses(500).maxUsesPerUser(1).usedCount(0)
            .startsAt(LocalDateTime.now()).expiresAt(LocalDateTime.now().plusDays(180))
            .isActive(true).isPublic(false).build());

        coupons.add(Coupon.builder()
            .code("FLASH15").name("Flash 15% Off").description("Limited time 15% discount")
            .discountType(DiscountType.PERCENTAGE).discountValue(BigDecimal.valueOf(15))
            .maxDiscountAmount(BigDecimal.valueOf(75)).minOrderAmount(BigDecimal.valueOf(40))
            .maxUses(2000).maxUsesPerUser(2).usedCount(random.nextInt(300))
            .startsAt(LocalDateTime.now()).expiresAt(LocalDateTime.now().plusDays(7))
            .isActive(true).isPublic(true).build());

        coupons.add(Coupon.builder()
            .code("NEWYEAR30").name("New Year 30% Off").description("Celebrate with 30% off everything")
            .discountType(DiscountType.PERCENTAGE).discountValue(BigDecimal.valueOf(30))
            .maxDiscountAmount(BigDecimal.valueOf(150)).minOrderAmount(BigDecimal.valueOf(75))
            .maxUses(5000).maxUsesPerUser(1).usedCount(random.nextInt(1000))
            .startsAt(LocalDateTime.now().minusDays(60)).expiresAt(LocalDateTime.now().plusDays(300))
            .isActive(true).isPublic(true).build());

        // Shop-specific coupons
        for (int i = 0; i < Math.min(5, shops.size()); i++) {
            coupons.add(Coupon.builder()
                .code("SHOP" + (i + 1) + "OFF10").name(shops.get(i).getName() + " 10% Off")
                .description("10% off at " + shops.get(i).getName())
                .discountType(DiscountType.PERCENTAGE).discountValue(BigDecimal.TEN)
                .maxDiscountAmount(BigDecimal.valueOf(30)).minOrderAmount(BigDecimal.valueOf(25))
                .maxUses(1000).maxUsesPerUser(2).usedCount(0).shop(shops.get(i))
                .startsAt(LocalDateTime.now()).expiresAt(LocalDateTime.now().plusDays(90))
                .isActive(true).isPublic(true).build());
        }

        couponRepository.saveAll(coupons);
        log.info("Seeded {} coupons", coupons.size());
    }

    // ======================== BANNERS ========================

    private void seedBanners() {
        log.info("Seeding banners...");
        List<Banner> banners = new ArrayList<>();

        String[][] bannerData = {
            {"Summer Sale Up To 50% Off", "Shop the hottest deals of the season", "HOME_HERO", "/shop/summer-sale"},
            {"New Electronics Collection", "Discover the latest tech gadgets and devices", "HOME_HERO", "/products?category=electronics"},
            {"Free Shipping Over $50", "Enjoy free delivery on qualifying orders", "HOME_HERO", "/products"},
            {"Fashion Week Specials", "Exclusive styles at unbeatable prices", "HOME_SECONDARY", "/products?category=fashion"},
            {"Home Makeover Sale", "Transform your space for less", "HOME_SECONDARY", "/products?category=home-kitchen"},
            {"Back to School Deals", "Everything you need for the new semester", "HOME_SIDEBAR", "/products?category=books-stationery"},
            {"Sports & Fitness Gear", "Gear up for your active lifestyle", "CATEGORY_TOP", "/products?category=sports-outdoors"},
            {"Beauty Essentials", "Skincare and makeup must-haves", "CATEGORY_TOP", "/products?category=beauty-health"}
        };

        for (int i = 0; i < bannerData.length; i++) {
            banners.add(Banner.builder()
                .title(bannerData[i][0])
                .subtitle(bannerData[i][1])
                .imageUrl("https://picsum.photos/seed/banner-" + i + "/1920/600")
                .mobileImageUrl("https://picsum.photos/seed/banner-mobile-" + i + "/768/500")
                .link(bannerData[i][3])
                .position(bannerData[i][2])
                .sortOrder(i)
                .isActive(true)
                .startsAt(LocalDateTime.now().minusDays(30))
                .expiresAt(LocalDateTime.now().plusDays(90))
                .clickCount((long) random.nextInt(5000))
                .build());
        }

        bannerRepository.saveAll(banners);
        log.info("Seeded {} banners", banners.size());
    }

    // ======================== BLOG POSTS ========================

    private void seedBlogPosts(List<User> users) {
        log.info("Seeding blog posts...");

        User admin = users.stream().filter(u -> u.getRole() == Role.ROLE_ADMIN).findFirst().orElse(users.get(0));

        // Blog categories
        BlogCategory techCat = blogCategoryRepository.save(BlogCategory.builder()
            .name("Technology").slug("technology").description("Latest tech news and reviews").isActive(true).sortOrder(0).build());
        BlogCategory fashionCat = blogCategoryRepository.save(BlogCategory.builder()
            .name("Fashion & Style").slug("fashion-style").description("Fashion trends and tips").isActive(true).sortOrder(1).build());
        BlogCategory lifestyleCat = blogCategoryRepository.save(BlogCategory.builder()
            .name("Lifestyle").slug("lifestyle").description("Lifestyle and wellness tips").isActive(true).sortOrder(2).build());
        BlogCategory dealsCat = blogCategoryRepository.save(BlogCategory.builder()
            .name("Deals & Guides").slug("deals-guides").description("Shopping guides and deal alerts").isActive(true).sortOrder(3).build());

        List<BlogPost> posts = new ArrayList<>();
        String[][] blogData = {
            {"Top 10 Smartphones of 2024", "Our expert picks for the best smartphones this year covering performance, camera, and value.",
             "From flagship powerhouses to budget champions, we review the top smartphones of 2024. Whether you prioritize camera quality, battery life, or raw performance, our comprehensive guide has you covered. We tested each device extensively to bring you honest, detailed assessments.", "technology"},
            {"Essential Wardrobe Staples Every Man Needs", "Build a versatile wardrobe with these timeless menswear essentials.",
             "A great wardrobe starts with the basics. From the perfect white t-shirt to well-fitting jeans, discover the essential pieces every man should own. We cover fit guides, fabric choices, and styling tips to help you dress well effortlessly.", "fashion-style"},
            {"Home Office Setup Guide 2024", "Create the perfect workspace with our expert recommendations.",
             "Working from home requires a proper setup for productivity and comfort. We cover everything from ergonomic chairs and standing desks to monitors and lighting. Follow our guide to create a home office that boosts your efficiency.", "lifestyle"},
            {"Black Friday 2024: Best Deals Preview", "Early bird guide to the biggest shopping event of the year.",
             "Black Friday is approaching fast! Get a head start with our preview of the best deals coming this year. From electronics to fashion, we track the biggest discounts and help you plan your shopping strategy.", "deals-guides"},
            {"Complete Guide to Wireless Headphones", "Everything you need to know before buying wireless headphones.",
             "Choosing the right wireless headphones can be overwhelming with so many options available. Our comprehensive guide covers noise cancellation, sound quality, comfort, and battery life to help you make the best decision for your needs and budget.", "technology"},
            {"Summer Fashion Trends You Need to Know", "Stay stylish this summer with the hottest trends and outfit ideas.",
             "Summer is here and it is time to update your wardrobe! From flowing linen to bold prints and sustainable fashion choices, we cover the top trends for this season. Plus, get outfit inspiration for every occasion from beach days to evening events.", "fashion-style"},
            {"Best Budget Kitchen Gadgets Under $50", "Upgrade your kitchen without breaking the bank.",
             "You do not need to spend a fortune to equip your kitchen with great tools. We found the best-rated kitchen gadgets under $50 that actually deliver on their promises. From air fryer accessories to smart kitchen scales, these picks offer incredible value.", "deals-guides"},
            {"Fitness Gear Guide for Beginners", "Start your fitness journey with the right equipment.",
             "Starting a fitness routine does not require expensive gym memberships. With the right home equipment, you can achieve great results. We review the best beginner-friendly fitness gear from yoga mats to resistance bands.", "lifestyle"},
            {"Laptop Buying Guide: What to Look For", "Navigate the laptop market with confidence using our expert tips.",
             "Whether you need a laptop for work, gaming, or creative projects, choosing the right one is crucial. Our buying guide breaks down processors, displays, RAM, storage, and other key specifications so you can make an informed decision.", "technology"},
            {"Sustainable Shopping: A Beginners Guide", "Make eco-friendly choices without compromising on style or quality.",
             "Learn how to shop sustainably without giving up the things you love. We cover eco-friendly brands, materials to look for, and practical tips for reducing your environmental footprint while still enjoying great products.", "lifestyle"}
        };

        BlogCategory[] catMap = {techCat, fashionCat, lifestyleCat, dealsCat};

        for (int i = 0; i < blogData.length; i++) {
            BlogCategory cat = blogData[i][3].equals("technology") ? techCat :
                               blogData[i][3].equals("fashion-style") ? fashionCat :
                               blogData[i][3].equals("lifestyle") ? lifestyleCat : dealsCat;
            posts.add(BlogPost.builder()
                .title(blogData[i][0])
                .slug(slugify(blogData[i][0]))
                .excerpt(blogData[i][1])
                .content(blogData[i][2])
                .featuredImage("https://picsum.photos/seed/blog-" + i + "/1200/630")
                .thumbnailImage("https://picsum.photos/seed/blog-thumb-" + i + "/400/250")
                .author(admin)
                .category(cat)
                .isPublished(true)
                .isFeatured(i < 4)
                .publishedAt(LocalDateTime.now().minusDays(30 - i * 3))
                .viewCount((long)(500 + random.nextInt(5000)))
                .metaTitle(blogData[i][0] + " | Ecommerce Blog")
                .metaDescription(blogData[i][1])
                .build());
        }

        blogPostRepository.saveAll(posts);
        log.info("Seeded {} blog posts in {} categories", posts.size(), 4);
    }

    // ======================== NOTIFICATIONS ========================

    private void seedNotifications(List<User> users) {
        log.info("Seeding notifications...");
        List<Notification> notifications = new ArrayList<>();

        List<User> customers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
            .limit(20)
            .toList();

        for (User customer : customers) {
            notifications.add(Notification.builder()
                .user(customer).type(NotificationType.SYSTEM_MESSAGE)
                .title("Welcome to Ecommerce!").message("Thank you for joining! Explore our amazing products and deals.")
                .link("/").isRead(random.nextBoolean()).build());

            notifications.add(Notification.builder()
                .user(customer).type(NotificationType.PROMOTION)
                .title("10% Off Your First Order!").message("Use code WELCOME10 at checkout for 10% off. Limited time offer!")
                .link("/products").isRead(random.nextBoolean()).build());

            if (random.nextBoolean()) {
                notifications.add(Notification.builder()
                    .user(customer).type(NotificationType.ORDER_DELIVERED)
                    .title("Your order has been delivered").message("Your order has been successfully delivered. We hope you enjoy your purchase!")
                    .link("/orders").isRead(random.nextBoolean()).build());
            }
        }

        notificationRepository.saveAll(notifications);
        log.info("Seeded {} notifications", notifications.size());
    }

    // ======================== WISHLISTS ========================

    private void seedWishlists(List<User> users, List<Product> products) {
        log.info("Seeding wishlists...");
        List<Wishlist> wishlists = new ArrayList<>();
        Set<String> pairs = new HashSet<>();

        List<User> customers = users.stream()
            .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
            .toList();

        for (User customer : customers) {
            int numWishlistItems = random.nextInt(8); // 0-7 items
            for (int i = 0; i < numWishlistItems; i++) {
                Product product = products.get(random.nextInt(products.size()));
                String key = customer.getId() + "-" + product.getId();
                if (pairs.contains(key)) continue;
                pairs.add(key);

                wishlists.add(Wishlist.builder().user(customer).product(product).build());
            }
        }

        wishlistRepository.saveAll(wishlists);
        log.info("Seeded {} wishlist items", wishlists.size());
    }

    // ======================== UTILITY ========================

    private String slugify(String text) {
        return text.toLowerCase()
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("[\\s]+", "-")
            .replaceAll("-+", "-")
            .trim();
    }
}
