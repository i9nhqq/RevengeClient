package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;

/** Shows your own nametag in third person. Logic lives in the renderer mixins. */
public class OwnNametag extends Module {
    public OwnNametag() { super("Own Nametag", Category.VISUAL, false); }
}
