package smartappliance.ui;

import smartappliance.db.User;

import javax.swing.*;
import java.awt.*;

/** Base class for every screen shown inside the main window. */
public abstract class Page extends JPanel {
    protected final User user;
    protected final Navigator nav;

    protected Page(User user, Navigator nav, String title, String subtitle) {
        this.user = user;
        this.nav = nav;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(Ui.pad(24, 28, 24, 28));
        add(Ui.header(title, subtitle), BorderLayout.NORTH);
    }

    /** Called every time the page is opened so data is always current. */
    public abstract void refresh();

    protected void setBody(Component c) { add(c, BorderLayout.CENTER); }

    /** White rounded card with a small title above the content. */
    protected JComponent section(String title, JComponent content) {
        Ui.Card c = Ui.card(new BorderLayout(0, 12));
        c.add(Ui.label(title, Font.BOLD, 15f, Ui.TEXT), BorderLayout.NORTH);
        c.add(content, BorderLayout.CENTER);
        return c;
    }

    protected static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /** Run something that may throw, showing friendly dialogs on problems. */
    protected void safely(Ui.Action a) { Ui.guard(this, a); }
}
