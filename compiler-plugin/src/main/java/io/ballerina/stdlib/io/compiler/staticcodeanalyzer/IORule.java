/*
 * Copyright (c) 2025, WSO2 LLC. (http://www.wso2.org)
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package io.ballerina.stdlib.io.compiler.staticcodeanalyzer;

/**
 * Identifies the static code rules of the Ballerina IO package, which are defined in {@code rules.json}.
 */
public enum IORule {
    AVOID_PATH_TRAVERSAL(1),
    AVOID_PRINTING_CONFIGURABLE_VARIABLES(2);

    private final int id;

    IORule(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }
}
