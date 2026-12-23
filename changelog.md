# Change Log
This file contains all the notable changes done to the Ballerina I/O package through the releases.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.8.4] - 2026-12-23

### Added

- [Add a message, a hint and metadata to each static code analysis rule, and name the code of each issue with scan tool 1.0.0 or later](https://github.com/ballerina-platform/module-ballerina-io/pull/1452)

## [1.8.3] - 2026-10-16

### Changed

- [[#9301] Regroup standard library packages under new Area categories](https://github.com/ballerina-platform/ballerina-library/issues/9301)

## [1.8.2] - 2026-10-02
### Changed
- [[#9132] Updated Keywords and Reformat README for Connector Store Discoverability](https://github.com/ballerina-platform/ballerina-library/issues/9132)

## [1.8.1] - 2026-05-29
### Fixed
- [Fix resource leak in CSV stream/record channel on I/O error](https://github.com/ballerina-platform/ballerina-library/issues/8804)

## [1.8.0] - 2025-03-12
### Added
- [Add static code rules](https://github.com/ballerina-platform/ballerina-library/issues/7283)

## [1.7.0] - 2025-02-07
### Fixed
- [The CSV file read as a record failed when a nillable field was empty](https://github.com/ballerina-platform/ballerina-library/issues/7433)

## [1.6.1] - 2024-08-06
### Changed
- [Make some of the Java classes proper utility classes](https://github.com/ballerina-platform/ballerina-standard-library/issues/4901)
- [Remove Error logger in module-ballerina-io](https://github.com/ballerina-platform/ballerina-standard-library/issues/3083)
- [Remove architecture diagram from the resources directory](https://github.com/ballerina-platform/ballerina-library/issues/6832)

## [1.4.0] - 2023-02-20
### Changed
- [Fixed the issue related to maintaining order in writing CSV records](https://github.com/ballerina-platform/ballerina-standard-library/issues/3399)
- [Fixed the fileReadCsv and fileReadCsvAsStream APIs to maintain the order while reading CSV records](https://github.com/ballerina-platform/ballerina-standard-library/issues/3780)
- [Fixed the issue related to expected type in CSV data mapping](https://github.com/ballerina-platform/ballerina-standard-library/issues/3669)

## [1.3.1] - 2022-11-29
### Changed
- [API docs updated](https://github.com/ballerina-platform/ballerina-standard-library/issues/3463)

## [1.3.0] - 2022-09-08
### Added
-[Add support for Data Mapping in CSV read/write operations](https://github.com/ballerina-platform/ballerina-standard-library/issues/2871)

### Fixed
- [Add decimal suuport to toTable API](https://github.com/ballerina-platform/ballerina-standard-library/issues/2884)


## [1.0.0] - 2021-10-08
### Added
- [Add support for reading quoted fields in fileReadCsvAsStream API](https://github.com/ballerina-platform/ballerina-standard-library/issues/1890)

### Fixed
- [Introduce toTable API](https://github.com/ballerina-platform/ballerina-standard-library/issues/1871)


## [0.6.0-beta.2] - 2021-07-06
### Added
- [Introduce fprint and fprintln APIs](https://github.com/ballerina-platform/ballerina-standard-library/issues/1394)

## [0.6.0-beta.1] - 2021-06-02
### Fixed
- [Fixes the unexpected error return](https://github.com/ballerina-platform/ballerina-standard-library/issues/1316)
- [Fixes the included and default parameter order in `io:fileWriteXml` API](https://github.com/ballerina-platform/ballerina-standard-library/issues/1346)

## [0.6.0-alpha6] - 2021-04-02
### Added
- [Improve the print APIs to support raw templates](https://github.com/ballerina-platform/ballerina-standard-library/issues/1050).
    ```ballerina
    string val = "John";
    io:println(`Hello ${val}!!!`);
    io:print(`Hello ${val}!!!`);
    ```
### Changed
- [Introduce nil completion to the I/O streams(lines, blocks, and CSV)](https://github.com/ballerina-platform/ballerina-standard-library/issues/1181). 
