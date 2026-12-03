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

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonValue;

public class SupportedProgramMergerTest {
  private static final String CODE = "code";
  private static final String NAME = "name";
  private static final String SUPPORTED_PROGRAMS = "supportedPrograms";
  private static final String SUPPORT_ACTIVE = "supportActive";
  private static final String SUPPORT_START_DATE = "supportStartDate";
  private static final String SUPPORT_LOCALLY_FULFILLED = "supportLocallyFulfilled";
  private static final String FAMILY_PLANNING = "PRG001";
  private static final String HIV = "HIV";

  private final JsonObject familyPlanning = Json.createObjectBuilder()
      .add(CODE, FAMILY_PLANNING)
      .add(SUPPORT_ACTIVE, true)
      .add(SUPPORT_START_DATE, "2020-01-01")
      .add(SUPPORT_LOCALLY_FULFILLED, false)
      .build();

  private final JsonObject facility = Json.createObjectBuilder()
      .add(CODE, "HC01")
      .add(NAME, "Comfort Health Clinic")
      .add(SUPPORTED_PROGRAMS, Json.createArrayBuilder().add(familyPlanning))
      .build();

  @Test
  public void shouldAddProgramAndKeepOtherProgramsAndFieldsOfFacility() {
    JsonObject hiv = Json.createObjectBuilder()
        .add(CODE, HIV)
        .add(SUPPORT_START_DATE, "2026-12-01")
        .build();

    JsonObject merged = merge(hiv);

    List<JsonObject> programs = supportedPrograms(merged);
    assertThat(codes(programs), contains(FAMILY_PLANNING, HIV));
    assertThat(programs.get(0), is(familyPlanning));
    assertThat(merged.getString(NAME), is("Comfort Health Clinic"));
  }

  @Test
  public void shouldUpdateOnlyNonBlankValuesOfSupportedProgram() {
    JsonObject update = Json.createObjectBuilder()
        .add(CODE, FAMILY_PLANNING)
        .add(SUPPORT_ACTIVE, "")
        .add(SUPPORT_LOCALLY_FULFILLED, "true")
        .build();

    List<JsonObject> programs = supportedPrograms(merge(update));

    assertThat(codes(programs), contains(FAMILY_PLANNING));
    assertThat(programs.get(0).get(SUPPORT_ACTIVE), is(JsonValue.TRUE));
    assertThat(programs.get(0).getString(SUPPORT_START_DATE), is("2020-01-01"));
    assertThat(programs.get(0).getString(SUPPORT_LOCALLY_FULFILLED), is("true"));
  }

  private JsonObject merge(JsonObject program) {
    return SupportedProgramMerger.merge(facility, Collections.singletonList(program));
  }

  private static List<JsonObject> supportedPrograms(JsonObject facility) {
    return facility.getJsonArray(SUPPORTED_PROGRAMS).getValuesAs(JsonObject.class);
  }

  private static List<String> codes(List<JsonObject> programs) {
    return programs.stream()
        .map(program -> program.getString(CODE))
        .collect(Collectors.toList());
  }
}
