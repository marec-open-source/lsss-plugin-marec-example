package no.marec.example;

import no.marec.lsss.api.ApiVersion;
import no.marec.lsss.api.LsssAccess;
import no.marec.lsss.api.LsssPlugin;
import no.marec.lsss.api.LsssPluginLoader;

public final class MarecExamplePluginLoader implements LsssPluginLoader {
    public MarecExamplePluginLoader() {
    }

    @Override
    public ApiVersion getCompatibleApiVersion() {
        return new ApiVersion(ApiVersion.CURRENT_MAJOR_VERSION, ApiVersion.CURRENT_MINOR_VERSION);
    }

    @Override
    public String getId() {
        return "MarecExample";
    }

    @Override
    public String getLabel() {
        return "MAREC example";
    }

    @Override
    public String getIconResource() {
        return "no/marec/example/resources/images/icon.svg";
    }

    @Override
    public LsssPlugin createPlugin(LsssAccess lsssAccess) {
        return new MarecExamplePlugin(lsssAccess);
    }
}
