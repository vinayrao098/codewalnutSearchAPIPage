package com.codewalnut.search;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        List<Product> products = new ArrayList<>(67);
        products.add(new Product("FIX-001", "Alpha Drill", Category.TOOLS, 10000, true));
        products.add(new Product("FIX-002", "Alpha Drill", Category.TOOLS, 12000, true));
        products.add(new Product("FIX-003", "Alpha Driver", Category.TOOLS, 9000, true));
        products.add(new Product("FIX-004", "Alpha Hidden", Category.TOOLS, 5000, false));
        products.add(new Product("FIX-005", "A+B Adapter", Category.ELECTRONICS, 7000, true));
        products.add(new Product("FIX-006", "AB Adapter", Category.ELECTRONICS, 6000, true));
        products.add(new Product("FIX-007", "Alpha Notebook", Category.OFFICE, 1300, true));

        Category[] categories = Category.values();
        for (int i = 0; i < 60; i++) {
            String serial = String.format("%06d", i);
            products.add(new Product(
                "P" + serial,
                "Item " + serial,
                categories[i % categories.length],
                499L + (i % 50) * 25L,
                i % 17 != 0
            ));
        }

        repository.saveAll(products);
    }
}
