/*
 * This program is part of the OpenLMIS logistics management information system platform software.
 * Copyright © 2017 VillageReach
 *
 * This program is free software: you can redistribute it and/or modify it under the terms
 * of the GNU Affero General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version.
 *  
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. 
 * See the GNU Affero General Public License for more details. You should have received a copy of
 * the GNU Affero General Public License along with this program. If not, see
 * http://www.gnu.org/licenses.  For additional information contact info@OpenLMIS.org. 
 */

package org.openlmis.upload;

import static org.apache.commons.lang3.StringUtils.isBlank;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.json.JsonString;
import javax.json.JsonValue;

/**
 * Adds programs to the supported programs of a facility, or updates them, leaving every other
 * field and every other program of the facility as it is.
 */
final class SupportedProgramMerger {
  private static final String CODE = "code";
  private static final String SUPPORTED_PROGRAMS = "supportedPrograms";

  private static final JsonObject NEW_PROGRAM = Json.createObjectBuilder()
      .add("supportActive", true)
      .add("supportLocallyFulfilled", false)
      .build();

  private SupportedProgramMerger() {
  }

  /**
   * Returns the facility with the given programs merged into its supported programs, matched by
   * code. Only non-blank values are taken from the given programs, so a blank cell keeps the
   * current value, and a new program is active and not locally fulfilled unless stated otherwise.
   */
  static JsonObject merge(JsonObject facility, List<JsonObject> programs) {
    Map<String, JsonObject> supportedPrograms = new LinkedHashMap<>();
    for (JsonObject existing : supportedProgramsOf(facility)) {
      supportedPrograms.put(codeOf(existing), existing);
    }

    for (JsonObject program : programs) {
      JsonObject current = supportedPrograms.getOrDefault(codeOf(program), NEW_PROGRAM);
      supportedPrograms.put(codeOf(program), overwrite(current, program));
    }

    JsonArrayBuilder merged = Json.createArrayBuilder();
    supportedPrograms.values().forEach(merged::add);

    return copyOf(facility).add(SUPPORTED_PROGRAMS, merged).build();
  }

  private static List<JsonObject> supportedProgramsOf(JsonObject facility) {
    JsonValue value = facility.get(SUPPORTED_PROGRAMS);
    return value instanceof JsonArray
        ? ((JsonArray) value).getValuesAs(JsonObject.class)
        : Collections.emptyList();
  }

  private static JsonObject overwrite(JsonObject current, JsonObject changes) {
    JsonObjectBuilder builder = copyOf(current);
    changes.forEach((name, value) -> {
      if (!isBlankString(value)) {
        builder.add(name, value);
      }
    });
    return builder.build();
  }

  private static JsonObjectBuilder copyOf(JsonObject object) {
    JsonObjectBuilder builder = Json.createObjectBuilder();
    object.forEach(builder::add);
    return builder;
  }

  private static boolean isBlankString(JsonValue value) {
    return value instanceof JsonString && isBlank(((JsonString) value).getString());
  }

  private static String codeOf(JsonObject program) {
    return program.getString(CODE).toLowerCase(Locale.ENGLISH);
  }
}
