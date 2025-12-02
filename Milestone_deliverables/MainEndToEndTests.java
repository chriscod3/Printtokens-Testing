import static org.junit.Assert.*;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.PrintWriter;

public class MainEndToEndTests {

    // Helper method to run Printtokens.main with specified args and stdin content
    private String runMainWithArgsAndInput(String[] args, String stdinContent) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        InputStream originalIn = System.in;

        try {
            System.setOut(new PrintStream(out));
            if (stdinContent != null) {
                System.setIn(new ByteArrayInputStream(stdinContent.getBytes()));
            }
            Printtokens.main(args);
        } finally {
            System.setOut(originalOut);
            System.setIn(originalIn);
        }

        return out.toString();
    }


    // no args tests and empty input tests
    @Test
    public void test_main_noArgs_emptyInput_noOutput() {
        String out = runMainWithArgsAndInput(new String[]{}, "");
        assertEquals("", out);
    }

    // no args tests with single token input
    @Test
    public void test_main_noArgs_lparenFromStdin_printsLparen() {
        String out = runMainWithArgsAndInput(new String[]{}, "(");
        assertEquals("lparen.\n", out);
    }

    // one arg tests with empty file
    @Test
    public void test_main_oneArg_emptyFile_noOutput() throws Exception {
        // Create an empty temp file
        File temp = File.createTempFile("empty", ".txt");
        temp.deleteOnExit();

        String out = runMainWithArgsAndInput(
                new String[]{temp.getAbsolutePath()},
                null  // stdin not used
        );
        assertEquals("", out);
    }

    // two args tests with error in stdin
    @Test
    public void test_main_twoArgs_errorThenLparenFromStdin() {
        String[] args = {"file1.txt", "extra"};
        String out = runMainWithArgsAndInput(args, "(");

        String expected =
                "Error! Please give the token stream\n" +
                "lparen.\n";

        assertEquals(expected, out);
    }

    // one arg tests with file containing multiple tokens
    @Test
    public void test_main_oneArg_fileWithKeywordAndLparen() throws Exception {
        // Create a temp file containing: and (
        File temp = File.createTempFile("tokens", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.print("and (");
        pw.close();

        String out = runMainWithArgsAndInput(
                new String[]{temp.getAbsolutePath()},
                null  // stdin not used
        );

        String expected =
                "keyword,\"and\".\n" +
                "lparen.\n";

        assertEquals(expected, out);
    }

    // no args tests with numeric token from stdin
    @Test
    public void test_main_noArgs_numericFromStdin() {
        String out = runMainWithArgsAndInput(new String[]{}, "123");
        assertEquals("numeric,123.\n", out);
    }
}
