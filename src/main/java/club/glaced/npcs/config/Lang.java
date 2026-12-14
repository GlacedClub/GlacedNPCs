package club.glaced.npcs.config;

/**
 * The chat messages of the plugin and their key in the language files.
 */
public enum Lang {

    PREFIX("prefix"),
    NO_PERMISSION("general.no-permission"),
    PLAYERS_ONLY("general.players-only"),
    PLAYER_NOT_FOUND("general.player-not-found"),
    USAGE("general.usage"),
    MISSING_ARGUMENTS("general.missing-arguments"),
    INVALID_ID("general.invalid-id"),
    INVALID_NUMBER("general.invalid-number"),
    INVALID_LINE("general.invalid-line"),
    INVALID_OPTION("general.invalid-option"),
    INVALID_COLOR("general.invalid-color"),
    WORLD_NOT_LOADED("general.world-not-loaded"),
    LIST_EMPTY("general.list-empty"),
    LIST_ENTRY("general.list-entry"),
    RELOADED("general.reloaded"),
    HELP_NPC("help.npc"),
    HELP_HOLOGRAM("help.hologram"),

    NPC_CREATED("npc.created"),
    NPC_REMOVED("npc.removed"),
    NPC_UPDATED("npc.updated"),
    NPC_EXISTS("npc.exists"),
    NPC_NOT_FOUND("npc.not-found"),
    NPC_SELECTED("npc.selected"),
    NPC_DESELECTED("npc.deselected"),
    NPC_NONE_SELECTED("npc.none-selected"),
    NPC_NO_PERMISSION("npc.no-permission"),
    NPC_PHRASE("npc.phrase"),
    NPC_LIST_HEADER("npc.list.header"),
    NPC_LIST_ENTRY("npc.list.entry"),
    NPC_LIST_EMPTY("npc.list.empty"),
    NAME_SET("npc.name-set"),
    NAME_TOO_LONG("npc.name-too-long"),
    PHRASE_SAVED("npc.phrase-saved"),
    PHRASE_TOO_LONG("npc.phrase-too-long"),
    ACTION_ADDED("npc.action-added"),
    ACTION_INVALID("npc.action-invalid"),
    EQUIPMENT_HOLD_ITEM("npc.equipment-hold-item"),

    SKIN_LOADING("skin.loading"),
    SKIN_SET("skin.set"),
    SKIN_NOT_FOUND("skin.not-found"),
    SKIN_URL_DISABLED("skin.url-disabled"),

    PROMPT_NAME("prompt.name"),
    PROMPT_SKIN("prompt.skin"),
    PROMPT_PHRASE("prompt.phrase"),
    PROMPT_ACTION("prompt.action"),
    PROMPT_PRICE("prompt.price"),
    PROMPT_NPC_ID("prompt.npc-id"),
    PROMPT_HOLOGRAM_ID("prompt.hologram-id"),
    PROMPT_HOLOGRAM_LINE("prompt.hologram-line"),
    PROMPT_CANCEL_HINT("prompt.cancel-hint"),
    PROMPT_CANCELLED("prompt.cancelled"),
    PROMPT_EXPIRED("prompt.expired"),

    GENERATOR_PLACED("generator.placed"),
    GENERATOR_GIVEN("generator.given"),
    GENERATOR_DISABLED("generator.disabled"),
    GENERATOR_WORLD("generator.world"),
    GENERATOR_LIMIT("generator.limit"),
    GENERATOR_REGION("generator.region"),

    SHOP_BOUGHT("shop.bought"),
    SHOP_OUT_OF_STOCK("shop.out-of-stock"),
    SHOP_NOT_ENOUGH_MONEY("shop.not-enough-money"),
    SHOP_OWN("shop.own"),
    SHOP_UNAVAILABLE("shop.unavailable"),
    SHOP_FULL("shop.full"),
    SHOP_HOLD_ITEM("shop.hold-item"),
    SHOP_ITEM_ADDED("shop.item-added"),
    SHOP_INVALID_PRICE("shop.invalid-price"),
    SHOP_RESTOCKED("shop.restocked"),
    SHOP_NOTHING_TO_RESTOCK("shop.nothing-to-restock"),

    HOLOGRAM_CREATED("hologram.created"),
    HOLOGRAM_REMOVED("hologram.removed"),
    HOLOGRAM_UPDATED("hologram.updated"),
    HOLOGRAM_EXISTS("hologram.exists"),
    HOLOGRAM_NOT_FOUND("hologram.not-found"),
    HOLOGRAM_DEFAULT_LINE("hologram.default-line"),
    HOLOGRAM_LIST_HEADER("hologram.list.header"),
    HOLOGRAM_LIST_ENTRY("hologram.list.entry"),
    HOLOGRAM_LIST_EMPTY("hologram.list.empty");

    private static final String ROOT = "messages.";

    private final String path;

    Lang(String path) {
        this.path = path;
    }

    public String path() {
        return ROOT + path;
    }
}
