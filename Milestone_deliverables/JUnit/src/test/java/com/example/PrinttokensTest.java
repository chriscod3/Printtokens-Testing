package com.example;

import org.junit.*;
import static org.junit.Assert.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class PrinttokensTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;
    private InputStream originalIn;

    @Before
    public void setUpStreams() {
        originalOut = System.out;      // Save original System.out
        originalIn = System.in;        // Save original System.in
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
        outContent.reset();
    }

    // ------------------------------
    // Helper method tests
    // ------------------------------

    @Test
    public void testIsKeywordTrue() {
        assertTrue(Printtokens.is_keyword("and"));
        assertTrue(Printtokens.is_keyword("lambda"));
    }

    @Test
    public void testIsKeywordFalse() {
        assertFalse(Printtokens.is_keyword("hello"));
        assertFalse(Printtokens.is_keyword("123"));
    }

    @Test
    public void testIsSpecSymbolTrue() {
        assertTrue(Printtokens.is_spec_symbol('('));
        assertTrue(Printtokens.is_spec_symbol(')'));
        assertTrue(Printtokens.is_spec_symbol('['));
        assertTrue(Printtokens.is_spec_symbol(','));
    }

    @Test
    public void testIsSpecSymbolFalse() {
        assertFalse(Printtokens.is_spec_symbol('a'));
        assertFalse(Printtokens.is_spec_symbol('1'));
    }

    @Test
    public void testTokenTypeKeyword() {
        assertEquals(Printtokens.keyword, Printtokens.token_type("and"));
    }

    @Test
    public void testTokenTypeSpecSymbol() {
        assertEquals(Printtokens.spec_symbol, Printtokens.token_type("("));
    }

    // ------------------------------
    // get_token tests
    // ------------------------------

    @Test
    public void testGetTokenSimpleIdentifier() throws Exception {
        File temp = File.createTempFile("tokens", ".txt");
        Files.write(temp.toPath(), "hello ".getBytes(StandardCharsets.UTF_8));

        Printtokens p = new Printtokens();
        BufferedReader br = p.open_token_stream(temp.getAbsolutePath());

        String tok = p.get_token(br);

        assertEquals("hello", tok);

        br.close();
        temp.delete();
    }

    @Test
    public void testGetTokenSpecialSymbol() throws Exception {
        File temp = File.createTempFile("tokens", ".txt");
        Files.write(temp.toPath(), "(".getBytes(StandardCharsets.UTF_8));

        Printtokens p = new Printtokens();
        BufferedReader br = p.open_token_stream(temp.getAbsolutePath());

        String tok = p.get_token(br);

        assertEquals("(", tok);

        br.close();
        temp.delete();
    }

    // ------------------------------
    // print_token tests
    // ------------------------------

    @Test
    public void testPrintTokenKeyword() {
        Printtokens p = new Printtokens();
        p.print_token("and");
        assertEquals("keyword,\"and\".\n", outContent.toString());
    }

    @Test
    public void testPrintTokenSpecSymbol() {
        Printtokens p = new Printtokens();
        p.print_token("(");
        assertEquals("lparen.\n", outContent.toString());
    }

    @Test
    public void testPrintTokenIdentifier() {
        Printtokens p = new Printtokens();
        p.print_token("foo");
        assertEquals("identifier,\"foo\".\n", outContent.toString());
    }

    // ------------------------------
    // main() tests
    // ------------------------------

    @Test
    public void testMainMoreThanOneArgumentPrintsError() {
        System.setIn(new ByteArrayInputStream(new byte[0]));

        String[] args = {"file1.txt", "file2.txt"};
        Printtokens.main(args);

        String output = outContent.toString();
        assertTrue(output.contains("Error! Please give the token stream"));
    }

    @Test
    public void testMainReadsFromStdinWhenNoArgs() {
        String input = "and (";
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));

        String[] args = {};
        Printtokens.main(args);

        String output = outContent.toString();
        assertTrue(output.contains("keyword,\"and\"."));
        assertTrue(output.contains("lparen."));
    }

    @Test
    public void testMainReadsFromFileWhenOneArg() throws Exception {
        File temp = File.createTempFile("tokens", ".txt");
        Files.write(temp.toPath(), "and (".getBytes(StandardCharsets.UTF_8));

        String[] args = {temp.getAbsolutePath()};
        Printtokens.main(args);

        String output = outContent.toString();
        assertTrue(output.contains("keyword,\"and\"."));
        assertTrue(output.contains("lparen."));

        temp.delete();
    }
}
