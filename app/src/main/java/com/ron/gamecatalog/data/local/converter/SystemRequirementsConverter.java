package com.ron.gamecatalog.data.local.converter;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ron.gamecatalog.data.model.SystemRequirement;
import java.lang.reflect.Type;
import java.util.List;

/**
 * SystemRequirementsConverter - Конвертер для хранения списка требований в Room
 */
public class SystemRequirementsConverter {
    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromRequirementsList(List<SystemRequirement> requirements) {
        if (requirements == null) {
            return null;
        }
        return gson.toJson(requirements);
    }

    @TypeConverter
    public static List<SystemRequirement> toRequirementsList(String requirementsString) {
        if (requirementsString == null) {
            return null;
        }
        Type listType = new TypeToken<List<SystemRequirement>>() {}.getType();
        return gson.fromJson(requirementsString, listType);
    }
}
