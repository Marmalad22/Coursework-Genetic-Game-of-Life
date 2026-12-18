package io.marmalad.gen_game_of_life.model;

public enum GenomePreset {
    LIFE("Life (B3/S23)", "3", "23"),
    HIGHLIFE("HighLife (B36/S23)", "36", "23"),
    SEEDS("Seeds (B2/S)", "2", ""),
    MAZE("Maze (B3/S12345)", "3", "12345"),
    MAZECTRIC("Mazectric (B3/S1234)", "3", "1234"),
    DAY_AND_NIGHT("Day & Night (B3678/S34678)", "3678", "34678"),
    REPLICATOR("Replicator (B1357/S1357)", "1357", "1357"),
    DIAMOEBA("Diamoeba (B35678/S5678)", "35678", "5678"),
    ANNEAL("Anneal (B4678/S35678)", "4678", "35678"),
    LIFE_WITHOUT_DEATH("Life without Death (B3/S012345678)", "3", "012345678"),
    LIVE_FREE_OR_DIE("Live Free or Die (B2/S0)", "2", "0"),
    DOTLIFE("DotLife (B3/S023)", "3", "023"),
    TWO_BY_TWO("2x2 (B36/S125)", "36", "125"),
    MORLEY("Morley (B368/S245)", "368", "245"),
    CORAL("Coral (B3/S45678)", "3", "45678"),
    GNARL("Gnarl (B1/S1)", "1", "1"),
    WALLED_CITIES("Walled Cities (B45678/S2345)", "45678", "2345"),
    CUSTOM("Своё", null, null);

    private final String title;
    private final long mask;

    GenomePreset(String title, String born, String survive) {
        this.title = title;
        this.mask = (born == null) ? -1L : pack(born, survive);
    }

    private static long pack(String born, String survive) {
        long result = 0L;
        for (int i = 0; i < born.length(); i++) {
            int n = born.charAt(i) - '0';
            if (n >= 0 && n <= 8) {
                result = CellCodec.setBornRule(result, n, true);
            }
        }
        for (int i = 0; i < survive.length(); i++) {
            int n = survive.charAt(i) - '0';
            if (n >= 0 && n <= 8) {
                result = CellCodec.setSurvivalRule(result, n, true);
            }
        }
        return result;
    }

    public long getMask() {
        return mask;
    }

    public static GenomePreset match(long genome) {
        long bsOnly = CellCodec.setFastMetabolism(CellCodec.getGenome(genome), false);
        for (GenomePreset preset : values()) {
            if (preset != CUSTOM && preset.mask == bsOnly) {
                return preset;
            }
        }
        return CUSTOM;
    }

    @Override
    public String toString() {
        return title;
    }
}
