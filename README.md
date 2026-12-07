# OpenLMIS Configuration Tool

This repository contains the code of the OpenLMIS Configuration Tool. It converts
CSV input and mapping files into the JSON files that can be consumed by the OpenLMIS web API and inserts them into the running OpenLMIS instance.

## Prerequisites
* Docker 1.11+
* Docker Compose 1.6+

## Quick start
1. Fork/clone this repository from GitHub.

```shell
git clone https://github.com/OpenLMIS/openlmis-refdata-seed.git
```
2. Build the application by using docker/gradle. After the build steps finish, you should see
'BUILD SUCCESS'.

```shell
docker-compose -f docker-compose.builder.yml run builder
```
3. Execute the generated jar file from the build/libs directory.

```shell
java -jar build/libs/openlmis-refdata-seed-1.0.0-SNAPSHOT.jar
```

4. You can also run the tool in the debug mode (it will listen on port 5005).

```shell
gradle bootRun --debug-jvm
```

## Configuration file

The configuration file must be placed in the same directory as the tool (jar file) itself. 
```shell
# config.properties
host=http://myopenlmis.instance.org
login=administrator
password=password
clientId=user-client
clientSecret=changeme
updateAllowed=true
autoVerifyEmails=false
directory=/home/user/inputFiles
```

## Input files

The input and mapping files are required to have a specific name that corresponds to the entity name.
```
Programs.csv - Programs_mapping.csv
StockCardLineItemReasons.csv - StockCardLineItemReasons_mapping.csv
ValidReasons.csv - ValidReasons_mapping.csv
ValidSources.csv - ValidSources_mapping.csv
ValidDestinations.csv - ValidDestinations_mapping.csv
OrderableDisplayCategories.csv - OrderableDisplayCategories_mapping.csv
FacilityTypes.csv - FacilityTypes_mapping.csv
CommodityTypes.csv - CommodityTypes_mapping.csv
FacilityTypeApprovedProducts.csv - FacilityTypeApprovedProducts_mapping.csv
ProcessingSchedules.csv - ProcessingSchedules_mapping.csv
ProcessingPeriods.csv - ProcessingPeriods_mapping.csv
FacilityOperators.csv - FacilityOperators_mapping.csv
GeographicLevels.csv - GeographicLevels_mapping.csv
GeographicZones.csv - GeographicZones_mapping.csv
Facilities.csv - Facilities_mapping.csv
SupportedPrograms.csv - SupportedPrograms_mapping.csv (seeded on its own after Facilities, unless read through Facilities_mapping.csv)
SupervisoryNodes.csv - SupervisoryNodes_mapping.csv
RequisitionGroups.csv - RequisitionGroups_mapping.csv
SupplyLines.csv - SupplyLines_mapping.csv
Roles.csv - Roles.csv_mapping.csv
Users.csv - Users.csv_mapping.csv
AuthUsers.csv - AuthUsers_mapping.csv
UserContactDetails.csv - UserContactDetails_mapping.csv
InventoryItems.csv - InventoryItems_mapping.csv
CatalogItems.csv - CatalogItems_mapping.csv
```

Each reference data piece has got its own input file. The input files are CSV files that contain a header row with column names and then a list of entries. The mapping file exists for each input file and defines transformation rules.

The tool warns about input it does not use:
* `<file>: columns [...] are not in its mapping file and will be ignored` - a column of an input file
  that no mapping row reads. Its values never reach OpenLMIS. Map the column, or map it as `SKIP` to
  silence the warning.
* `<file> will not be seeded: ...` - a CSV in the input directory that is neither one of the files
  above nor referenced by the mapping of a file that is seeded, e.g. `EmailDetails.csv` without
  `UserContactDetails.csv`.

When processing user-related files, remember that the each `auth_user` needs related `user_contact_details` entity
to be able to authorize. Previously, file `UserContactDetails.csv` was not used, and users emails were specified in `Users.csv` file. 
If the files to process will be created in this form, you should create `UserContactDetails.csv` 
based on `Users.csv` as in the examples in section below.

**Sample input and mapping file**
___

UserContactDetails.csv

| username | phoneNumber | email            | allowNotify |
| -------- | ----------- | ---------------- | ----------- |
| user12   |             | user12@gmail.com | TRUE        |

UserContactDetails_mapping.csv

| from        | to                   | type                         | entityName       | defaultValue  |
| ----------- | -------------------- | ---------------------------- | ---------------- | ------------- |
| username    | referenceDataUserId  | TO_ID_BY_USERNAME            | User             |               |
| phoneNumber | phoneNumber          | DIRECT                       |                  |               |
| allowNotify | allowNotify          | DIRECT                       | GeographicLevel  |               |
| email       | emailDetails         | TO_OBJECT_FROM_FILE_BY_EMAIL | EmailDetails.csv |               |

EmailDetails.csv

| email              | verified    |
| ------------------ | ----------- |
| user12@gmail.com   | TRUE        |

EmailDetails_mapping.csv

| from     | to            | type   | entityName | defaultValue  |
| -------- | --------------| ------ | ---------- | ------------- |
| email    | email         | DIRECT |            |               |
| verified | emailVerified | DIRECT |            |               |

GeographicZones.csv

| code  | name           | level    | parent | catchementpopulation | latitude | longitude |
| ----- | -------------- | -------- | ------ | -------------------- | -------- | --------- |
| malaw | Malawi         | Country  |        |                      |          |           |	
| cwes  | Central West   | Zone     | malaw  |                      |          |           |
| cest  | Central East   | Zone     | malaw  |                      |          |           |


GeographicZones_mapping.csv

| from        | to                   | type              | entityName         | defaultValue  |
| ----------- | -------------------- | ----------------- | ------------------ | ------------- |
| code        | code                 | DIRECT	         |                    |               |
| name        | name                 | DIRECT            |                    |               |
| level       | geographicLevel      | TO_OBJECT_BY_CODE | GeographicLevel    |               |
| parent      | parent               | TO_OBJECT_BY_CODE | GeographicZone     |               |
|             | catchmentPopulation  | USE_DEFAULT       |                    | 0             |
	

InventoryItems_mapping.csv

| from                       | to                         | type                        | entityName  | defaultValue | 
|----------------------------|----------------------------|-----------------------------|-------------|--------------| 
| id                         | id                         | DIRECT                      |             |              | 
| facilityCode               | facility                   | TO_OBJECT_BY_CODE           | Facility    |              | 
| catalogItem                | catalogItem                | FIND_CATALOG_ITEM_TO_OBJECT | CatalogItem |              | 
| programCode                | program                    | TO_OBJECT_BY_CODE           | Program     |              | 
| serialNumber               | equipmentTrackingId        | DIRECT                      |             |              | 
| referenceName              | referenceName              | DIRECT                      |             |              | 
| yearOfInstallation         | yearOfInstallation         | DIRECT                      |             |              | 
| yearOfWarrantyExpiry       | yearOfWarrantyExpiry       | DIRECT                      |             |              | 
| source                     | source                     | DIRECT                      |             |              | 
| functionalStatus           | functionalStatus           | DIRECT                      |             |              | 
| reasonNotWorkingOrNotInUse | reasonNotWorkingOrNotInUse | DIRECT                      |             |              | 
| utilization                | utilization                | DIRECT                      |             |              | 
| voltageStabilizer          | voltageStabilizer          | DIRECT                      |             |              | 
| backupGenerator            | backupGenerator            | DIRECT                      |             |              | 
| voltageRegulator           | voltageRegulator           | DIRECT                      |             |              | 
| manualTemperatureGauge     | manualTemperatureGauge     | DIRECT                      |             |              | 
| remoteTemperatureMonitor   | remoteTemperatureMonitor   | DIRECT                      |             |              | 
| additionalNotes            | additionalNotes            | DIRECT                      |             |              | 
| decommissionDate           | decommissionDate           | DIRECT                      |             |              | 
	
FindCatalogItemToObjectTypeConverter and FindCatalogItemTypeConverter handle 
**FIND_CATALOG_ITEM_TO_OBJECT** and **FIND_CATALOG_ITEM**.

**catalogItem** is a concatenation of catalog item's equipment code and model using `||` 
separator e.g. `E3/88-M||RCW 50 EG`.

**Facilities and their supported programs**

Supported programs can be seeded in one of two ways, both from `SupportedPrograms.csv` and its mapping:

1. **On their own, to add or update programs of existing facilities** - upload `SupportedPrograms.csv`
   and `SupportedPrograms_mapping.csv`, without `Facilities.csv` or with a `Facilities_mapping.csv`
   that does not read `SupportedPrograms.csv`. Only the listed programs change; every other field
   and program of the facility stays as it is.
2. **Through `Facilities.csv`, as part of the whole facility** - the `supportedPrograms` column of
   `Facilities.csv` lists the program codes, and the rows come from `SupportedPrograms.csv`. This
   replaces the facility as a whole, including its whole list of supported programs.

The tool picks the way on its own: when `Facilities.csv` is uploaded and `Facilities_mapping.csv`
reads `SupportedPrograms.csv`, it uses the second way only. To add a program to facilities that
already exist, use the first way.

SupportedPrograms.csv

| facilityCode | programCode | active | startDate  | locallyFulfilled |
| ------------ | ----------- | ------ | ---------- | ---------------- |
| HC01         | PRG001      | TRUE   | 2026-09-01 | FALSE            |
| HC02         | PRG001      | TRUE   | 15/10/2026 | TRUE             |

Dates are read as `yyyy-M-d`, `yy-M-d` or day first (`d/M/yyyy`, `d/M/yy`), so `15/10/2026` is 15 October.
A date in another format is skipped with a warning.

SupportedPrograms_mapping.csv

| from             | to                      | type        | entityName | defaultValue |
| ---------------- | ----------------------- | ----------- | ---------- | ------------ |
| programCode      | code                    | DIRECT      |            |              |
| active           | supportActive           | DIRECT      |            |              |
| startDate        | supportStartDate        | DIRECT_DATE |            |              |
| locallyFulfilled | supportLocallyFulfilled | DIRECT      |            |              |

`facilityCode` needs no mapping row in either way: the tool reads it from the row itself.

*Seeding SupportedPrograms.csv on its own*

`SupportedPrograms.csv` is seeded right after `Facilities.csv`. The tool groups the rows by
`facilityCode`, reads each facility from OpenLMIS, adds or updates the listed programs and saves the
facility once:

* A program the facility does not support yet is added. A blank `active` makes it active, a blank
  `locallyFulfilled` makes it not locally fulfilled, and a blank `startDate` leaves it without one.
* A program the facility already supports gets only the values the row holds. A blank `active`,
  `startDate` or `locallyFulfilled` keeps the facility's current value, so this way cannot clear a
  start date.
* Programs the file does not list, and every other field of the facility, stay as they are. This way
  never removes a program.
* A row whose facility or program does not exist in OpenLMIS is logged as an error and skipped;
  the other rows are still seeded. When a facility lists the same program twice, the rows are applied
  in order, so a later value wins.
* When `updateAllowed=false`, the file is skipped, since every facility it changes already exists.

For example, to add the HIV program to two facilities that already exist, upload only these two files:

| facilityCode | programCode | active | startDate  | locallyFulfilled |
| ------------ | ----------- | ------ | ---------- | ---------------- |
| NB001        | HIV         | TRUE   | 2026-12-01 | FALSE            |
| NB002        | HIV         | TRUE   | 2026-12-01 | FALSE            |

This step is skipped when `Facilities.csv` is uploaded and `Facilities_mapping.csv` reads
`SupportedPrograms.csv`: the programs are then seeded through `Facilities.csv` only, so a program
removed from a facility's `supportedPrograms` column is not added back, and the join column of the
file does not have to be called `facilityCode`.

*Seeding supported programs through Facilities.csv*

Facilities_mapping.csv (the supported programs row)

| from              | to                | type                               | entityName            | defaultValue      |
| ----------------- | ----------------- | ---------------------------------- | --------------------- | ----------------- |
| supportedPrograms | supportedPrograms | TO_ARRAY_FROM_FILE_BY_PROGRAM_CODE | SupportedPrograms.csv | facilityCode:code |

The `facilityCode:code` default value keeps each facility to its own rows, so one file can hold every
facility's programs.

Updating an existing facility this way replaces it as a whole: every facility field, and its whole
list of supported programs, with the start date and locally fulfilled flag of each. A program missing
from `supportedPrograms`, or a blank or unmapped `startDate`/`locallyFulfilled`, is removed or cleared.
An empty `supportedPrograms` list leaves the facility's programs as they are.

The default value must be
`childColumn:parentColumn`, both columns present in their files; otherwise the tool logs an error and
attaches none of the child file's rows. A default value without a colon is ignored with a warning.

Available transformation types are:

 - **DIRECT** a value from the input column will be directly moved to the output column, without alterations

 - **DIRECT_DATE** a date value from the input column will be parsed to ISO date format (yyyy-MM-dd) before moved to the output column

 - **USE_DEFAULT** a value for the output will be taken directly from the defaultValue column of the mapping file

 - **TO_OBJECT** a value from the input column will be transformed into an object; the desired input format is: key1:value1,key2:value2

 - **TO_OBJECT_BY_<>** a value from the input column must be a single and unique value that will be used to search OLMIS for an existing instance based on one of the fields; the name of the mapping must reflect the field that is being used for searching - eg. TO_OBJECT_BY_NAME will look for instance based on the "name" property; the searched entity name must be specified in the mapping file; once a record with matching value for "name" property is found, that record is retrieved as a whole and inserted into output JSON

 - **TO_ARRAY_BY_<>** a value from the input column must be an array of unique values that will be used to search OLMIS for existing instances based on one of the fields; all the rules from the above "to_object_by" mapping apply, the only difference being that we provide an array of values and receive an array of objects in the outcome JSON. The array must be provided in format: [value1,value2,value3]

 - **TO_ID_BY_<>** a value from the input column must be a single and unique value that will be used to search OLMIS for an existing instance based on one of the fields; the name of the mapping must reflect the field that is being used for searching - eg. TO_ID_BY_NAME will look for instance based on the "name" property; the searched entity name must be specified in the mapping file; once a record with matching value for "name" property is found, only the ID of the record is retrieved and inserted into output JSON

 - **TO_ARRAY_FROM_FILE_BY_<>** a value from the input column must be an array of unique values that will be used to search another input file for an entry to include in the outcome JSON; the name of the mapping must reflect the field that is being used for searching - eg. TO_ARRAY_FROM_FILE_BY_NAME will search input file entries by the "name" column; the name of the input file must be provided in the entityName column in the mapping file; the outcome JSON contains an array of objects, created based on the specified input file and using the mapping file of that specified input file; when the defaultValue column holds `childColumn:parentColumn` (e.g. `facilityCode:code`), only the entries whose childColumn equals the parentColumn of the current input row are included

 - **SKIP** no action will be done for the given input field; there will also be no entry for that value in the outcome JSON
