package com.nexapos.app;

import android.app.Activity;

/**
 * Shared screen wrapper. Each screen keeps its own XML layout and logic.
 * A single navigation shell adds the dark app bar (hamburger + bell), the
 * left drawer and the bottom tab bar on every page.
 */
@SuppressWarnings("deprecation")
public class NexaActivity extends Activity {

    private NavigationDrawer navigationDrawer;

    @Override
    public void setContentView(int layoutId) {
        super.setContentView(layoutId);
        navigationDrawer = NavigationDrawer.attach(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (navigationDrawer != null) {
            navigationDrawer.refreshBadge();
        }
    }

    @Override
    public void onBackPressed() {
        if (navigationDrawer != null && navigationDrawer.isOpen()) {
            navigationDrawer.close();
        } else {
            super.onBackPressed();
        }
    }
}
