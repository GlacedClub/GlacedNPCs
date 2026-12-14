package club.glaced.npcs.menu;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * A framed menu that lists entries over several pages, with the controls on the bottom row.
 */
public abstract class PagedMenu<T> extends Menu {

    private static final int ROWS = 6;
    private static final int CONTENT_ROWS = ROWS - 2;
    private static final int CONTENT_COLUMNS = ROW - 2;
    private static final int PER_PAGE = CONTENT_ROWS * CONTENT_COLUMNS;
    protected static final int BOTTOM_ROW = ROWS - 1;

    private int page;

    protected PagedMenu(GlacedNPCs plugin, Player viewer) {
        super(plugin, viewer);
    }

    protected abstract List<T> entries();

    protected abstract Button entry(T value, int index);

    protected abstract void controls();

    @Override
    protected final int rows() {
        return ROWS;
    }

    @Override
    protected final void build() {
        frame();
        List<T> entries = entries();
        int pages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);

        int first = page * PER_PAGE;
        for (int offset = 0; offset < PER_PAGE && first + offset < entries.size(); offset++) {
            int row = 1 + offset / CONTENT_COLUMNS;
            int column = 1 + offset % CONTENT_COLUMNS;
            set(row, column, entry(entries.get(first + offset), first + offset));
        }

        if (page > 0) {
            set(BOTTOM_ROW, 0, Button.of(messages().icon(Material.SPECTRAL_ARROW, "menus.common.previous-page",
                    Placeholder.of("page", page)), click -> turn(-1)));
        }
        if (page < pages - 1) {
            set(BOTTOM_ROW, ROW - 1, Button.of(messages().icon(Material.SPECTRAL_ARROW, "menus.common.next-page",
                    Placeholder.of("page", page + 2)), click -> turn(1)));
        }
        controls();
    }

    private void turn(int delta) {
        page += delta;
        refresh();
    }
}
