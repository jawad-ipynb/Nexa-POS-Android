package com.nexapos.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Shared navigation chrome, drawn once for every screen:
 * - dark app bar with hamburger (opens the drawer), title and notification bell
 * - slide-out drawer with collapsible Sales, Purchases and Reports groups
 * - bottom tab bar: Dashboard | Sales Orders | Purchases | Items | More
 * The visual layout is in navigation_shell.xml and navigation_menu.xml.
 */
@SuppressWarnings("deprecation")
public final class NavigationDrawer {

    private final Activity activity;
    private final View shell;
    private final View shade;
    private final View panel;
    private final TextView bellBadge;
    private boolean open;
    private ArrayList<String> notifications = new ArrayList<>();

    public static NavigationDrawer attach(Activity activity) {
        FrameLayout window = activity.findViewById(android.R.id.content);
        View screen = window.getChildAt(0);
        window.removeView(screen);

        View shell = activity.getLayoutInflater().inflate(
                R.layout.navigation_shell, window, false);
        window.addView(shell);

        FrameLayout content = shell.findViewById(R.id.navContent);

        // This hidden include gives Android Studio a real layout to draw in Design view.
        // Remove it before attaching the live Activity to avoid duplicate view IDs.
        View editorPreview = content.findViewById(R.id.navEditorPreview);
        if (editorPreview != null) {
            content.removeView(editorPreview);
        }

        content.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        return new NavigationDrawer(activity, shell);
    }

    private NavigationDrawer(Activity activity, View shell) {
        this.activity = activity;
        this.shell = shell;
        shade = shell.findViewById(R.id.navShade);
        panel = shell.findViewById(R.id.navPanel);
        bellBadge = shell.findViewById(R.id.navBellBadge);

        applySystemBarInsets();

        boolean pickerMode = activity instanceof CustomersActivity
                && activity.getIntent().getBooleanExtra(CustomersActivity.EXTRA_SELECT_MODE, false);

        ImageButton menu = shell.findViewById(R.id.navMenuButton);
        if (pickerMode) {
            // Choosing a customer for a sale: show a back arrow and hide the tabs.
            menu.setImageResource(R.drawable.ic_back);
            menu.setContentDescription(activity.getString(R.string.nav_back));
            menu.setOnClickListener(v -> activity.finish());
            shell.findViewById(R.id.navTabBar).setVisibility(View.GONE);
        } else {
            menu.setOnClickListener(v -> {
                if (open) {
                    close();
                } else {
                    show();
                }
            });
        }

        shade.setOnClickListener(v -> close());
        shell.findViewById(R.id.navCloseButton).setOnClickListener(v -> close());
        shell.findViewById(R.id.navBellButton).setOnClickListener(v -> showNotifications());

        // The app bar title names the current screen.
        TextView toolbarTitle = shell.findViewById(R.id.navToolbarTitle);
        int title = R.string.brand;
        if (activity instanceof ProductsActivity) title = R.string.title_items;
        if (activity instanceof CustomersActivity) {
            title = pickerMode ? R.string.title_select_customer : R.string.title_customers;
        }
        if (activity instanceof SaleActivity) title = R.string.title_sales;
        if (activity instanceof PurchaseActivity) title = R.string.title_purchase;
        if (activity instanceof ReportsActivity) title = R.string.title_reports;
        if (activity instanceof MoreActivity) title = R.string.title_more;
        toolbarTitle.setText(title);

        // Bottom tabs.
        link(shell, R.id.tabDashboard, DashboardActivity.class);
        link(shell, R.id.tabSales, SaleActivity.class);
        link(shell, R.id.tabPurchases, PurchaseActivity.class);
        link(shell, R.id.tabItems, ProductsActivity.class);
        link(shell, R.id.tabMore, MoreActivity.class);
        selectTab(shell);

        // Drawer: main screens.
        link(shell, R.id.navDashboard, DashboardActivity.class);
        link(shell, R.id.navInventory, ProductsActivity.class);
        link(shell, R.id.navCustomers, CustomersActivity.class);
        link(shell, R.id.navNewSale, SaleActivity.class);
        link(shell, R.id.navNewPurchase, PurchaseActivity.class);

        // Report entries also tell the Reports spinner which report to show.
        reportLink(shell, R.id.navSalesReport, 0);
        reportLink(shell, R.id.navPurchaseReport, 1);
        reportLink(shell, R.id.navReportsSales, 0);
        reportLink(shell, R.id.navReportsPurchases, 1);
        reportLink(shell, R.id.navReportsStock, 2);

        expandGroup(shell, R.id.navSalesGroup, R.id.navSalesChildren);
        expandGroup(shell, R.id.navPurchaseGroup, R.id.navPurchaseChildren);
        expandGroup(shell, R.id.navReportsGroup, R.id.navReportsChildren);

        // Make the relevant submenu visible when the drawer opens.
        if (activity instanceof SaleActivity) {
            shell.findViewById(R.id.navSalesChildren).setVisibility(View.VISIBLE);
            highlight(shell, R.id.navNewSale);
        } else if (activity instanceof PurchaseActivity) {
            shell.findViewById(R.id.navPurchaseChildren).setVisibility(View.VISIBLE);
            highlight(shell, R.id.navNewPurchase);
        } else if (activity instanceof ReportsActivity) {
            shell.findViewById(R.id.navReportsChildren).setVisibility(View.VISIBLE);
            highlight(shell, R.id.navReportsGroup);
        } else if (activity instanceof DashboardActivity) {
            highlight(shell, R.id.navDashboard);
        } else if (activity instanceof ProductsActivity) {
            highlight(shell, R.id.navInventory);
        } else if (activity instanceof CustomersActivity) {
            highlight(shell, R.id.navCustomers);
        }
    }

    /**
     * On Android 15+ (targetSdk 35) apps draw edge to edge, so keep the app bar below the
     * status bar and the tab bar above the gesture/navigation bar. On older versions the
     * insets are already zero, so this is harmless.
     */
    @SuppressWarnings("deprecation")
    private void applySystemBarInsets() {
        final View toolbar = shell.findViewById(R.id.navToolbar);
        final View tabBar = shell.findViewById(R.id.navTabBar);
        final View drawerHeader = shell.findViewById(R.id.navDrawerHeader);
        final int headerTop = drawerHeader.getPaddingTop();
        shell.setOnApplyWindowInsetsListener((v, insets) -> {
            toolbar.setPadding(0, insets.getSystemWindowInsetTop(), 0, 0);
            tabBar.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
            drawerHeader.setPadding(drawerHeader.getPaddingLeft(),
                    headerTop + insets.getSystemWindowInsetTop(),
                    drawerHeader.getPaddingRight(), drawerHeader.getPaddingBottom());
            v.setPadding(insets.getSystemWindowInsetLeft(), 0,
                    insets.getSystemWindowInsetRight(), 0);
            return insets;
        });
        shell.requestApplyInsets();
    }

    /** Highlights the bottom tab that owns the current screen. */
    private void selectTab(View shell) {
        int tab = R.id.tabDashboard;
        if (activity instanceof SaleActivity) tab = R.id.tabSales;
        else if (activity instanceof PurchaseActivity) tab = R.id.tabPurchases;
        else if (activity instanceof ProductsActivity) tab = R.id.tabItems;
        else if (activity instanceof MoreActivity
                || activity instanceof CustomersActivity
                || activity instanceof ReportsActivity) tab = R.id.tabMore;
        shell.findViewById(tab).setSelected(true);
    }

    private void link(View shell, int id, Class<? extends Activity> destination) {
        shell.findViewById(id).setOnClickListener(v -> {
            if (activity.getClass() == destination) {
                close();
                return;
            }
            Intent intent = new Intent(activity, destination);
            if (destination == DashboardActivity.class) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            }
            activity.startActivity(intent);
            if (!(activity instanceof DashboardActivity)) activity.finish();
            activity.overridePendingTransition(0, 0);
        });
    }

    private void reportLink(View shell, int id, int reportIndex) {
        shell.findViewById(id).setOnClickListener(v -> {
            Intent intent = new Intent(activity, ReportsActivity.class);
            intent.putExtra(ReportsActivity.EXTRA_REPORT_TYPE, reportIndex);
            activity.startActivity(intent);
            if (!(activity instanceof DashboardActivity)) activity.finish();
            activity.overridePendingTransition(0, 0);
        });
    }

    private void expandGroup(View shell, int headerId, int childrenId) {
        View children = shell.findViewById(childrenId);
        shell.findViewById(headerId).setOnClickListener(v ->
                children.setVisibility(children.getVisibility() == View.VISIBLE
                        ? View.GONE : View.VISIBLE));
    }

    private void highlight(View shell, int id) {
        TextView item = shell.findViewById(id);
        item.setBackgroundResource(R.drawable.bg_nav_selected);
        item.setTextColor(activity.getColor(R.color.accent_lime));
        if (item.getCompoundDrawables()[0] != null) {
            item.setCompoundDrawableTintList(
                    ColorStateList.valueOf(activity.getColor(R.color.accent_lime)));
        }
    }

    // ---- Notification bell: low stock + unpaid purchases ----

    private ArrayList<String> lowStockLines = new ArrayList<>();
    private int unpaidPurchases = 0;

    private void rebuildNotifications() {
        ArrayList<String> lines = new ArrayList<>(lowStockLines);
        if (unpaidPurchases > 0) {
            lines.add(activity.getString(R.string.notify_unpaid, unpaidPurchases));
        }
        notifications = lines;
        int count = lines.size();
        if (count > 0) {
            bellBadge.setText(String.valueOf(count));
            bellBadge.setVisibility(View.VISIBLE);
        } else {
            bellBadge.setVisibility(View.GONE);
        }
    }

    /** Loads low stock + unpaid purchases from the API and updates the bell badge. */
    public void refreshBadge() {
        ApiClient.get(activity, "products.php", response -> {
            lowStockLines = new ArrayList<>();
            for (Product product : Stats.lowStock(ApiClient.parseProducts(response))) {
                lowStockLines.add(activity.getString(R.string.notify_low_stock,
                        product.getName(), product.getQuantity()));
            }
            rebuildNotifications();
        });
        ApiClient.get(activity, "purchases.php", response -> {
            unpaidPurchases = Stats.unpaidCount(ApiClient.parsePurchases(response),
                    activity.getString(R.string.unpaid));
            rebuildNotifications();
        });
    }

    private void showNotifications() {
        ArrayList<String> lines = notifications;
        String message = lines.isEmpty()
                ? activity.getString(R.string.notify_none)
                : android.text.TextUtils.join("\n\n", lines);
        new AlertDialog.Builder(activity)
                .setTitle(R.string.notify_title)
                .setMessage(message)
                .setPositiveButton(R.string.notify_close, null)
                .show();
    }

    public boolean isOpen() {
        return open;
    }

    public void show() {
        if (open) return;
        open = true;
        shade.setAlpha(0f);
        shade.setVisibility(View.VISIBLE);
        panel.setVisibility(View.VISIBLE);
        panel.post(() -> {
            if (!open) return;
            panel.setTranslationX(-panel.getWidth());
            panel.animate().translationX(0f).setDuration(220).start();
            shade.animate().alpha(1f).setDuration(220).start();
        });
    }

    public void close() {
        if (!open) return;
        open = false;
        shade.animate().alpha(0f).setDuration(180)
                .withEndAction(() -> {
                    if (!open) shade.setVisibility(View.GONE);
                }).start();
        panel.animate().translationX(-panel.getWidth()).setDuration(180)
                .withEndAction(() -> {
                    if (!open) panel.setVisibility(View.GONE);
                }).start();
    }
}
