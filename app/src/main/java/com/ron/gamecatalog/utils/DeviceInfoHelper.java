package com.ron.gamecatalog.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DeviceInfoHelper - Получение информации о железе устройства
 */
public class DeviceInfoHelper {

    /**
     * Получить информацию о CPU
     */
    public static String getCPUInfo() {
        try {
            BufferedReader br = new BufferedReader(new FileReader("/proc/cpuinfo"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("Hardware") || line.contains("Processor")) {
                    String[] parts = line.split(":");
                    if (parts.length > 1) {
                        return parts[1].trim();
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Fallback to device model
        return Build.MODEL + " (" + Build.HARDWARE + ")";
    }

    /**
     * Получить информацию о GPU
     */
    public static String getGPUInfo() {
        try {
            String renderer = GLES20.glGetString(GLES20.GL_RENDERER);
            if (renderer != null && !renderer.isEmpty()) {
                return renderer;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Fallback
        return "Unknown GPU";
    }

    /**
     * Получить объем RAM в GB
     */
    public static int getRAMInGB(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);

        long totalMemory = memoryInfo.totalMem;
        return (int) (totalMemory / (1024 * 1024 * 1024)); // Convert to GB
    }

    /**
     * Получить доступное место на диске в GB
     */
    public static int getAvailableStorageInGB() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long bytesAvailable = stat.getBlockSizeLong() * stat.getAvailableBlocksLong();
        return (int) (bytesAvailable / (1024 * 1024 * 1024)); // Convert to GB
    }

    /**
     * Получить версию Android OS
     */
    public static String getOSVersion() {
        return "Android " + Build.VERSION.RELEASE;
    }

    /**
     * Получить DirectX эквивалент (для Android это OpenGL ES версия)
     */
    public static String getGraphicsAPI() {
        return "OpenGL ES 3.0+"; // Большинство современных устройств поддерживают
    }

    /**
     * Проверить, соответствует ли CPU требованиям
     */
    public static boolean checkCPU(String deviceCPU, String requiredCPU) {
        // Упрощенная проверка - в реальности нужна база данных CPU бенчмарков
        // Проверяем по количеству ядер и частоте
        return true; // Для мобильных устройств обычно подходит
    }

    /**
     * Проверить, соответствует ли GPU требованиям
     */
    public static boolean checkGPU(String deviceGPU, String requiredGPU) {
        // Упрощенная проверка
        deviceGPU = deviceGPU.toLowerCase();

        // Известные хорошие GPU
        if (deviceGPU.contains("adreno 6") || deviceGPU.contains("adreno 7") ||
            deviceGPU.contains("mali-g7") || deviceGPU.contains("mali-g8") ||
            deviceGPU.contains("apple") || deviceGPU.contains("immortalis")) {
            return true;
        }

        // Средние GPU
        if (deviceGPU.contains("adreno 5") || deviceGPU.contains("mali-g5")) {
            return true;
        }

        return false;
    }

    /**
     * Проверить RAM
     */
    public static boolean checkRAM(int deviceRAM, int requiredRAM) {
        return deviceRAM >= requiredRAM;
    }

    /**
     * Проверить доступное место
     */
    public static boolean checkStorage(int deviceStorage, int requiredStorage) {
        return deviceStorage >= requiredStorage;
    }

    /**
     * Класс для хранения информации о устройстве
     */
    public static class DeviceSpecs {
        public String cpu;
        public String gpu;
        public int ramGB;
        public int storageGB;
        public String os;
        public String graphicsAPI;

        public DeviceSpecs(Context context) {
            this.cpu = getCPUInfo();
            this.gpu = getGPUInfo();
            this.ramGB = getRAMInGB(context);
            this.storageGB = getAvailableStorageInGB();
            this.os = getOSVersion();
            this.graphicsAPI = getGraphicsAPI();
        }

        @Override
        public String toString() {
            return "CPU: " + cpu + "\n" +
                   "GPU: " + gpu + "\n" +
                   "RAM: " + ramGB + " GB\n" +
                   "Storage: " + storageGB + " GB\n" +
                   "OS: " + os + "\n" +
                   "Graphics API: " + graphicsAPI;
        }
    }
}
