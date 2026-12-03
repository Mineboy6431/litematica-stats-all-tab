package dev.litematicastats;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.litematicastats.gui.GuiStatsConfigs;

/** Opens the settings screen from the config button of Mod Menu. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new GuiStatsConfigs(parent);
    }
}
