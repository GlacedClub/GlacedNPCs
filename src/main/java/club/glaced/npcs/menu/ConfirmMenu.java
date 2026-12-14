package club.glaced.npcs.menu;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/**
 * Asks the player to confirm an action that cannot be undone.
 */
public final class ConfirmMenu extends Menu {

    private final String subject;
    private final Runnable onConfirm;
    private final Runnable onCancel;

    public ConfirmMenu(GlacedNPCs plugin, Player viewer, String subject, Runnable onConfirm, Runnable onCancel) {
        super(plugin, viewer);
        this.subject = subject;
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
    }

    @Override
    protected String title() {
        return messages().raw("menus.confirm.title");
    }

    @Override
    protected int rows() {
        return 3;
    }

    @Override
    protected void build() {
        frame();
        set(1, 2, Button.of(messages().icon(Material.LIME_STAINED_GLASS, "menus.confirm.yes",
                Placeholder.of("subject", subject)), click -> onConfirm.run()));
        set(1, 6, Button.of(messages().icon(Material.RED_STAINED_GLASS, "menus.confirm.no"), click -> onCancel.run()));
    }
}
