package com.pihu.hillclimb.data;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvRunStore implements Repository<RunRecord> {
    private final File file;

    public CsvRunStore(String filePath) {
        this.file = new File(filePath);
    }

    @Override
    public void save(RunRecord item) throws GameDataException {
        if (item == null) {
            throw new GameDataException("Cannot save null run record");
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        StringBuilder line = new StringBuilder();
        line.append(item.getStageId()).append(',')
                .append(item.getDistance()).append(',')
                .append(item.getCoins()).append(',')
                .append(item.getTimeMs()).append('\n');

        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write(line.toString());
        } catch (IOException e) {
            throw new GameDataException("Failed to write CSV run log", e);
        }
    }

    @Override
    public List<RunRecord> findAll() throws GameDataException {
        List<RunRecord> list = new ArrayList<>();
        if (!file.exists()) {
            return list;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String row;
            while ((row = reader.readLine()) != null) {
                if (row.trim().isEmpty()) {
                    continue;
                }
                String[] parts = row.split(",");
                if (parts.length != 4) {
                    continue;
                }
                String stage = parts[0];
                int dist = Integer.parseInt(parts[1]);
                int coins = Integer.parseInt(parts[2]);
                long time = Long.parseLong(parts[3]);
                list.add(new RunRecord(stage, dist, coins, time));
            }
        } catch (IOException | NumberFormatException e) {
            throw new GameDataException("Failed to read CSV run log", e);
        }
        return list;
    }

    @Override
    public void clear() throws GameDataException {
        if (!file.exists()) {
            return;
        }
        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write("");
        } catch (IOException e) {
            throw new GameDataException("Failed to clear CSV run log", e);
        }
    }
}