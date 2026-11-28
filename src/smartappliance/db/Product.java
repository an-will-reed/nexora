package smartappliance.db;

import java.math.BigDecimal;

public record Product(int id, String name, String category, String description,
                      String specs, BigDecimal price, int stock, int warrantyMonths, boolean active) { }
