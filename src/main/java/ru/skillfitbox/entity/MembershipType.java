package ru.skillfitbox.entity;

public enum MembershipType {

    ONE_MONTH("1 месяц", 0.0, 1),
    THREE_MONTHS("3 месяца", 0.0, 3),
    SIX_MONTHS("6 месяцев", 0.0, 6),
    ANNUAL("Годовой", 0.0, 12),
    DAY_PASS("Разовый", 0.0, 0),
    UNLIMITED("Безлимитный", 15000.0, 12),
    FAMILY("Семейный", 0.0, 1),
    CORPORATE("Корпоративный", 0.0, 1),


    BASIC("Базовый", 3000.0, 1),
    STANDARD("Стандартный", 5000.0, 1),
    PREMIUM("Премиум", 8000.0, 1),
    VIP("VIP", 12000.0, 1);

    private final String displayName;
    private final Double price;
    private final Integer months;

    MembershipType(String displayName, Double price, Integer months) {
        this.displayName = displayName;
        this.price = price;
        this.months = months;
    }


    MembershipType(String displayName, Double price) {
        this(displayName, price, 1);
    }

    public String getDisplayName() {
        return displayName;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getMonths() {
        return months;
    }
}