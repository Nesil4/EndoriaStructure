package net.nesil.endoriastructure;

public enum AltarMode {
    NONE,
    LIGHT,
    DARKNESS;

    public static AltarMode fromString(String value) {
        try {
            return AltarMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException exception) {
            return NONE;
        }
    }

    public String getDisplayName() {
        return switch (this) {
            case NONE -> "Nie wybrano";
            case LIGHT -> "Light";
            case DARKNESS -> "Darkness";
        };
    }
}