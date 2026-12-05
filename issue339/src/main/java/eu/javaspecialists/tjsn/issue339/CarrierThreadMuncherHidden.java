package eu.javaspecialists.tjsn.issue339;

import java.lang.invoke.MethodHandles;

public class CarrierThreadMuncherHidden extends
        CarrierThreadMuncher {
    public static void main(String... args)
            throws Exception {
        new CarrierThreadMuncherHidden().run();
    }

    @Override
    protected void createJammedClass(byte[] bytes) {
        var lookup = MethodHandles.lookup();
        try {
            var hidden = lookup.defineHiddenClass(
                    bytes, false);
            hidden.ensureInitialized(
                    hidden.lookupClass());
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }
}