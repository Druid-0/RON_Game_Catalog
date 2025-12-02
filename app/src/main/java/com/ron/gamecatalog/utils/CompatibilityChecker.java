package com.ron.gamecatalog.utils;

import android.content.Context;
import com.ron.gamecatalog.data.model.SystemRequirement;
import java.util.List;

/**
 * CompatibilityChecker - Проверка совместимости игры с устройством
 */
public class CompatibilityChecker {

    public enum CompatibilityStatus {
        RUNNABLE,      // Устройство соответствует рекомендуемым требованиям
        MAYBE,         // Соответствует минимальным требованиям
        NOT_RUNNABLE   // Не соответствует даже минимальным требованиям
    }

    public static class CompatibilityResult {
        public CompatibilityStatus status;
        public String message;
        public int cpuScore;      // 0-100
        public int gpuScore;      // 0-100
        public int ramScore;      // 0-100
        public int storageScore;  // 0-100
        public int overallScore;  // 0-100

        public DeviceInfoHelper.DeviceSpecs deviceSpecs;
        public SystemRequirement minRequirements;
        public SystemRequirement recommendedRequirements;

        public CompatibilityResult() {
            this.cpuScore = 0;
            this.gpuScore = 0;
            this.ramScore = 0;
            this.storageScore = 0;
            this.overallScore = 0;
        }

        public String getStatusText() {
            switch (status) {
                case RUNNABLE:
                    return "✓ Runnable";
                case MAYBE:
                    return "⚠ Maybe Runnable";
                case NOT_RUNNABLE:
                    return "✗ Not Runnable";
                default:
                    return "Unknown";
            }
        }

        public String getStatusColor() {
            switch (status) {
                case RUNNABLE:
                    return "#10B981"; // Green
                case MAYBE:
                    return "#F59E0B"; // Orange
                case NOT_RUNNABLE:
                    return "#EF4444"; // Red
                default:
                    return "#94A3B8"; // Gray
            }
        }
    }

    /**
     * Проверить совместимость игры с устройством
     */
    public static CompatibilityResult checkCompatibility(Context context, List<SystemRequirement> requirements) {
        CompatibilityResult result = new CompatibilityResult();

        // Получаем характеристики устройства
        result.deviceSpecs = new DeviceInfoHelper.DeviceSpecs(context);

        // Находим минимальные и рекомендуемые требования
        for (SystemRequirement req : requirements) {
            if ("minimum".equalsIgnoreCase(req.getRequirementType())) {
                result.minRequirements = req;
            } else if ("recommended".equalsIgnoreCase(req.getRequirementType())) {
                result.recommendedRequirements = req;
            }
        }

        if (result.minRequirements == null) {
            result.status = CompatibilityStatus.MAYBE;
            result.message = "No requirements information available";
            result.overallScore = 50;
            return result;
        }

        // Проверяем RAM
        result.ramScore = calculateRAMScore(
            result.deviceSpecs.ramGB,
            result.minRequirements.getRamGb(),
            result.recommendedRequirements != null ? result.recommendedRequirements.getRamGb() : result.minRequirements.getRamGb() * 2
        );

        // Проверяем Storage
        result.storageScore = calculateStorageScore(
            result.deviceSpecs.storageGB,
            result.minRequirements.getStorageGb(),
            result.recommendedRequirements != null ? result.recommendedRequirements.getStorageGb() : result.minRequirements.getStorageGb()
        );

        // Проверяем CPU (упрощенная проверка)
        result.cpuScore = calculateCPUScore(result.deviceSpecs.cpu);

        // Проверяем GPU (упрощенная проверка)
        result.gpuScore = calculateGPUScore(result.deviceSpecs.gpu);

        // Общий счет
        result.overallScore = (result.ramScore + result.storageScore + result.cpuScore + result.gpuScore) / 4;

        // Определяем статус
        if (result.overallScore >= 80) {
            result.status = CompatibilityStatus.RUNNABLE;
            result.message = "Your device meets or exceeds the recommended requirements! 🎮";
        } else if (result.overallScore >= 50) {
            result.status = CompatibilityStatus.MAYBE;
            result.message = "Your device meets minimum requirements. Game may run with reduced settings. ⚠️";
        } else {
            result.status = CompatibilityStatus.NOT_RUNNABLE;
            result.message = "Your device does not meet minimum requirements. Game may not run properly. ❌";
        }

        return result;
    }

    private static int calculateRAMScore(int deviceRAM, int minRAM, int recommendedRAM) {
        if (deviceRAM >= recommendedRAM) {
            return 100;
        } else if (deviceRAM >= minRAM) {
            // Linear interpolation between min and recommended
            return 50 + (int) (50.0 * (deviceRAM - minRAM) / (recommendedRAM - minRAM));
        } else if (deviceRAM >= minRAM * 0.75) {
            return 40;
        } else {
            return (int) (40.0 * deviceRAM / (minRAM * 0.75));
        }
    }

    private static int calculateStorageScore(int deviceStorage, int minStorage, int recommendedStorage) {
        if (deviceStorage >= recommendedStorage) {
            return 100;
        } else if (deviceStorage >= minStorage) {
            return 50 + (int) (50.0 * (deviceStorage - minStorage) / Math.max(1, recommendedStorage - minStorage));
        } else if (deviceStorage >= minStorage * 0.8) {
            return 40;
        } else {
            return (int) (40.0 * deviceStorage / (minStorage * 0.8));
        }
    }

    private static int calculateCPUScore(String cpu) {
        cpu = cpu.toLowerCase();

        // Snapdragon 8 series
        if (cpu.contains("8 gen") || cpu.contains("888") || cpu.contains("8+")) {
            return 100;
        }
        // Snapdragon 7 series
        if (cpu.contains("7 gen") || cpu.contains("778") || cpu.contains("780")) {
            return 85;
        }
        // Mediatek Dimensity 9000+
        if (cpu.contains("dimensity 9") || cpu.contains("dimensity 8")) {
            return 90;
        }
        // Snapdragon 6 series
        if (cpu.contains("6 gen") || cpu.contains("695")) {
            return 70;
        }
        // Older flagships
        if (cpu.contains("865") || cpu.contains("870")) {
            return 85;
        }

        // Default for unknown CPUs
        return 60;
    }

    private static int calculateGPUScore(String gpu) {
        gpu = gpu.toLowerCase();

        // Adreno 7xx series
        if (gpu.contains("adreno 7") || gpu.contains("adreno 740") || gpu.contains("adreno 730")) {
            return 100;
        }
        // Adreno 6xx series (high-end)
        if (gpu.contains("adreno 660") || gpu.contains("adreno 650")) {
            return 90;
        }
        // Adreno 6xx series (mid-range)
        if (gpu.contains("adreno 6")) {
            return 75;
        }
        // Mali G7x series
        if (gpu.contains("mali-g7") || gpu.contains("mali g7")) {
            return 85;
        }
        // Mali G5x series
        if (gpu.contains("mali-g5") || gpu.contains("mali g5")) {
            return 70;
        }
        // Apple GPU
        if (gpu.contains("apple")) {
            return 95;
        }
        // Immortalis
        if (gpu.contains("immortalis")) {
            return 90;
        }

        // Default for unknown GPUs
        return 55;
    }
}
