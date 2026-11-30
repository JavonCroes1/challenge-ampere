package nl.ampere.data;

/**
 * De ene gedeelde databron van de app. Gebruik in elke controller {@code Data.get()},
 * nooit {@code new NepData()}: anders werkt elk scherm met een eigen kopie.
 */
public final class Data {

    // Na de database alleen deze regel aanpassen naar new DatabaseData().
    private static final AmpereData DATA = new NepData();

    private Data() {
    }

    public static AmpereData get() {
        return DATA;
    }
}
