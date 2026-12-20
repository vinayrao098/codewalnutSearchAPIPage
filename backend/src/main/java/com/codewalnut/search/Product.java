package com.codewalnut.search;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "products",
    indexes = {
        @Index(name = "idx_active_name_id", columnList = "active, name_key, id"),
        @Index(name = "idx_active_cat_name_id", columnList = "active, category, name_key, id")
    }
)
public class Product {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_key", nullable = false)
    private String nameKey;

    @Enumerated(EnumType.STRING)
    @Column(length = 32, nullable = false)
    private Category category;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Column(nullable = false)
    private boolean active;

    protected Product() {
    }

    public Product(String id, String name, Category category, long priceCents, boolean active) {
        this.id = id;
        this.name = name;
        this.nameKey = name.toLowerCase(java.util.Locale.ROOT);
        this.category = category;
        this.priceCents = priceCents;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameKey() {
        return nameKey;
    }

    public Category getCategory() {
        return category;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public boolean isActive() {
        return active;
    }
}
