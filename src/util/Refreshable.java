package util;

/** A screen that reloads its data every time it is shown. */
public interface Refreshable {

    // Reloads the screen's data before it is displayed.
    void refresh();
}
