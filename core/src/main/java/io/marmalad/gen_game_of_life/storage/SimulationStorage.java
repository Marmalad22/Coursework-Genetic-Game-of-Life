package io.marmalad.gen_game_of_life.storage;

import com.badlogic.gdx.files.FileHandle;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationConfig;
import io.marmalad.gen_game_of_life.model.SimulationMode;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class SimulationStorage {
    private static final int MAGIC = 0x474F4C31;
    private static final int VERSION = 1;

    private SimulationStorage() {}

    public static void save(FileHandle file, GridModel gridModel, SimulationMode mode) throws IOException {
        SimulationConfig config = gridModel.getConfig();
        try (DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(new GZIPOutputStream(file.write(false)))
        )) {
            out.writeInt(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(mode.ordinal());

            int width = gridModel.getWidth();
            int height = gridModel.getHeight();
            out.writeInt(width);
            out.writeInt(height);

            out.writeLong(gridModel.getGlobalRule());
            out.writeLong(gridModel.getSpecificRule());
            out.writeLong(gridModel.getGeneticRule());

            out.writeInt(config.getBasicFood());
            out.writeInt(config.getMaxFood());
            out.writeFloat(config.getFoodRegen());
            out.writeInt(config.getBasicEnergy());
            out.writeInt(config.getMaxEnergy());
            out.writeFloat(config.getMutationChance());

            out.writeInt(config.getLowMetabolicFoodIntake());
            out.writeInt(config.getHighMetabolicFoodIntake());
            out.writeInt(config.getLowMetabolicEnergyCost());
            out.writeInt(config.getHighMetabolicEnergyCost());
            out.writeInt(config.getLowMetabolicBirthFoodCost());
            out.writeInt(config.getHighMetabolicBirthFoodCost());

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    out.writeLong(gridModel.getCurrentGridElementAt(x, y));
                }
            }
        }
    }

    public static SimulationMode load(FileHandle file, GridModel gridModel) throws IOException {
        try (DataInputStream in = new DataInputStream(
            new BufferedInputStream(new GZIPInputStream(file.read()))
        )) {
            int magic = in.readInt();
            if (magic != MAGIC) {
                throw new IOException("Неверный формат файла");
            }

            int version = in.readInt();
            if (version != VERSION) {
                throw new IOException("Неподдерживаемая версия файла: " + version);
            }

            int modeOrdinal = in.readInt();
            SimulationMode[] modes = SimulationMode.values();
            if (modeOrdinal < 0 || modeOrdinal >= modes.length) {
                throw new IOException("Некорректный режим симуляции");
            }
            SimulationMode mode = modes[modeOrdinal];

            int width = in.readInt();
            int height = in.readInt();
            if (width < GridModel.MIN_SIZE || width > GridModel.MAX_SIZE
                || height < GridModel.MIN_SIZE || height > GridModel.MAX_SIZE) {
                throw new IOException("Некорректный размер поля: " + width + "x" + height);
            }

            long globalRule = in.readLong();
            long specificRule = in.readLong();
            long geneticRule = in.readLong();

            int basicFood = in.readInt();
            int maxFood = in.readInt();
            float foodRegen = in.readFloat();
            int basicEnergy = in.readInt();
            int maxEnergy = in.readInt();
            float mutationChance = in.readFloat();

            int lowIntake = in.readInt();
            int highIntake = in.readInt();
            int lowCost = in.readInt();
            int highCost = in.readInt();
            int lowBirthCost = in.readInt();
            int highBirthCost = in.readInt();

            long[] cells = new long[width * height];
            for (int i = 0; i < cells.length; i++) {
                cells[i] = in.readLong();
            }

            gridModel.replaceGrid(width, height, cells);
            gridModel.setGlobalRule(globalRule);
            gridModel.setSpecificRule(specificRule);
            gridModel.setGeneticRule(geneticRule);

            SimulationConfig config = gridModel.getConfig();
            config.setBasicFood(basicFood);
            config.setMaxFood(maxFood);
            config.setFoodRegen(foodRegen);
            config.setBasicEnergy(basicEnergy);
            config.setMaxEnergy(maxEnergy);
            config.setMutationChance(mutationChance);

            config.setLowMetabolicFoodIntake(lowIntake);
            config.setHighMetabolicFoodIntake(highIntake);
            config.setLowMetabolicEnergyCost(lowCost);
            config.setHighMetabolicEnergyCost(highCost);
            config.setLowMetabolicBirthFoodCost(lowBirthCost);
            config.setHighMetabolicBirthFoodCost(highBirthCost);

            return mode;
        }
    }
}
