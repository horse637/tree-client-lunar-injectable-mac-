package me.horse.port.logging;

public enum AnsiColor {
    RESET(0), BLACK(40), RED(41), GREEN(42), YELLOW(43), BLUE(44), MAGENTA(45), CYAN(46), WHITE(47),
    GRAY(100), BRIGHT_RED(101), BRIGHT_GREEN(102), BRIGHT_YELLOW(103), BRIGHT_BLUE(104),
    BRIGHT_MAGENTA(105), BRIGHT_CYAN(106), BRIGHT_WHITE(107);

    public final String escape;
    public Object field20;

    AnsiColor(int code) {
        this.escape = "\u001b[" + code + "m";
    }

    @Override
    public String toString() {
        return escape;
    }

}
