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
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableMap;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.openlmis.Configuration;
import org.openlmis.converter.Converter;
import org.openlmis.converter.Mapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.json.Json;
import javax.json.JsonObject;

@RunWith(MockitoJUnitRunner.class)
public class SupportedProgramServiceTest {
  private static final String ID = "id";
  private static final String CODE = "code";
  private static final String SUPPORTED_PROGRAMS = "supportedPrograms";
  private static final String HC01 = "HC01";
  private static final String HC02 = "HC02";
  private static final String HIV = "HIV";
  private static final String TB = "TB";
  private static final String UNKNOWN = "UNKNOWN";

  @Mock
  private FacilityService facilityService;

  @Mock
  private ProgramService programService;

  @Mock
  private Converter converter;

  @Mock
  private Configuration configuration;

  @InjectMocks
  private SupportedProgramService supportedProgramService;

  private final List<Mapping> mappings = Collections.emptyList();

  @Before
  public void setUp() {
    when(configuration.isUpdateAllowed()).thenReturn(true);
    givenFacility(HC01);
    givenFacility(HC02);
    givenProgram(HIV);
    givenProgram(TB);
  }

  @Test
  public void shouldSaveEachFacilityOnceWithAllItsPrograms() {
    seed(row(HC01, HIV), row(HC02, HIV), row(HC01, TB));

    verify(facilityService, times(2)).updateResource(any(JsonObject.class), anyString());
    assertThat(savedProgramCodes(HC01), contains(HIV, TB));
    assertThat(savedProgramCodes(HC02), contains(HIV));
  }

  @Test
  public void shouldSkipRowsWithUnknownFacilityOrProgramAndSeedTheRest() {
    seed(row(UNKNOWN, HIV), row(HC01, UNKNOWN), row(HC02, HIV));

    verify(facilityService, times(1)).updateResource(any(JsonObject.class), anyString());
    assertThat(savedProgramCodes(HC02), contains(HIV));
  }

  private void seed(Map<String, String>... rows) {
    supportedProgramService.seed(Arrays.asList(rows), mappings);
  }

  private Map<String, String> row(String facilityCode, String programCode) {
    Map<String, String> row = ImmutableMap.of(
        SupportedProgramService.FACILITY_CODE, facilityCode, "programCode", programCode);
    when(converter.convert(row, mappings))
        .thenReturn(Json.createObjectBuilder().add(CODE, programCode).build());
    return row;
  }

  private void givenFacility(String code) {
    JsonObject facility = Json.createObjectBuilder()
        .add(ID, idOf(code))
        .add(CODE, code)
        .add(SUPPORTED_PROGRAMS, Json.createArrayBuilder())
        .build();
    when(facilityService.findByCode(code)).thenReturn(facility);
    when(facilityService.findById(idOf(code))).thenReturn(facility);
  }

  private void givenProgram(String code) {
    when(programService.findByCode(code))
        .thenReturn(Json.createObjectBuilder().add(CODE, code).build());
  }

  private List<String> savedProgramCodes(String facilityCode) {
    ArgumentCaptor<JsonObject> saved = ArgumentCaptor.forClass(JsonObject.class);
    verify(facilityService).updateResource(saved.capture(), eq(idOf(facilityCode)));
    return saved.getValue().getJsonArray(SUPPORTED_PROGRAMS).getValuesAs(JsonObject.class)
        .stream()
        .map(program -> program.getString(CODE))
        .collect(Collectors.toList());
  }

  private static String idOf(String facilityCode) {
    return facilityCode + "-id";
  }
}
