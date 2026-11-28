package smartappliance.ui;

/** Lets a page ask the main window to open another page. */
public interface Navigator {
    void go(String key);
}
