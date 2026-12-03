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
import static org.apache.commons.lang3.StringUtils.strip;

import org.openlmis.converter.Converter;
import org.openlmis.converter.Mapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.json.JsonObject;

/**
 * Seeds SupportedPrograms.csv on its own: adds the listed programs to facilities that already
 * exist, or updates them, and saves each facility once.
 */
@Service
public class SupportedProgramService extends BaseCommunicationService {
  public static final String FACILITY_CODE = "facilityCode";

  @Autowired
  private FacilityService facilityService;

  @Autowired
  private ProgramService programService;

  @Autowired
  private Converter converter;

  @Override
  protected String getUrl() {
    return "/api/facilities";
  }

  /**
   * A row is not a resource of its own, so there is nothing to find. {@link #seed} saves the
   * facilities the rows belong to.
   */
  @Override
  public JsonObject findUnique(JsonObject object) {
    return null;
  }

  /**
   * Adds or updates the supported programs listed in the rows. Rows with an unknown facility or
   * program are logged and skipped.
   */
  public void seed(List<Map<String, String>> rows, List<Mapping> mappings) {
    if (!configuration.isUpdateAllowed()) {
      logger.info("Update has been disabled. Skipping supported programs.");
      return;
    }

    groupByFacilityId(rows, mappings).forEach(this::updateFacility);
  }

  private Map<String, List<JsonObject>> groupByFacilityId(List<Map<String, String>> rows,
      List<Mapping> mappings) {
    Map<String, List<JsonObject>> programsByFacilityId = new LinkedHashMap<>();

    for (Map<String, String> row : rows) {
      JsonObject supportedProgram = converter.convert(row, mappings);
      JsonObject facility = findByCode(facilityService, row.get(FACILITY_CODE));
      JsonObject program = findByCode(programService, supportedProgram.getString(CODE, null));

      if (null == facility) {
        logger.error("Facility does not exist. Skipping row {}", row);
      } else if (null == program) {
        logger.error("Program does not exist. Skipping row {}", row);
      } else {
        programsByFacilityId
            .computeIfAbsent(facility.getString(ID), id -> new ArrayList<>())
            .add(supportedProgram);
      }
    }

    return programsByFacilityId;
  }

  private void updateFacility(String facilityId, List<JsonObject> supportedPrograms) {
    JsonObject facility = facilityService.findById(facilityId);
    logger.info("Updating supported programs of facility {}", facility.getString(CODE));

    JsonObject updated = SupportedProgramMerger.merge(facility, supportedPrograms);
    facilityService.updateResource(updated, facilityId);
  }

  private static JsonObject findByCode(BaseCommunicationService service, String code) {
    return isBlank(code) ? null : service.findByCode(strip(code));
  }
}
