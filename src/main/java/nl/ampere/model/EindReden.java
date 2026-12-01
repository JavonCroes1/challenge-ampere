package nl.ampere.model;

/** Waarom een afschakeling (pauze) is beëindigd. */
public enum EindReden {
    /** Het verbruik was weer laag genoeg. */
    AUTOMATISCH,
    /** Een bewoner heeft voorrang gevraagd. */
    VOORRANG,
    /** De verbinding met de micro:bit was weg. */
    VERBINDING_WEG
}
