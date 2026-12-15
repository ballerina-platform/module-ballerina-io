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

import io.ballerina.scan.Rule;

import static io.ballerina.scan.RuleKind.VULNERABILITY;
import static io.ballerina.stdlib.io.compiler.staticcodeanalyzer.RuleFactory.createRule;

/**
 * Represents static code rules specific to the Ballerina File package.
 */
public enum IORule {
    AVOID_PATH_TRAVERSAL(createRule(1, "I/O function calls should not be vulnerable to path" +
            " injection attacks", VULNERABILITY)),
    AVOID_PRINTING_CONFIGURABLE_VARIABLES(createRule(2,
            "Configurable variables should not be printed to the console", VULNERABILITY));

    private final Rule rule;

    IORule(Rule rule) {
        this.rule = rule;
    }

    public int getId() {
        return this.rule.numericId();
    }

    public Rule getRule() {
        return this.rule;
    }

    // TODO: Use rule.name() once balScanVersion is 1.0.0. Scan tool 0.10.0 has no Rule.name(), so
    //  description() holds the rule name.
    @Override
    public String toString() {
        return "{\"id\":" + this.getId() + ", \"kind\":\"" + this.rule.kind() + "\"," +
                " \"name\" : \"" + this.rule.description() + "\"}";
    }
}
