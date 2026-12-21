package statistics;

import domain.Address;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class StatisticsCalculator {
    private static final int MIN_FLOOR = 1;
    private static final int MAX_FLOOR = 5;
    
    public StatisticsResult calculate(List<Address> records) {
        List<Map.Entry<Address, Integer>> duplicates = findDuplicates(records);
        Map<String, Map<Integer, Integer>> floors = countFloorsByCity(records);
        return new StatisticsResult(records.size(), duplicates, floors, 0L);
    }
    
    private List<Map.Entry<Address, Integer>> findDuplicates(List<Address> records) {
        Map<Address, Integer> counter = new HashMap<>();
        for (Address record : records) {
            counter.merge(record, 1, Integer::sum);
        }
        List<Map.Entry<Address, Integer>> duplicates = new ArrayList<>();
        for (Map.Entry<Address, Integer> entry : counter.entrySet()) {
            if (entry.getValue() > 1) {
                duplicates.add(entry);
            }
        }
        duplicates.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return duplicates;
    }
    
    private Map<String, Map<Integer, Integer>> countFloorsByCity(List<Address> records) {
        Map<String, Map<Integer, Integer>> result = new TreeMap<>();
        for (Address record : records) {
            int floor = record.getFloor();
            if (floor < MIN_FLOOR || floor > MAX_FLOOR) {
                continue;
            }
            Map<Integer, Integer> cityFloors = result.computeIfAbsent(
                    record.getCity(), city -> createEmptyFloorMap());
            cityFloors.merge(floor, 1, Integer::sum);
        }
        return result;
    }

    private static Map<Integer, Integer> createEmptyFloorMap() {
        Map<Integer, Integer> floors = new TreeMap<>();
        for (int i = MIN_FLOOR; i <= MAX_FLOOR; i++) {
            floors.put(i, 0);
        }
        return floors;
    }
}
