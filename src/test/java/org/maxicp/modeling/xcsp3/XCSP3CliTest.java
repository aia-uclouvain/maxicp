/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.xcsp3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xcsp.parser.callbacks.SolutionChecker;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class XCSP3CliTest {

    @TempDir
    Path tempDir;

    private List<String> runCli(String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(out, true));
            XCSP3Cli.main(args);
        } finally {
            System.setOut(prevOut);
        }
        return out.toString().lines().filter(l -> !l.isBlank()).toList();
    }

    private static void verifySolutionLine(String filename, String vLine) throws Exception {
        assertTrue(vLine.startsWith("v "), "Expected v line, got: " + vLine);
        String solXml = vLine.substring(2);
        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            SolutionChecker sc = new SolutionChecker(false, filename, new ByteArrayInputStream(solXml.getBytes()));
            assertEquals(0, sc.invalidObjs.size(), "Invalid objectives: " + sc.invalidObjs);
            assertEquals(0, sc.violatedCtrs.size(), "Violated constraints: " + sc.violatedCtrs);
        } finally {
            System.setOut(prevOut);
        }
    }

    @Test
    public void testNoArgsOutputsUnknown() {
        List<String> lines = runCli();
        assertEquals(List.of("s UNKNOWN"), lines);
    }

    @Test
    public void testOnlyFlagsOutputsUnknown() {
        List<String> lines = runCli("--time-limit=5", "--mem-limit=1024", "--tmpdir=/tmp", "--seed=42");
        assertEquals(List.of("s UNKNOWN"), lines);
    }

    @Test
    public void testMissingFileOutputsUnknownWithComment() {
        List<String> lines = runCli(tempDir.resolve("does_not_exist.xml").toString());
        assertTrue(lines.contains("s UNKNOWN"), "Expected s UNKNOWN in: " + lines);
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("c ")), "Expected comment line: " + lines);
    }

    @Test
    public void testCliCspSatisfiableWithFlags() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 1..3 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("csp_sat.xml");
        Files.writeString(xmlFile, xml);

        List<String> lines = runCli("--time-limit=5", "--seed=42", "--mem-limit=2048", xmlFile.toString());
        assertTrue(lines.contains("s SATISFIABLE"), "CLI output: " + lines);
        String vLine = lines.stream().filter(l -> l.startsWith("v ")).findFirst().orElseThrow();
        verifySolutionLine(xmlFile.toString(), vLine);
    }

    @Test
    public void testCliCspWithPositionalSeedAndDecimalTimeLimit() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[2]"> 0..2 </array>
                  </variables>
                  <constraints>
                    <intension> ne(x[0],x[1]) </intension>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("csp_pos_seed.xml");
        Files.writeString(xmlFile, xml);

        List<String> lines = runCli("--time-limit=2.5", xmlFile.toString(), "123");
        assertTrue(lines.contains("s SATISFIABLE"), "CLI output: " + lines);
        String vLine = lines.stream().filter(l -> l.startsWith("v ")).findFirst().orElseThrow();
        verifySolutionLine(xmlFile.toString(), vLine);
    }

    @Test
    public void testCliCspUnsatisfiable() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 0..1 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("csp_unsat.xml");
        Files.writeString(xmlFile, xml);

        List<String> lines = runCli("--time-limit=3", xmlFile.toString());
        assertEquals(List.of("s UNSATISFIABLE"), lines);
    }

    @Test
    public void testCliCopOptimumFoundWithSeed() throws Exception {
        String xml = """
                <instance format="XCSP3" type="COP">
                  <variables>
                    <array id="x" size="[3]"> 1..4 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                  <objectives>
                    <minimize type="sum"> x[] </minimize>
                  </objectives>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("cop_opt.xml");
        Files.writeString(xmlFile, xml);

        List<String> lines = runCli("--time-limit=5", "--seed=7", xmlFile.toString());
        assertTrue(lines.contains("s OPTIMUM FOUND"), "CLI output: " + lines);
        assertTrue(lines.contains("o 6"), "Expected optimal objective o 6 in: " + lines);
        String vLine = lines.stream().filter(l -> l.startsWith("v ")).findFirst().orElseThrow();
        verifySolutionLine(xmlFile.toString(), vLine);
    }

    @Test
    public void testCliCopUnsatisfiable() throws Exception {
        String xml = """
                <instance format="XCSP3" type="COP">
                  <variables>
                    <array id="x" size="[3]"> 0..1 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                  <objectives>
                    <minimize type="sum"> x[] </minimize>
                  </objectives>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("cop_unsat.xml");
        Files.writeString(xmlFile, xml);

        List<String> lines = runCli("--time-limit=invalid", xmlFile.toString());
        assertEquals(List.of("s UNSATISFIABLE"), lines);
    }

    @Test
    public void testRunWithBlackBoxCspAndCop() throws Exception {
        String copXml = """
                <instance format="XCSP3" type="COP">
                  <variables>
                    <array id="x" size="[2]"> 1..3 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                  <objectives>
                    <maximize type="sum"> x[] </maximize>
                  </objectives>
                </instance>
                """;
        Path copFile = tempDir.resolve("bb_cop.xml");
        Files.writeString(copFile, copXml);

        String cspXml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[2]"> 0..1 </array>
                  </variables>
                  <constraints>
                    <allDifferent> x[] </allDifferent>
                  </constraints>
                </instance>
                """;
        Path cspFile = tempDir.resolve("bb_csp.xml");
        Files.writeString(cspFile, cspXml);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(out, true));
            XCSP3.runWithBlackBox(copFile.toString(), 3);
            XCSP3.runWithBlackBox(cspFile.toString(), 3);
        } finally {
            System.setOut(prevOut);
        }
        String text = out.toString();
        assertTrue(text.contains("objective: 5"), "Output: " + text);
        assertTrue(text.contains("solution validated by XCSP3 checker"), "Output: " + text);
    }
}
