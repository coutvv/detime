package com.lomovtsev.detime.names;

import com.lomovtsev.detime.names.monthday.RepublicanDay;

/**
 * The five (or six in a leap year) complementary days at the end of a Republican year.
 * Historically also called {@code sans-culottides}.
 */
public enum DayOfOlympicWeek implements RepublicanDay {
    LA_FETE_DE_LA_VERTU("La Fête de la Vertu"),
    LA_FETE_DU_GENIE("La Fête du Génie"),
    LA_FETE_DU_TRAVAIL("La Fête du Travail"),
    LA_FETE_DE_L_OPINION("La Fête de l'Opinion"),
    LA_FETE_DES_RECOMPENSES("La Fête des Récompenses"),
    LA_FETE_DE_LA_REVOLUTION("La Fête de la Révolution");

    private final String displayName;

    DayOfOlympicWeek(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
