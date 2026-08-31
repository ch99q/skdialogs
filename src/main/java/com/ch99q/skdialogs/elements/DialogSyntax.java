package com.ch99q.skdialogs.elements;

import org.skriptlang.skript.registration.SyntaxRegistry;

/**
 * Every syntax element the addon provides, registered in one place. Skript's registration API takes
 * each element explicitly rather than scanning the jar, so a new element is only live once it is
 * listed here.
 */
public final class DialogSyntax {
    private DialogSyntax() {}

    public static void registerAll(SyntaxRegistry registry) {
        SecDialog.register(registry);
        SecDropdown.register(registry);

        EffBody.register(registry);
        EffButton.register(registry);
        EffClose.register(registry);
        EffInput.register(registry);
        EffListEntry.register(registry);
        EffOption.register(registry);
        EffOptionEntry.register(registry);
        EffServerLink.register(registry);
        EffShow.register(registry);

        EvtDialog.register(registry);
        ExprClicked.register(registry);
        ExprInputValue.register(registry);
    }
}
