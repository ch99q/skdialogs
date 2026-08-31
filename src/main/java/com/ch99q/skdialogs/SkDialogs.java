package com.ch99q.skdialogs;

import ch.njol.skript.Skript;
import com.ch99q.skdialogs.elements.DialogSyntax;
import com.ch99q.skdialogs.paper.PaperDialogs;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.skriptlang.skript.addon.SkriptAddon;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValueRegistry;

/**
 * Plugin entry point: registers the addon's syntax with Skript, teaches Skript how to read the
 * submitting player out of a dialog click event, and closes a dialog when its exit button is pressed.
 */
public final class SkDialogs extends JavaPlugin {

    @Override
    public void onEnable() {
        SkriptAddon addon = Skript.instance().registerAddon(SkDialogs.class, getName());
        DialogSyntax.registerAll(addon.syntaxRegistry());
        registerPlayerValue(addon);
        registerClickListener();
    }

    private void registerPlayerValue(SkriptAddon addon) {
        addon.registry(EventValueRegistry.class).register(EventValue.simple(
                PlayerCustomClickEvent.class, Player.class, PaperDialogs::playerOf));
    }

    /** Listens for dialog clicks so navigation buttons open their target and kept-open exits close. */
    private void registerClickListener() {
        Listener listener = new Listener() { };
        getServer().getPluginManager().registerEvent(
                PlayerCustomClickEvent.class, listener, EventPriority.MONITOR,
                (ignored, event) -> PaperDialogs.onClick((PlayerCustomClickEvent) event), this);
    }
}
