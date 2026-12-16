// Copyright (c) 2025 WSO2 LLC. (http://www.wso2.org)
//
// WSO2 LLC. licenses this file to you under the Apache License,
// Version 2.0 (the "License"); you may not use this file except
// in compliance with the License.
// You may obtain a copy of the License at
//
// http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.

import ballerina/io;
import ballerina/http;

service /fileService on new http:Listener(8080) {
    resource function get file(string fileName) returns string|error {
        string filePath = "./resources/" + fileName;

        string content = check io:fileReadString(filePath);
        return content;
    }
}

// The path is supplied by name, out of parameter order, so reading the first
// argument positionally would inspect the content instead
public function writeUserFile(string userInput) returns error? {
    string path = userInput;
    check io:fileWriteString(content = "data", path = path);
}

// The path is too long to quote, so the issue uses the hint of the rule
isolated function readReport(string name) returns string|error {
    return io:fileReadString("./resources/reports/production/archived/quarterly/summaries/" + name);
}
