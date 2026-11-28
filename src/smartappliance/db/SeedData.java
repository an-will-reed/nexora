package smartappliance.db;

/** Starter data inserted only when the relevant table is empty. */
final class SeedData {
    private SeedData() { }

    static final String ADMIN_EMAIL = "admin@smartappliance.com";
    static final String ADMIN_PASSWORD = "Admin@123";

    static void insertIfEmpty() {
        if (Sql.count("SELECT COUNT(*) FROM users WHERE role='ADMIN'") == 0) {
            Sql.exec("INSERT INTO users (full_name, email, phone, address, password_hash, role) VALUES (?,?,?,?,?,'ADMIN')",
                    "System Administrator", ADMIN_EMAIL, "9876543210", "Head Office", Security.hash(ADMIN_PASSWORD));
        }
        if (Sql.count("SELECT COUNT(*) FROM products") == 0) {
            Object[][] p = {
                {"Front Load Washing Machine", "Washing Machine", "7 kg fully automatic, inverter motor", "Capacity 7 kg | 1200 RPM | 5 star | Inverter motor | 15 wash programs", 32990, 8, 24},
                {"Double Door Refrigerator", "Refrigerator", "260 L frost-free cooling system", "Capacity 260 L | Frost free | 3 star | Convertible freezer | Stabilizer free", 27490, 6, 36},
                {"Convection Microwave Oven", "Microwave Oven", "28 L convection model with auto cook", "Capacity 28 L | Convection + grill | 301 auto cook menus | Child lock", 11990, 10, 12},
                {"Split Air Conditioner 1.5 Ton", "Air Conditioner", "5 star inverter split AC", "1.5 Ton | 5 star inverter | Copper condenser | Anti-dust filter | Wi-Fi", 38990, 4, 12},
                {"Mixer Grinder 750W", "Kitchen Appliance", "3 jars, stainless steel blades", "750 W | 3 jars | Overload protection | 2 year motor warranty", 3499, 25, 24},
                {"Steam Iron 1400W", "Home Appliance", "Non-stick soleplate steam iron", "1400 W | Non-stick plate | Variable steam | Auto shut-off", 1299, 40, 12},
                {"Ceiling Fan 1200mm", "Fan", "BLDC energy saving ceiling fan", "1200 mm | BLDC motor | 28 W | Remote control | 5 speeds", 3999, 18, 24},
                {"LED Smart TV 43 inch", "Television", "Full HD smart LED television", "43 inch | Full HD | Android TV | 20 W speakers | 2 HDMI", 24990, 7, 12},
                {"Induction Cooktop 2000W", "Kitchen Appliance", "Push button induction cooktop", "2000 W | 8 power levels | Auto switch-off | Includes cookware", 2799, 15, 12},
                {"Water Heater 15 L", "Home Appliance", "Vertical storage geyser", "15 L | 2000 W | 5 star | Anti-rust tank | Temperature control", 6499, 3, 24}
            };
            for (Object[] r : p) {
                Sql.exec("INSERT INTO products (name, category, description, specifications, price, stock, warranty_months) VALUES (?,?,?,?,?,?,?)", r);
            }
        }
        if (Sql.count("SELECT COUNT(*) FROM service_centres") == 0) {
            Object[][] c = {
                {"Malabar Electrical Services", "Kozhikode", "Mavoor Road, Kozhikode", "0495 2700111", "Washing machine, refrigerator and AC repair"},
                {"Wayanad Appliance Care", "Wayanad", "Kalpetta, Wayanad", "9876543210", "All home appliance repair, installation"},
                {"Kochi Service Hub", "Kochi", "MG Road, Ernakulam", "0484 2355222", "TV, microwave, kitchen appliance repair"},
                {"Calicut Cool Care", "Kozhikode", "Palayam, Kozhikode", "0495 2722333", "Air conditioner and refrigerator specialists"},
                {"Thrissur Home Tech", "Thrissur", "Round South, Thrissur", "0487 2331444", "Washing machine, geyser and fan repair"}
            };
            for (Object[] r : c) {
                Sql.exec("INSERT INTO service_centres (name, city, address, phone, services) VALUES (?,?,?,?,?)", r);
            }
        }
        if (Sql.count("SELECT COUNT(*) FROM second_hand") == 0) {
            long admin = Sql.count("SELECT user_id FROM users WHERE role='ADMIN' ORDER BY user_id LIMIT 1");
            Object[][] s = {
                {"Refrigerator 190 L single door", "Refrigerator", "Two years old, working perfectly, minor dents at the back", "Good", 6500, "9876543210"},
                {"Top Load Washing Machine 6 kg", "Washing Machine", "Used for 18 months, includes stand", "Like New", 9800, "9876543210"},
                {"Table Fan", "Fan", "Old but silent, new capacitor fitted", "Fair", 650, "9876543210"}
            };
            for (Object[] r : s) {
                Sql.exec("INSERT INTO second_hand (seller_id, appliance_name, category, description, item_condition, price, contact) VALUES (?,?,?,?,?,?,?)",
                        admin, r[0], r[1], r[2], r[3], r[4], r[5]);
            }
        }
    }
}
