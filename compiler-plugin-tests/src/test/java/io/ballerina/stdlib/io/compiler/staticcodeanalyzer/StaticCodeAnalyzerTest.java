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

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.ballerina.projects.DiagnosticResult;
import io.ballerina.projects.Project;
import io.ballerina.projects.ProjectEnvironmentBuilder;
import io.ballerina.projects.directory.BuildProject;
import io.ballerina.projects.environment.Environment;
import io.ballerina.projects.environment.EnvironmentBuilder;
import io.ballerina.scan.Issue;
import io.ballerina.scan.Rule;
import io.ballerina.scan.RuleKind;
import io.ballerina.scan.Source;
import io.ballerina.scan.test.Assertions;
import io.ballerina.scan.test.TestOptions;
import io.ballerina.scan.test.TestRunner;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

import static java.nio.charset.StandardCharsets.UTF_8;

public class StaticCodeAnalyzerTest {
    private static final Path RESOURCE_PACKAGES_DIRECTORY = Paths
            .get("src", "test", "resources", "static_code_analyzer", "ballerina_packages").toAbsolutePath();
    private static final Path EXPECTED_OUTPUT_DIRECTORY = Paths
            .get("src", "test", "resources", "static_code_analyzer", "expected_output").toAbsolutePath();
    private static final Path JSON_RULES_FILE_PATH = Paths
            .get("../", "compiler-plugin", "src", "main", "resources", "rules.json").toAbsolutePath();
    private static final Path DISTRIBUTION_PATH = Paths.get("../", "target", "ballerina-runtime");

    @Test
    public void validateRulesJson() throws IOException {
        JsonArray rulesArray = new JsonParser().parse(Files.readString(JSON_RULES_FILE_PATH)).getAsJsonArray();
        Assert.assertEquals(rulesArray.size(), IORule.values().length);
        for (IORule rule : IORule.values()) {
            JsonObject ruleNode = findRuleById(rulesArray, rule.getId());
            Assert.assertNotNull(ruleNode, "Rule with id " + rule.getId() + " not found in rules.json");
            Assert.assertEquals(ruleNode.get("kind").getAsString(), rule.getRule().kind().toString());
            Assert.assertEquals(ruleNode.get("name").getAsString(), rule.getRule().description());
            validateRuleString(rule, ruleNode);
            validateEnrichedRuleMetadata(ruleNode);
        }
    }

    private void validateRuleString(IORule rule, JsonObject ruleNode) {
        JsonObject ruleString = new JsonParser().parse(rule.toString()).getAsJsonObject();
        Assert.assertEquals(ruleString.get("id").getAsInt(), rule.getId());
        Assert.assertEquals(ruleString.get("kind").getAsString(), ruleNode.get("kind").getAsString());
        Assert.assertEquals(ruleString.get("name").getAsString(), ruleNode.get("name").getAsString());
    }

    private void validateEnrichedRuleMetadata(JsonObject ruleNode) {
        assertNonBlankText(ruleNode, "description");
        assertNonBlankText(ruleNode, "severity");
        assertNonBlankText(ruleNode, "fullDescription");
        assertNonBlankText(ruleNode, "message");
        assertNonBlankText(ruleNode, "hint");
        assertNonBlankText(ruleNode, "remediationEffort");

        JsonElement tags = ruleNode.get("tags");
        Assert.assertTrue(tags != null && tags.isJsonArray() && tags.getAsJsonArray().size() > 0,
                "tags should be a non-empty array");

        JsonElement standards = ruleNode.get("standards");
        Assert.assertTrue(standards != null && standards.isJsonObject() && standards.getAsJsonObject().size() > 0,
                "standards should be a non-empty object");
    }

    private void assertNonBlankText(JsonObject ruleNode, String field) {
        JsonElement fieldNode = ruleNode.get(field);
        Assert.assertTrue(fieldNode != null && fieldNode.isJsonPrimitive()
                        && !fieldNode.getAsString().isBlank(),
                field + " should be a non-blank string");
    }

    private JsonObject findRuleById(JsonArray rulesArray, int id) {
        for (JsonElement ruleElement : rulesArray) {
            JsonObject ruleNode = ruleElement.getAsJsonObject();
            if (ruleNode.get("id").getAsInt() == id) {
                return ruleNode;
            }
        }
        return null;
    }

    @Test
    public void testStaticCodeRulesWithAPI() throws IOException {
        JsonArray rulesArray = new JsonParser().parse(Files.readString(JSON_RULES_FILE_PATH)).getAsJsonArray();
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(console, true, UTF_8);
        for (IORule rule : IORule.values()) {
            String targetPackageName = "rule" + rule.getId();
            Path targetPackagePath = RESOURCE_PACKAGES_DIRECTORY.resolve(targetPackageName);
            lockDependencies(targetPackagePath);
            Project project = BuildProject.load(getEnvironmentBuilder(), targetPackagePath);
            TestOptions options = TestOptions.builder(project).setOutputStream(printStream).build();
            TestRunner testRunner = new TestRunner(options);
            testRunner.performScan();

            validateRules(testRunner.getRules(), rulesArray);
            validateIssues(rule, testRunner.getIssues());
            validateOutput(console, targetPackageName);

            console.reset();
        }
    }

    private void validateRules(List<Rule> rules, JsonArray rulesArray) {
        for (IORule rule : IORule.values()) {
            JsonObject ruleNode = findRuleById(rulesArray, rule.getId());
            Assert.assertNotNull(ruleNode, "Rule with id " + rule.getId() + " not found in rules.json");
            String description = ruleNode.get("description").getAsString();
            Assertions.assertRule(rules, "ballerina/io:" + rule.getId(), description, RuleKind.VULNERABILITY);
        }
    }

    private void validateIssues(IORule rule, List<Issue> issues) {
        int index;
        switch (rule) {
            case AVOID_PATH_TRAVERSAL:
                index = 0;
                Assert.assertEquals(issues.size(), 2);
                Assertions.assertIssue(issues, index++, "ballerina/io:1", "main.bal",
                        23, 23, Source.BUILT_IN);
                // The path is supplied by name, out of parameter order
                Assertions.assertIssue(issues, index, "ballerina/io:1", "main.bal",
                        32, 32, Source.BUILT_IN);
                break;
            case AVOID_PRINTING_CONFIGURABLE_VARIABLES:
                index = 0;
                Assert.assertEquals(issues.size(), 6);
                Assertions.assertIssue(issues, index++, "ballerina/io:2", "main.bal",
                        24, 24, Source.BUILT_IN);
                Assertions.assertIssue(issues, index++, "ballerina/io:2", "main.bal",
                        29, 29, Source.BUILT_IN);
                Assertions.assertIssue(issues, index++, "ballerina/io:2", "main.bal",
                        34, 34, Source.BUILT_IN);
                Assertions.assertIssue(issues, index++, "ballerina/io:2", "main.bal",
                        51, 51, Source.BUILT_IN);
                Assertions.assertIssue(issues, index++, "ballerina/io:2", "main.bal",
                        56, 56, Source.BUILT_IN);
                Assertions.assertIssue(issues, index, "ballerina/io:2", "main.bal",
                        66, 66, Source.BUILT_IN);
                break;
            default:
                Assert.fail("Unhandled rule in validateIssues: " + rule);
                break;
        }
    }

    private void validateOutput(ByteArrayOutputStream console, String targetPackageName) throws IOException {
        String jsonOutput = extractJson(console.toString(UTF_8));
        String expectedOutput = Files.readString(EXPECTED_OUTPUT_DIRECTORY.resolve(targetPackageName + ".json"));
        assertJsonEqual(jsonOutput, expectedOutput);
    }

    private static void lockDependencies(Path packagePath) throws IOException {
        Files.deleteIfExists(packagePath.resolve("Dependencies.toml"));
        BuildProject project = BuildProject.load(getEnvironmentBuilder(), packagePath);
        DiagnosticResult diagnostics = project.currentPackage().getCompilation().diagnosticResult();
        Assert.assertFalse(diagnostics.hasErrors(), diagnostics.errors().toString());
        project.save();
    }

    private static ProjectEnvironmentBuilder getEnvironmentBuilder() {
        Environment environment = EnvironmentBuilder.getBuilder().setBallerinaHome(DISTRIBUTION_PATH).build();
        return ProjectEnvironmentBuilder.getBuilder(environment);
    }

    private String extractJson(String consoleOutput) {
        int startIndex = consoleOutput.indexOf("[");
        int endIndex = consoleOutput.lastIndexOf("]");
        if (startIndex == -1 || endIndex == -1) {
            return "";
        }
        return consoleOutput.substring(startIndex, endIndex + 1);
    }

    private void assertJsonEqual(String actual, String expected) {
        Assert.assertEquals(normalizeString(actual), normalizeString(expected));
    }

    private static String normalizeString(String json) {
        String normalizedJson = json.replaceAll("\\s*\"\\s*", "\"")
                .replaceAll("\\s*:\\s*", ":")
                .replaceAll("\\s*,\\s*", ",")
                .replaceAll("\\s*\\{\\s*", "{")
                .replaceAll("\\s*}\\s*", "}")
                .replaceAll("\\s*\\[\\s*", "[")
                .replaceAll("\\s*]\\s*", "]")
                .replaceAll("\n", "")
                .replaceAll(":\"[^\"]*module-ballerina-io", ":\"module-ballerina-io");
        return isWindows() ? normalizedJson.replaceAll("/", "\\\\\\\\") : normalizedJson;
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase(Locale.ENGLISH).startsWith("windows");
    }
}
