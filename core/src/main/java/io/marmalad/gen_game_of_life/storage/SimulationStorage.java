package io.marmalad.gen_game_of_life.storage;

import com.badlogic.gdx.files.FileHandle;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;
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
    private static final int MAX_DIMENSION = 1000;

    private SimulationStorage() {}

    public static void save(FileHandle file, GridModel gridModel, SimulationMode mode) throws IOException {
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

            out.writeInt(gridModel.getBasicFood());
            out.writeInt(gridModel.getMaxFood());
            out.writeFloat(gridModel.getFoodRegen());
            out.writeInt(gridModel.getBasicEnergy());
            out.writeInt(gridModel.getMaxEnergy());
            out.writeFloat(gridModel.getMutationChance());

            out.writeInt(CellCodec.getLowMetabolicFoodIntake());
            out.writeInt(CellCodec.getHighMetabolicFoodIntake());
            out.writeInt(CellCodec.getLowMetabolicEnergyCost());
            out.writeInt(CellCodec.getHighMetabolicEnergyCost());
            out.writeInt(CellCodec.getLowMetabolicBirthFoodCost());
            out.writeInt(CellCodec.getHighMetabolicBirthFoodCost());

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

            gridModel.setBasicFood(basicFood);
            gridModel.setMaxFood(maxFood);
            gridModel.setFoodRegen(foodRegen);
            gridModel.setBasicEnergy(basicEnergy);
            gridModel.setMaxEnergy(maxEnergy);
            gridModel.setMutationChance(mutationChance);

            CellCodec.setLowMetabolicFoodIntake(lowIntake);
            CellCodec.setHighMetabolicFoodIntake(highIntake);
            CellCodec.setLowMetabolicEnergyCost(lowCost);
            CellCodec.setHighMetabolicEnergyCost(highCost);
            CellCodec.setLowMetabolicBirthFoodCost(lowBirthCost);
            CellCodec.setHighMetabolicBirthFoodCost(highBirthCost);

            return mode;
        }
    }
}
