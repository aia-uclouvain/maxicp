/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.xcsp3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.maxicp.search.DFSearch;
import org.maxicp.search.FDSModeling;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.blackbox.ModelingBlackBox;
import org.maxicp.util.exception.InconsistencyException;
import org.maxicp.util.exception.NotImplementedException;
import org.xcsp.parser.callbacks.SolutionChecker;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class XCSP3ComprehensiveTest {

    @TempDir
    Path tempDir;

    private ModelingBlackBox.Result solveAndVerifyXml(String name, String xml) throws Exception {
        Path xmlFile = tempDir.resolve(name + ".xml");
        Files.writeString(xmlFile, xml);
        String filename = xmlFile.toString();
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(filename)) {
            ModelingBlackBox.Result outcome = instance.objective() != null
                    ? ModelingBlackBox.optimize(instance.md(), instance.decisionVars(), instance.objective(), 5)
                    : ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 5);
            assertTrue(outcome.solution().isPresent(), "Expected solution for " + name);
            String solXml = instance.formatSolution(outcome);
            verifyWithChecker(name, filename, solXml);
            return outcome;
        }
    }

    private int countAndVerifyAllSolutions(String name, String xml) throws Exception {
        Path xmlFile = tempDir.resolve(name + ".xml");
        Files.writeString(xmlFile, xml);
        String filename = xmlFile.toString();
        AtomicInteger count = new AtomicInteger();
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(filename)) {
            instance.md().runCP(cp -> {
                DFSearch search = cp.dfSearch(new FDSModeling(instance.decisionVars()));
                search.onSolution(() -> {
                    count.incrementAndGet();
                    verifyWithChecker(name, filename, instance.solutionGenerator().get());
                });
                SearchStatistics stats = search.solve();
                assertTrue(stats.isCompleted(), "Search did not complete for " + name);
            });
        }
        return count.get();
    }

    private void assertUnsat(String name, String xml) throws Exception {
        Path xmlFile = tempDir.resolve(name + ".xml");
        Files.writeString(xmlFile, xml);
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(xmlFile.toString())) {
            ModelingBlackBox.Result outcome = ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 3);
            assertTrue(outcome.solution().isEmpty(), "Expected UNSAT for " + name);
        } catch (InconsistencyException ignored) {
            // Root inconsistency is also valid for UNSAT
        }
    }

    private static void verifyWithChecker(String name, String filename, String solXml) {
        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            SolutionChecker sc = new SolutionChecker(false, filename, new ByteArrayInputStream(solXml.getBytes()));
            assertEquals(0, sc.invalidObjs.size(), "Invalid objectives in " + name + ": " + sc.invalidObjs);
            assertEquals(0, sc.violatedCtrs.size(), "Violated constraints in " + name + ": " + sc.violatedCtrs);
        } catch (Exception e) {
            throw new RuntimeException("Checker failed for " + name, e);
        } finally {
            System.setOut(prevOut);
        }
    }

    @Test
    public void testPrimitiveArithmeticAndRelationalOperators() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="a"> -4..4 </var>
                    <var id="b"> 1..4 </var>
                    <var id="c"> -10..16 </var>
                    <var id="d"> 0..4 </var>
                    <var id="e"> 0..10 </var>
                    <var id="f"> -4..4 </var>
                    <var id="g"> 0..16 </var>
                    <var id="h"> 0 1 </var>
                    <var id="k"> 0 1 </var>
                  </variables>
                  <constraints>
                    <intension> gt(a,-3) </intension>
                    <intension> lt(a,4) </intension>
                    <intension> ge(b,2) </intension>
                    <intension> le(b,3) </intension>
                    <intension> ne(a,0) </intension>
                    <intension> eq(sub(a,b),0) </intension>
                    <intension> eq(add(a,f),0) </intension>
                    <intension> eq(dist(a,1),d) </intension>
                    <intension> eq(mul(a,2),e) </intension>
                    <intension> eq(div(e,2),b) </intension>
                    <intension> eq(mod(e,3),1) </intension>
                    <intension> eq(pow(b,2),g) </intension>
                    <intension> eq(abs(f),b) </intension>
                    <intension> eq(neg(a),f) </intension>
                    <intension> eq(sqr(b),g) </intension>
                    <intension> eq(not(h),k) </intension>
                    <intension> eq(add(a,b),c) </intension>
                    <intension> in(a,set(1,2,3)) </intension>
                    <intension> notin(c,set(10,11,12,13,14,15,16)) </intension>
                    <intension> in(b,set(2,3)) </intension>
                    <intension> notin(d,set(0,4)) </intension>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("primitives", xml);
    }

    @Test
    public void testPrimitiveBinaryWithConstantAndRhsConst() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="x"> 1..6 </var>
                    <var id="y"> 1..6 </var>
                    <var id="z"> 0..20 </var>
                  </variables>
                  <constraints>
                    <intension> eq(dist(x,2),1) </intension>
                    <intension> ge(add(x,2),4) </intension>
                    <intension> le(sub(x,1),4) </intension>
                    <intension> eq(mul(x,2),6) </intension>
                    <intension> eq(div(x,2),1) </intension>
                    <intension> eq(mod(x,2),1) </intension>
                    <intension> eq(pow(x,3),27) </intension>
                    <intension> eq(add(x,1),y) </intension>
                    <intension> eq(sub(y,1),x) </intension>
                    <intension> eq(div(z,y),2) </intension>
                    <intension> eq(mod(z,y),1) </intension>
                    <intension> eq(pow(x,2),9) </intension>
                  </constraints>
                </instance>
                """;
        int nSol = countAndVerifyAllSolutions("primitive_const_rhs", xml);
        assertEquals(1, nSol);
    }

    @Test
    public void testCompoundIntensionAllOperators() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="x"> 1..4 </var>
                    <var id="y"> 1..4 </var>
                    <var id="z"> 1..4 </var>
                    <var id="w"> 0..5 </var>
                    <array id="b" size="[4]"> 0 1 </array>
                  </variables>
                  <constraints>
                    <intension> and(ne(x,y,z), eq(add(x,y,z),7)) </intension>
                    <intension> eq(min(x,y,z),1) </intension>
                    <intension> eq(max(x,y,z),4) </intension>
                    <intension> eq(if(lt(x,y),add(x,1),sub(x,1)),w) </intension>
                    <intension> eq(mod(add(x,y),z),1) </intension>
                    <intension> eq(div(mul(x,y),z),2) </intension>
                    <intension> eq(pow(x,0),1) </intension>
                    <intension> eq(pow(y,1),y) </intension>
                    <intension> eq(pow(z,3),mul(z,sqr(z))) </intension>
                    <intension> eq(sqr(add(x,1)),add(mul(x,x),mul(2,x),1)) </intension>
                    <intension> imp(b[0],b[1]) </intension>
                    <intension> iff(b[1],b[2],b[3]) </intension>
                    <intension> xor(b[1],b[2],b[3]) </intension>
                    <intension> xor(b[0],b[3]) </intension>
                    <intension> iff(b[0],not(b[3])) </intension>
                    <intension> in(x,set(y,z,1)) </intension>
                    <intension> notin(w,set(0,5)) </intension>
                    <intension> eq(dist(x,z),abs(sub(x,z))) </intension>
                    <intension> eq(neg(neg(x)),x) </intension>
                    <intension> or(eq(x,y,z),gt(max(x,y),2)) </intension>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("compound_intension", xml);
    }

    @Test
    public void testLogicReificationPrimitives() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="x"> 0..4 </var>
                    <var id="y"> 0..4 </var>
                    <array id="b" size="[8]"> 0 1 </array>
                  </variables>
                  <constraints>
                    <intension> eq(b[0],eq(x,2)) </intension>
                    <intension> eq(b[1],ne(x,2)) </intension>
                    <intension> eq(b[2],lt(x,3)) </intension>
                    <intension> eq(b[3],le(x,3)) </intension>
                    <intension> eq(b[4],gt(x,1)) </intension>
                    <intension> eq(b[5],ge(x,1)) </intension>
                    <intension> eq(b[6],and(b[0],b[2])) </intension>
                    <intension> ne(b[7],or(b[1],b[6])) </intension>
                    <intension> eq(b[0],eq(x,y)) </intension>
                    <intension> eq(b[1],ne(x,y)) </intension>
                    <intension> eq(b[2],lt(x,y)) </intension>
                    <intension> eq(b[3],le(x,y)) </intension>
                    <intension> eq(b[4],gt(x,y)) </intension>
                    <intension> eq(b[5],ge(x,y)) </intension>
                  </constraints>
                </instance>
                """;
        // Notice b[0]=eq(x,2)=eq(x,y) and b[2]=lt(x,3)=lt(x,y) etc. Let's make sure satisfiable:
        // Wait: if x=2, y=2 then lt(x,3)=1 while lt(x,y)=0! Let's use distinct booleans.
        String satXml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="x"> 0..3 </var>
                    <var id="y"> 0..3 </var>
                    <array id="bc" size="[6]"> 0 1 </array>
                    <array id="bv" size="[6]"> 0 1 </array>
                    <var id="r1"> 0 1 </var>
                    <var id="r2"> 0 1 </var>
                  </variables>
                  <constraints>
                    <intension> eq(bc[0],eq(x,2)) </intension>
                    <intension> eq(bc[1],ne(x,2)) </intension>
                    <intension> eq(bc[2],lt(x,2)) </intension>
                    <intension> eq(bc[3],le(x,2)) </intension>
                    <intension> eq(bc[4],gt(x,2)) </intension>
                    <intension> eq(bc[5],ge(x,2)) </intension>
                    <intension> eq(bv[0],eq(x,y)) </intension>
                    <intension> eq(bv[1],ne(x,y)) </intension>
                    <intension> eq(bv[2],lt(x,y)) </intension>
                    <intension> eq(bv[3],le(x,y)) </intension>
                    <intension> eq(bv[4],gt(x,y)) </intension>
                    <intension> eq(bv[5],ge(x,y)) </intension>
                    <intension> eq(r1,and(bc[0],bv[0])) </intension>
                    <intension> ne(r2,or(bc[2],bv[4])) </intension>
                    <intension> and(bc[0],bv[3]) </intension>
                  </constraints>
                </instance>
                """;
        int nSol = countAndVerifyAllSolutions("logic_reification", satXml);
        assertEquals(2, nSol); // x=2, y in {2, 3}
    }

    @Test
    public void testAllDifferentVariantsAllEqualNotAllEqual() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="m" size="[2][2]"> 0..2 </array>
                    <array id="t" size="[3][2]"> 0..2 </array>
                    <array id="a" size="[3]"> 0..2 </array>
                    <array id="b" size="[3]"> 0..2 </array>
                  </variables>
                  <constraints>
                    <allDifferent>
                      <matrix>
                        (m[0][0],m[0][1])
                        (m[1][0],m[1][1])
                      </matrix>
                      <except> 0 </except>
                    </allDifferent>
                    <allDifferent>
                      <list> t[0][] </list>
                      <list> t[1][] </list>
                      <list> t[2][] </list>
                      <except> (0,0) </except>
                    </allDifferent>
                    <allDifferent>
                      add(a[0],0) add(a[1],1) add(a[2],2)
                    </allDifferent>
                    <allEqual> b[] </allEqual>
                    <allEqual> add(b[0],1) add(b[1],1) </allEqual>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("allDiff_allEq_notAllEq", xml);
    }

    @Test
    public void testAllDifferentListAndMatrixWithoutExcept() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="m" size="[3][3]"> 1..3 </array>
                    <array id="t" size="[3][2]"> 0..1 </array>
                  </variables>
                  <constraints>
                    <allDifferent>
                      <matrix>
                        (m[0][0],m[0][1],m[0][2])
                        (m[1][0],m[1][1],m[1][2])
                        (m[2][0],m[2][1],m[2][2])
                      </matrix>
                    </allDifferent>
                    <allDifferent>
                      <list> t[0][] </list>
                      <list> t[1][] </list>
                      <list> t[2][] </list>
                    </allDifferent>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("allDiff_list_matrix", xml);
    }

    @Test
    public void testOrderedLexAndPrecedenceVariants() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="a" size="[3]"> 0..5 </array>
                    <array id="b" size="[3]"> 0..8 </array>
                    <array id="len" size="[3]"> 1..2 </array>
                    <array id="m" size="[2][3]"> 0..2 </array>
                    <array id="p" size="[4]"> 1..3 </array>
                    <array id="q" size="[4]"> 1..3 </array>
                  </variables>
                  <constraints>
                    <ordered>
                      <list> a[] </list>
                      <operator> lt </operator>
                    </ordered>
                    <ordered>
                      <list> b[] </list>
                      <lengths> 2 2 1 </lengths>
                      <operator> le </operator>
                    </ordered>
                    <ordered>
                      <list> b[] </list>
                      <lengths> len[] </lengths>
                      <operator> le </operator>
                    </ordered>
                    <lex>
                      <matrix>
                        (m[0][0],m[0][1],m[0][2])
                        (m[1][0],m[1][1],m[1][2])
                      </matrix>
                      <operator> le </operator>
                    </lex>
                    <lex>
                      <list> a[] </list>
                      <list> 2 4 5 </list>
                      <operator> ge </operator>
                    </lex>
                    <lex>
                      <list> a[] </list>
                      <list> 3 5 5 </list>
                      <operator> lt </operator>
                    </lex>
                    <precedence> p[] </precedence>
                    <precedence>
                      <list> q[] </list>
                      <values covered="true"> 1 2 3 </values>
                    </precedence>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("ordered_lex_precedence", xml);
    }

    @Test
    public void testSumAndAllConditionForms() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 1..4 </array>
                    <array id="c" size="[3]"> 1..2 </array>
                    <var id="s"> 1..20 </var>
                  </variables>
                  <constraints>
                    <sum>
                      <list> x[] </list>
                      <condition> (in,5..8) </condition>
                    </sum>
                    <sum>
                      <list> x[] </list>
                      <coeffs> 1 2 3 </coeffs>
                      <condition> (notin,1..10) </condition>
                    </sum>
                    <sum>
                      <list> x[] </list>
                      <coeffs> c[] </coeffs>
                      <condition> (eq,s) </condition>
                    </sum>
                    <sum>
                      <list> add(x[0],1) add(x[1],1) </list>
                      <condition> (in,{4,5,6}) </condition>
                    </sum>
                    <sum>
                      <list> add(x[0],1) add(x[1],1) </list>
                      <coeffs> 2 3 </coeffs>
                      <condition> (notin,{1,2,3}) </condition>
                    </sum>
                    <sum>
                      <list> add(x[0],1) add(x[1],1) </list>
                      <coeffs> c[0] c[1] </coeffs>
                      <condition> (ge,5) </condition>
                    </sum>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("sum_conditions", xml);
    }

    @Test
    public void testCountAtLeastAtMostExactlyAmongNValues() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[5]"> 0..3 </array>
                    <var id="v1"> 1..2 </var>
                    <var id="v2"> 2..3 </var>
                    <var id="k"> 1..3 </var>
                    <var id="a"> 1..4 </var>
                  </variables>
                  <constraints>
                    <count>
                      <list> add(x[0],0) add(x[1],0) add(x[2],0) </list>
                      <values> 1 </values>
                      <condition> (ge,1) </condition>
                    </count>
                    <count>
                      <list> x[] </list>
                      <values> v1 </values>
                      <condition> (eq,k) </condition>
                    </count>
                    <count>
                      <list> x[] </list>
                      <values> v1 v2 </values>
                      <condition> (ge,2) </condition>
                    </count>
                    <count>
                      <list> x[] </list>
                      <values> 0 </values>
                      <condition> (le,2) </condition>
                    </count>
                    <count>
                      <list> x[] </list>
                      <values> 1 2 </values>
                      <condition> (eq,a) </condition>
                    </count>
                    <nValues>
                      <list> x[] </list>
                      <except> 0 </except>
                      <condition> (ge,2) </condition>
                    </nValues>
                    <nValues>
                      <list> add(x[0],0) add(x[1],0) add(x[2],0) </list>
                      <condition> (ne,1) </condition>
                    </nValues>
                    <nValues>
                      <list> x[0] x[1] </list>
                      <condition> (eq,2) </condition>
                    </nValues>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("count_among_nvalues", xml);
    }

    @Test
    public void testCardinalityAllOverloads() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[4]"> 0..2 </array>
                    <array id="occ" size="[3]"> 0..4 </array>
                    <array id="vals" size="[2]"> 0..2 </array>
                    <array id="vocc" size="[2]"> 1..3 </array>
                  </variables>
                  <constraints>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="true"> 0 1 2 </values>
                      <occurs> occ[] </occurs>
                    </cardinality>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="true"> 0 1 2 </values>
                      <occurs> 1 2 1 </occurs>
                    </cardinality>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="false"> 0 1 </values>
                      <occurs> 1..2 1..3 </occurs>
                    </cardinality>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="false"> vals[] </values>
                      <occurs> vocc[] </occurs>
                    </cardinality>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="false"> vals[] </values>
                      <occurs> 1..2 1..2 </occurs>
                    </cardinality>
                    <intension> lt(vals[0],vals[1]) </intension>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("cardinality_all", xml);
    }

    @Test
    public void testCardinalityVarValuesClosedAndExactOccurs() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 1..3 </array>
                    <array id="v" size="[2]"> 1..3 </array>
                    <array id="o" size="[2]"> 1..2 </array>
                  </variables>
                  <constraints>
                    <intension> lt(v[0],v[1]) </intension>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="true"> v[] </values>
                      <occurs> o[] </occurs>
                    </cardinality>
                    <cardinality>
                      <list> x[] </list>
                      <values closed="true"> v[] </values>
                      <occurs> 1 2 </occurs>
                    </cardinality>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("cardinality_var_closed", xml);
    }

    @Test
    public void testExtensionUnaryNegativeStarredAndConditionalEqualityDecomp() throws Exception {
        // Build a starred table with > 512 tuples to exercise tryDecomposeConditionalEquality
        // x0 in 0..25, x1 in 0..29, x2 in 0..29
        // For x0 in 0..20: (x0, v, v) for all v in 0..29 -> 21 * 30 = 630 tuples
        // For x0 in 21..25: (x0, *, *) -> 5 tuples (total 635 > 512, minStar > maxEq)
        StringBuilder tuples = new StringBuilder();
        for (int a = 0; a <= 20; a++) {
            for (int v = 0; v <= 29; v++) {
                tuples.append("(").append(a).append(",").append(v).append(",").append(v).append(")");
            }
        }
        for (int a = 21; a <= 25; a++) {
            tuples.append("(").append(a).append(",*,*)");
        }
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="x0"> 0..25 </var>
                    <var id="x1"> 0..29 </var>
                    <var id="x2"> 0..29 </var>
                    <var id="u"> 0..5 </var>
                    <array id="p" size="[2]"> 0..3 </array>
                  </variables>
                  <constraints>
                    <extension>
                      <list> x0 x1 x2 </list>
                      <supports> %s </supports>
                    </extension>
                    <intension> lt(x0,5) </intension>
                    <intension> eq(x1,7) </intension>
                    <extension>
                      <list> u </list>
                      <supports> 1 3 5 </supports>
                    </extension>
                    <extension>
                      <list> u </list>
                      <conflicts> 1 5 </conflicts>
                    </extension>
                    <extension>
                      <list> p[] </list>
                      <conflicts> (0,*)(*,0)(1,1) </conflicts>
                    </extension>
                    <extension>
                      <list> p[] </list>
                      <conflicts> (2,3)(3,2) </conflicts>
                    </extension>
                  </constraints>
                </instance>
                """.formatted(tuples);
        solveAndVerifyXml("extension_cond_eq", xml);
    }

    @Test
    public void testRegularStretchWithPatternsAndInstantiation() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="r" size="[4]"> 0 1 </array>
                    <array id="s" size="[5]"> 0..2 </array>
                    <array id="k" size="[2]"> 0..3 </array>
                  </variables>
                  <constraints>
                    <regular>
                      <list> r[] </list>
                      <transitions> (q0,0,q0)(q0,1,q1)(q1,0,q2)(q2,1,q2) </transitions>
                      <start> q0 </start>
                      <final> q2 </final>
                    </regular>
                    <stretch>
                      <list> s[] </list>
                      <values> 0 1 2 </values>
                      <widths> 1..2 2..3 1..2 </widths>
                      <patterns> (0,1)(1,2)(2,0) </patterns>
                    </stretch>
                    <instantiation>
                      <list> k[] </list>
                      <values> 1 3 </values>
                    </instantiation>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("regular_stretch_inst.xml");
        Files.writeString(xmlFile, xml);
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(xmlFile.toString())) {
            ModelingBlackBox.Result outcome = ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 5);
            assertTrue(outcome.solution().isPresent(), "Expected solution for regular_stretch_inst");
            List<Integer> vals = outcome.values(instance.decisionVars()).orElseThrow();
            // Verify stretch values s[0..4] (indices 4..8): widths 0:1..2, 1:2..3, 2:1..2 and allowed transitions (0,1),(1,2),(2,0)
            int[] s = new int[]{vals.get(4), vals.get(5), vals.get(6), vals.get(7), vals.get(8)};
            int idx = 0;
            while (idx < s.length) {
                int v = s[idx];
                int end = idx + 1;
                while (end < s.length && s[end] == v) end++;
                int w = end - idx;
                if (v == 0 || v == 2) assertTrue(w >= 1 && w <= 2, "Bad width for " + v + ": " + w);
                else if (v == 1) assertTrue(w >= 2 && w <= 3, "Bad width for 1: " + w);
                else fail("Unexpected value: " + v);
                if (end < s.length) {
                    int next = s[end];
                    assertEquals((v + 1) % 3, next, "Forbidden transition " + v + " -> " + next);
                }
                idx = end;
            }
            // Verify instantiation k[0]=1, k[1]=3 (indices 9, 10)
            assertEquals(1, vals.get(9));
            assertEquals(3, vals.get(10));
        }
    }

    @Test
    public void testMinimumMaximumArgElementAndChannelVariants() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 1..5 </array>
                    <var id="minIdx"> 1..3 </var>
                    <var id="maxIdx"> 1..3 </var>
                    <var id="eVal"> 1..10 </var>
                    <var id="idx"> 1..3 </var>
                    <array id="mat" size="[2][2]"> 1..4 </array>
                    <var id="mr"> 1..2 </var>
                    <var id="mc"> 1..2 </var>
                    <var id="mv"> 1..4 </var>
                    <array id="ch1" size="[3]"> 1..3 </array>
                    <array id="chb" size="[3]"> 0 1 </array>
                    <var id="chv"> 1..3 </var>
                  </variables>
                  <constraints>
                    <minimum>
                      <list> x[] </list>
                      <condition> (ge,2) </condition>
                    </minimum>
                    <minimum>
                      <list> add(x[0],1) add(x[1],1) </list>
                      <condition> (ge,3) </condition>
                    </minimum>
                    <maximum>
                      <list> x[] </list>
                      <condition> (le,4) </condition>
                    </maximum>
                    <maximum>
                      <list> add(x[0],1) add(x[1],1) </list>
                      <condition> (le,5) </condition>
                    </maximum>
                    <minimumArg rank="last">
                      <list> add(x[0],0) add(x[1],0) add(x[2],0) </list>
                      <condition> (ge,0) </condition>
                    </minimumArg>
                    <maximumArg rank="last">
                      <list> add(x[0],0) add(x[1],0) add(x[2],0) </list>
                      <condition> (le,2) </condition>
                    </maximumArg>
                    <element>
                      <list startIndex="1"> x[] </list>
                      <index> idx </index>
                      <value> eVal </value>
                    </element>
                    <element>
                      <list startIndex="1"> 2 3 4 </list>
                      <index> idx </index>
                      <value> eVal </value>
                    </element>
                    <element>
                      <list> x[] </list>
                      <value> 3 </value>
                    </element>
                    <element>
                      <matrix startRowIndex="1" startColIndex="1">
                        (mat[0][0],mat[0][1])
                        (mat[1][0],mat[1][1])
                      </matrix>
                      <index> mr mc </index>
                      <value> mv </value>
                    </element>
                    <channel>
                      <list startIndex="1"> ch1[] </list>
                    </channel>
                    <channel>
                      <list startIndex="1"> chb[] </list>
                      <value> chv </value>
                    </channel>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("min_max_elem_channel", xml);
    }

    @Test
    public void testCumulativeAllOverloadsAndDecomp() throws Exception {
        // Test LE/LT conditions (CP cumulative) and GE condition (decomposition path)
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="s1" size="[3]"> 0..5 </array>
                    <array id="e1" size="[3]"> 2..7 </array>
                    <array id="l1" size="[3]"> 1..2 </array>
                    <array id="h1" size="[3]"> 1..2 </array>
                    <var id="cap"> 2..4 </var>
                    <array id="s2" size="[2]"> 0..2 </array>
                    <array id="h2" size="[2]"> 1..2 </array>
                  </variables>
                  <constraints>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> 2 2 2 </lengths>
                      <heights> 1 2 1 </heights>
                      <condition> (lt,4) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> 2 2 2 </lengths>
                      <ends> e1[] </ends>
                      <heights> 1 1 1 </heights>
                      <condition> (lt,cap) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> 2 2 2 </lengths>
                      <heights> h1[] </heights>
                      <condition> (le,3) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> l1[] </lengths>
                      <heights> 1 1 1 </heights>
                      <condition> (le,3) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> l1[] </lengths>
                      <heights> h1[] </heights>
                      <condition> (le,4) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> 2 2 2 </lengths>
                      <ends> e1[] </ends>
                      <heights> h1[] </heights>
                      <condition> (le,4) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s1[] </origins>
                      <lengths> l1[] </lengths>
                      <ends> e1[] </ends>
                      <heights> 1 1 1 </heights>
                      <condition> (le,3) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s2[] </origins>
                      <lengths> 2 2 </lengths>
                      <heights> h2[] </heights>
                      <condition> (in,0..3) </condition>
                    </cumulative>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("cumulative_all", xml);
    }

    @Test
    public void testNoOverlap1DAnd2DVariants() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="o1" size="[3]"> 0..10 </array>
                    <array id="l1" size="[3]"> 0..3 </array>
                    <array id="o2" size="[3]"> 0..10 </array>
                    <array id="l2" size="[3]"> 1..3 </array>
                    <array id="px" size="[2]"> 0..5 </array>
                    <array id="py" size="[2]"> 0..5 </array>
                    <array id="lx" size="[2]"> 0..3 </array>
                    <array id="ly" size="[2]"> 2..3 </array>
                  </variables>
                  <constraints>
                    <noOverlap>
                      <origins> o1[] </origins>
                      <lengths> 2 3 2 </lengths>
                    </noOverlap>
                    <noOverlap zeroIgnored="true">
                      <origins> o1[] </origins>
                      <lengths> l1[] </lengths>
                    </noOverlap>
                    <noOverlap zeroIgnored="true">
                      <origins> o2[] </origins>
                      <lengths> l2[] </lengths>
                    </noOverlap>
                    <noOverlap zeroIgnored="true">
                      <origins> (px[0],py[0])(px[1],py[1]) </origins>
                      <lengths> (lx[0],ly[0])(lx[1],ly[1]) </lengths>
                    </noOverlap>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("noOverlap_variants", xml);

        // Also test mixed 2D noOverlap (var lx, int ly) - verified directly since xcsp3-tools SolutionChecker omits this overload
        String mixedXml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="px" size="[2]"> 0..5 </array>
                    <array id="py" size="[2]"> 0..5 </array>
                    <array id="lx" size="[2]"> 0..3 </array>
                  </variables>
                  <constraints>
                    <noOverlap zeroIgnored="true">
                      <origins> (px[0],py[0])(px[1],py[1]) </origins>
                      <lengths> (lx[0],2)(lx[1],2) </lengths>
                    </noOverlap>
                  </constraints>
                </instance>
                """;
        Path mixedFile = tempDir.resolve("noOverlap_mixed.xml");
        Files.writeString(mixedFile, mixedXml);
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(mixedFile.toString())) {
            ModelingBlackBox.Result outcome = ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 5);
            assertTrue(outcome.solution().isPresent(), "Expected solution for noOverlap_mixed");
            List<Integer> v = outcome.values(instance.decisionVars()).orElseThrow();
            int px0 = v.get(0), px1 = v.get(1), py0 = v.get(2), py1 = v.get(3), lx0 = v.get(4), lx1 = v.get(5);
            boolean ok = lx0 == 0 || lx1 == 0 || px0 + lx0 <= px1 || px1 + lx1 <= px0 || py0 + 2 <= py1 || py1 + 2 <= py0;
            assertTrue(ok, "Mixed 2D noOverlap violated: " + v);
        }
    }

    @Test
    public void testBinPackingAndCircuitVariants() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="b1" size="[3]"> 0..2 </array>
                    <array id="lim" size="[3]"> 3..5 </array>
                    <array id="b2" size="[3]"> 1..2 </array>
                    <array id="c1" size="[4]"> 0..3 </array>
                    <array id="c2" size="[4]"> 0..3 </array>
                    <array id="c3" size="[4]"> 0..3 </array>
                  </variables>
                  <constraints>
                    <binPacking>
                      <list> b1[] </list>
                      <sizes> 2 2 3 </sizes>
                      <limits> lim[] </limits>
                    </binPacking>
                    <binPacking>
                      <list> b2[] </list>
                      <sizes> 2 3 4 </sizes>
                      <condition> (le,5) </condition>
                    </binPacking>
                    <binPacking>
                      <list> b1[] </list>
                      <sizes> 2 2 3 </sizes>
                      <conditions> (ge,0) (le,5) (le,5) </conditions>
                    </binPacking>
                    <circuit>
                      <list> c1[] </list>
                      <size> 4 </size>
                    </circuit>
                    <circuit>
                      <list> c2[] </list>
                      <size> 3 </size>
                    </circuit>
                    <circuit> c3[] </circuit>
                    <intension> ne(c3[0],0) </intension>
                    <intension> ne(c3[1],1) </intension>
                    <intension> ne(c3[2],2) </intension>
                    <intension> ne(c3[3],3) </intension>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("binpacking_circuit", xml);
    }

    @Test
    public void testBinPackingConditionAsBoolAllOperators() throws Exception {
        // Exercises conditionAsBool for Val, Var, Intvl, Intset when empty bin does not satisfy condition
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[3]"> 0..2 </array>
                    <var id="t"> 3..5 </var>
                  </variables>
                  <constraints>
                    <binPacking>
                      <list> x[] </list>
                      <sizes> 2 2 4 </sizes>
                      <condition> (eq,t) </condition>
                    </binPacking>
                    <binPacking>
                      <list> x[] </list>
                      <sizes> 2 2 4 </sizes>
                      <condition> (in,3..7) </condition>
                    </binPacking>
                    <binPacking>
                      <list> x[] </list>
                      <sizes> 2 2 4 </sizes>
                      <condition> (notin,0..2) </condition>
                    </binPacking>
                    <binPacking>
                      <list> x[] </list>
                      <sizes> 2 2 4 </sizes>
                      <condition> (in,{3,4,7}) </condition>
                    </binPacking>
                    <binPacking>
                      <list> x[] </list>
                      <sizes> 2 2 4 </sizes>
                      <condition> (notin,{0,1,2}) </condition>
                    </binPacking>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("binpacking_cond_bool", xml);
    }

    @Test
    public void testAllObjectiveTypes() throws Exception {
        // 1. Minimize single var
        String minVar = """
                <instance format="XCSP3" type="COP">
                  <variables><var id="x"> 2..5 </var></variables>
                  <objectives><minimize> x </minimize></objectives>
                </instance>
                """;
        assertEquals(2, solveAndVerifyXml("obj_min_var", minVar).objectiveValue().orElseThrow());

        // 2. Maximize single var
        String maxVar = """
                <instance format="XCSP3" type="COP">
                  <variables><var id="x"> 2..5 </var></variables>
                  <objectives><maximize> x </maximize></objectives>
                </instance>
                """;
        assertEquals(5, solveAndVerifyXml("obj_max_var", maxVar).objectiveValue().orElseThrow());

        // 3. Minimize expression
        String minExpr = """
                <instance format="XCSP3" type="COP">
                  <variables><var id="x"> 1..4 </var><var id="y"> 1..4 </var></variables>
                  <objectives><minimize type="expression"> add(x,y) </minimize></objectives>
                </instance>
                """;
        assertEquals(2, solveAndVerifyXml("obj_min_expr", minExpr).objectiveValue().orElseThrow());

        // 4. Minimize sum with coeffs
        String minSumCoefs = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 1..3 </array></variables>
                  <objectives>
                    <minimize type="sum">
                      <list> x[] </list>
                      <coeffs> 2 3 </coeffs>
                    </minimize>
                  </objectives>
                </instance>
                """;
        assertEquals(5, solveAndVerifyXml("obj_min_sum_c", minSumCoefs).objectiveValue().orElseThrow());

        // 5. Maximize sum without coeffs
        String maxSum = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 1..3 </array></variables>
                  <objectives><maximize type="sum"> x[] </maximize></objectives>
                </instance>
                """;
        assertEquals(6, solveAndVerifyXml("obj_max_sum", maxSum).objectiveValue().orElseThrow());

        // 6. Maximize minimum with coeffs
        String maxMinCoefs = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 1..3 </array></variables>
                  <objectives>
                    <maximize type="minimum">
                      <list> x[] </list>
                      <coeffs> 2 3 </coeffs>
                    </maximize>
                  </objectives>
                </instance>
                """;
        assertEquals(6, solveAndVerifyXml("obj_max_min_c", maxMinCoefs).objectiveValue().orElseThrow());

        // 7. Minimize product
        String minProd = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 2..4 </array></variables>
                  <objectives><minimize type="product"> x[] </minimize></objectives>
                </instance>
                """;
        assertEquals(4, solveAndVerifyXml("obj_min_prod", minProd).objectiveValue().orElseThrow());

        // 8. Maximize nValues on expressions
        String maxNVal = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[3]"> 1..3 </array></variables>
                  <objectives><maximize type="nValues"> add(x[0],0) add(x[1],0) add(x[2],0) </maximize></objectives>
                </instance>
                """;
        assertEquals(3, solveAndVerifyXml("obj_max_nval", maxNVal).objectiveValue().orElseThrow());

        // 9. Minimize maximum on expressions with coeffs
        String minMaxTreesCoefs = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 1..3 </array></variables>
                  <objectives>
                    <minimize type="maximum">
                      <list> add(x[0],1) add(x[1],1) </list>
                      <coeffs> 2 3 </coeffs>
                    </minimize>
                  </objectives>
                </instance>
                """;
        assertEquals(6, solveAndVerifyXml("obj_min_max_tc", minMaxTreesCoefs).objectiveValue().orElseThrow());

        // 10. Maximize product on expressions with coeffs
        String maxProdTreesCoefs = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 1..2 </array></variables>
                  <objectives>
                    <maximize type="product">
                      <list> add(x[0],0) add(x[1],0) </list>
                      <coeffs> 2 3 </coeffs>
                    </maximize>
                  </objectives>
                </instance>
                """;
        assertEquals(24, solveAndVerifyXml("obj_max_prod_tc", maxProdTreesCoefs).objectiveValue().orElseThrow());
    }

    @Test
    public void testSymbolicVariablesAndConstraints() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="c" size="[3]" type="symbolic"> red green blue </array>
                    <var id="s" type="symbolic"> red green </var>
                  </variables>
                  <constraints>
                    <allDifferent> c[] </allDifferent>
                    <extension>
                      <list> s </list>
                      <supports> red </supports>
                    </extension>
                    <extension>
                      <list> c[0] c[1] </list>
                      <supports> (red,green)(green,blue) </supports>
                    </extension>
                    <intension> ne(c[0],s) </intension>
                  </constraints>
                </instance>
                """;
        int nSol = countAndVerifyAllSolutions("symbolic_all", xml);
        // s = red, c[0] != red => (c[0], c[1]) = (green, blue), c[2] = red -> 1 solution
        assertEquals(1, nSol);
    }

    @Test
    public void testBuildInstantiationMismatchThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> XCSP3.buildInstantiation(new String[]{"x", "y"}, List.of(1)));
    }

    @Test
    public void testUnsupportedLexObjectiveThrows() throws Exception {
        String xml = """
                <instance format="XCSP3" type="COP">
                  <variables><array id="x" size="[2]"> 0..2 </array></variables>
                  <objectives><minimize type="lex"> x[] </minimize></objectives>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("lex_obj.xml");
        Files.writeString(xmlFile, xml);
        assertThrows(NotImplementedException.class, () -> {
            try (XCSP3.XCSP3LoadedInstance ignored = XCSP3.load(xmlFile.toString())) {
                // should throw during load
            }
        });
    }

    @Test
    public void testUnsatInstance() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables><array id="x" size="[3]"> 0..1 </array></variables>
                  <constraints><allDifferent> x[] </allDifferent></constraints>
                </instance>
                """;
        assertUnsat("unsat_pigeonhole", xml);
    }

    @Test
    public void testCumulativeEventPointDecomp() throws Exception {
        // Large horizon ((maxT - minT) * n > 100_000) exercises the event-point decomposition branch
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="s" size="[2]"> 0 100000 </array>
                    <array id="h" size="[2]"> 1 2 </array>
                  </variables>
                  <constraints>
                    <cumulative>
                      <origins> s[] </origins>
                      <lengths> 5 5 </lengths>
                      <heights> h[] </heights>
                      <condition> (in,1..3) </condition>
                    </cumulative>
                    <cumulative>
                      <origins> s[] </origins>
                      <lengths> 5 5 </lengths>
                      <heights> 1 1 </heights>
                      <condition> (in,1..2) </condition>
                    </cumulative>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("cumul_event_point.xml");
        Files.writeString(xmlFile, xml);
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(xmlFile.toString())) {
            ModelingBlackBox.Result outcome = ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 5);
            assertTrue(outcome.solution().isPresent(), "Expected solution for cumul_event_point");
        }
    }

    @Test
    public void testConditionalEqualityDecompAllBranches() throws Exception {
        // 1. maxStar < minEq (x0 in 0..4 => (*,*), x0 in 5..25 => (x0,v,v))
        StringBuilder t1 = new StringBuilder();
        for (int a = 0; a <= 4; a++) t1.append("(").append(a).append(",*,*)");
        for (int a = 5; a <= 25; a++) {
            for (int v = 0; v <= 29; v++) t1.append("(").append(a).append(",").append(v).append(",").append(v).append(")");
        }
        // 2. non-contiguous starSet (x0 in {0, 20} => (*,*), x0 in 1..19 => (x0,v,v))
        StringBuilder t2 = new StringBuilder();
        t2.append("(0,*,*)(20,*,*)");
        for (int a = 1; a <= 19; a++) {
            for (int v = 0; v <= 29; v++) t2.append("(").append(a).append(",").append(v).append(",").append(v).append(")");
        }
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <var id="a0"> 0..25 </var>
                    <var id="a1"> 0..29 </var>
                    <var id="a2"> 0..29 </var>
                    <var id="b0"> 0..20 </var>
                    <var id="b1"> 0..29 </var>
                    <var id="b2"> 0..29 </var>
                  </variables>
                  <constraints>
                    <extension>
                      <list> a0 a1 a2 </list>
                      <supports> %s </supports>
                    </extension>
                    <extension>
                      <list> b0 b1 b2 </list>
                      <supports> %s </supports>
                    </extension>
                    <intension> eq(a0,10) </intension>
                    <intension> eq(b0,5) </intension>
                    <intension> eq(a1,3) </intension>
                    <intension> eq(b1,4) </intension>
                  </constraints>
                </instance>
                """.formatted(t1, t2);
        solveAndVerifyXml("cond_eq_branches", xml);
    }

    @Test
    public void testChannelUnequalListsMinMaxWithIndexAndNoOverlapNonZero() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="x" size="[2]"> 0..3 </array>
                    <array id="y" size="[4]"> 0..2 </array>
                    <array id="a" size="[3]"> 1..4 </array>
                    <var id="imax"> 1..3 </var>
                    <var id="imin"> 1..3 </var>
                    <array id="px" size="[2]"> 0..5 </array>
                    <array id="py" size="[2]"> 0..5 </array>
                    <array id="lx" size="[2]"> 1..2 </array>
                    <array id="ly" size="[2]"> 1..2 </array>
                  </variables>
                  <constraints>
                    <channel>
                      <list> x[] </list>
                      <list> y[] </list>
                    </channel>
                    <maximum>
                      <list startIndex="1"> a[] </list>
                      <index rank="first"> imax </index>
                      <condition> (ge,3) </condition>
                    </maximum>
                    <minimum>
                      <list startIndex="1"> a[] </list>
                      <index rank="last"> imin </index>
                      <condition> (le,2) </condition>
                    </minimum>
                    <noOverlap zeroIgnored="false">
                      <origins> (px[0],py[0])(px[1],py[1]) </origins>
                      <lengths> (lx[0],ly[0])(lx[1],ly[1]) </lengths>
                    </noOverlap>
                    <noOverlap zeroIgnored="false">
                      <origins> (px[0],py[0])(px[1],py[1]) </origins>
                      <lengths> (2,2)(2,2) </lengths>
                    </noOverlap>
                  </constraints>
                </instance>
                """;
        solveAndVerifyXml("channel_minmax_idx_nooverlap", xml);
    }

    @Test
    public void testCircuitWithStartIndex1() throws Exception {
        String xml = """
                <instance format="XCSP3" type="CSP">
                  <variables>
                    <array id="c" size="[4]"> 1..4 </array>
                  </variables>
                  <constraints>
                    <circuit>
                      <list startIndex="1"> c[] </list>
                      <size> 4 </size>
                    </circuit>
                  </constraints>
                </instance>
                """;
        Path xmlFile = tempDir.resolve("circuit_start1.xml");
        Files.writeString(xmlFile, xml);
        try (XCSP3.XCSP3LoadedInstance instance = XCSP3.load(xmlFile.toString())) {
            ModelingBlackBox.Result outcome = ModelingBlackBox.solve(instance.md(), instance.decisionVars(), 5);
            assertTrue(outcome.solution().isPresent());
            List<Integer> vals = outcome.values(instance.decisionVars()).orElseThrow();
            // Verify single cycle of length 4 on 1..4
            boolean[] visited = new boolean[4];
            int cur = 0;
            for (int step = 0; step < 4; step++) {
                assertFalse(visited[cur]);
                visited[cur] = true;
                cur = vals.get(cur) - 1;
            }
            assertEquals(0, cur);
        }
    }
}
