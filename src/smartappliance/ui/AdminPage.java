package smartappliance.ui;

import smartappliance.db.User;

/** Base for admin-only screens: refuses to be built for a non-admin user. */
public abstract class AdminPage extends Page {
    protected AdminPage(User user, Navigator nav, String title, String subtitle) {
        super(requireAdmin(user), nav, title, subtitle);
    }

    private static User requireAdmin(User u) {
        if (u == null || !u.isAdmin()) throw new SecurityException("Administrator access required.");
        return u;
    }
}
