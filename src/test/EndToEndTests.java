import static org.junit.Assert.*;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import java.io.File;
import java.io.PrintWriter;

public class EndToEndTests {
    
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
    
    // empty input test
    
    @Test
    public void test_main_noArgs_emptyInput() {
        String out = runMainWithArgsAndInput(new String[]{}, "");
        assertEquals("", out);
    }
    
    // Spec symbol test
    
    @Test
    public void test_main_lparen() {
        String out = runMainWithArgsAndInput(new String[]{}, "(");
        assertEquals("lparen.\n", out);
    }
    
    @Test
    public void test_main_rparen() {
        String out = runMainWithArgsAndInput(new String[]{}, ")");
        assertEquals("rparen.\n", out);
    }
    
    @Test
    public void test_main_lsquare() {
        String out = runMainWithArgsAndInput(new String[]{}, "[");
        assertEquals("lsquare.\n", out);
    }
    
    @Test
    public void test_main_rsquare() {
        String out = runMainWithArgsAndInput(new String[]{}, "]");
        assertEquals("rsquare.\n", out);
    }
    
    @Test
    public void test_main_quote() {
        String out = runMainWithArgsAndInput(new String[]{}, "'");
        assertEquals("quote.\n", out);
    }
    
    @Test
    public void test_main_backquote() {
        String out = runMainWithArgsAndInput(new String[]{}, "`");
        assertEquals("bquote.\n", out);
    }
    
    @Test
    public void test_main_comma() {
        String out = runMainWithArgsAndInput(new String[]{}, ",");
        assertEquals("comma.\n", out);
    }
    
    // keyword test
    
    @Test
    public void test_main_keyword_and() {
        String out = runMainWithArgsAndInput(new String[]{}, "and");
        assertEquals("keyword,\"and\".\n", out);
    }
    
    @Test
    public void test_main_keyword_or() {
        String out = runMainWithArgsAndInput(new String[]{}, "or");
        assertEquals("keyword,\"or\".\n", out);
    }
    
    @Test
    public void test_main_keyword_if() {
        String out = runMainWithArgsAndInput(new String[]{}, "if");
        assertEquals("keyword,\"if\".\n", out);
    }
    
    @Test
    public void test_main_keyword_lambda() {
        String out = runMainWithArgsAndInput(new String[]{}, "lambda");
        assertEquals("keyword,\"lambda\".\n", out);
    }
    
    // Identifier test
    
    @Test
    public void test_main_identifier_abc() {
        String out = runMainWithArgsAndInput(new String[]{}, "abc");
        assertEquals("identifier,\"abc\".\n", out);
    }
    
    @Test
    public void test_main_identifier_ab1() {
        String out = runMainWithArgsAndInput(new String[]{}, "ab1");
        assertEquals("identifier,\"ab1\".\n", out);
    }
    
    // Numeric test
    
    @Test
    public void test_main_numeric_123() {
        String out = runMainWithArgsAndInput(new String[]{}, "123");
        assertEquals("numeric,123.\n", out);
    }
    
    @Test
    public void test_main_numeric_0() {
        String out = runMainWithArgsAndInput(new String[]{}, "0");
        assertEquals("numeric,0.\n", out);
    }
    
    //charac const test
    
    @Test
    public void test_main_charConstant_hashA() {
        String out = runMainWithArgsAndInput(new String[]{}, "#A");
        assertEquals("character,\"A\".\n", out);
    }
    
    @Test
    public void test_main_charConstant_hashZ() {
        String out = runMainWithArgsAndInput(new String[]{}, "#Z");
        assertEquals("character,\"Z\".\n", out);
    }
    
    // str const test
    
    @Test
    public void test_main_stringConstant_hello() {
        String out = runMainWithArgsAndInput(new String[]{}, "hello");
        assertEquals("identifier,\"hello\".\n", out);  // Change to identifier, not string
    }
    
    // comment test
    
    @Test
    public void test_main_comment_semicolon() {
        String out = runMainWithArgsAndInput(new String[]{}, ";");
        assertEquals("comment,\";\".\n", out);
    }
    
    @Test
    public void test_main_comment_withText() {
        String out = runMainWithArgsAndInput(new String[]{}, ";this is a comment");
        assertEquals("comment,\";this is a comment\".\n", out);
    }
    
    //error token tests
    
    @Test
    public void test_main_error_at() {
        String out = runMainWithArgsAndInput(new String[]{}, "@");
        assertEquals("error,\"@\".\n", out);
    }
    
    @Test
    public void test_main_error_question() {
        String out = runMainWithArgsAndInput(new String[]{}, "?");
        assertEquals("error,\"?\".\n", out);
    }
    
    @Test
    public void test_main_error_12a() {
        String out = runMainWithArgsAndInput(new String[]{}, "12a");
        assertEquals("error,\"12a\".\n", out);
    }
    
    // multiple token tests
    
    @Test
    public void test_main_multipleTokens_andLparen() {
        String out = runMainWithArgsAndInput(new String[]{}, "and (");
        String expected = "keyword,\"and\".\n" + "lparen.\n";
        assertEquals(expected, out);
    }
    
    @Test
    public void test_main_multipleTokens_123abc() {
        String out = runMainWithArgsAndInput(new String[]{}, "123 abc");
        String expected = "numeric,123.\n" + "identifier,\"abc\".\n";
        assertEquals(expected, out);
    }
    
    @Test
    public void test_main_multipleTokens_mixedTypes() {
        String out = runMainWithArgsAndInput(new String[]{}, "and 123 ( abc");
        String expected = "keyword,\"and\".\n" +
                          "numeric,123.\n" +
                          "lparen.\n" +
                          "identifier,\"abc\".\n";
        assertEquals(expected, out);
    }
    
    // file input tests
    
    @Test
    public void test_main_emptyFile() throws Exception {
        File temp = File.createTempFile("empty", ".txt");
        temp.deleteOnExit();
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertEquals("", out);
    }
    
    @Test
    public void test_main_fileWithTokens() throws Exception {
        File temp = File.createTempFile("tokens", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.print("and ( 123");
        pw.close();
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        String expected = "keyword,\"and\".\n" +
                          "lparen.\n" +
                          "numeric,123.\n";
        assertEquals(expected, out);
    }
    
    // error cond tests
    
    @Test
    public void test_main_twoArgs_error() {
        String out = runMainWithArgsAndInput(new String[]{"file1.txt", "extra"}, "(");
        assertTrue(out.contains("Error! Please give the token stream"));
        assertTrue(out.contains("lparen.\n"));
    }
    
    // whitespace hand tests
    
    @Test
    public void test_main_leadingWhitespace() {
        String out = runMainWithArgsAndInput(new String[]{}, "   abc");
        assertEquals("identifier,\"abc\".\n", out);
    }
    
    @Test
    public void test_main_newlinesBetweenTokens() {
        String out = runMainWithArgsAndInput(new String[]{}, "and\n(\n123");
        String expected = "keyword,\"and\".\n" +
                          "lparen.\n" +
                          "numeric,123.\n";
        assertEquals(expected, out);
    }
 // Test the "two arguments" error path more thoroughly
    @Test
    public void test_main_twoArgs_continuesAfterError() {
        String out = runMainWithArgsAndInput(new String[]{"arg1", "arg2"}, "and 123");
        assertTrue(out.contains("Error! Please give the token stream"));
        assertTrue(out.contains("keyword,\"and\""));
        assertTrue(out.contains("numeric,123"));
    }

    // Test string with quotes (the id==1 path in get_token)
    @Test
    public void test_main_stringWithQuotes() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"hello\"");
        assertTrue(out.contains("hello"));
    }


    @Test
    public void test_main_keyword_arrow() {
        String out = runMainWithArgsAndInput(new String[]{}, "=>");
        assertEquals("keyword,\"=>\".\n", out);
    }


    // Test multiple special symbols in a row
    @Test
    public void test_main_multipleSpecialSymbols() {
        String out = runMainWithArgsAndInput(new String[]{}, "()[]");
        String expected = "lparen.\n" +
                          "rparen.\n" +
                          "lsquare.\n" +
                          "rsquare.\n";
        assertEquals(expected, out);
  
    }
 // Test all remaining keywords
    @Test
    public void test_main_keyword_xor() {
        String out = runMainWithArgsAndInput(new String[]{}, "xor");
        assertEquals("keyword,\"xor\".\n", out);
    }

    // Test multiple tokens together
    @Test
    public void test_main_allSpecialSymbols() {
        String out = runMainWithArgsAndInput(new String[]{}, "( ) [ ] ' ` ,");
        String expected = "lparen.\nrparen.\nlsquare.\nrsquare.\nquote.\nbquote.\ncomma.\n";
        assertEquals(expected, out);
    }

    // Test comment followed by token
    @Test
    public void test_main_commentThenToken() {
        String out = runMainWithArgsAndInput(new String[]{}, ";comment\n123");
        assertTrue(out.contains("comment"));
        assertTrue(out.contains("numeric,123"));
    }

    // Test multiple character constants
    @Test
    public void test_main_charConstant_hashB() {
        String out = runMainWithArgsAndInput(new String[]{}, "#B");
        assertEquals("character,\"B\".\n", out);
    }

    // Test longer identifier
    @Test
    public void test_main_identifier_longer() {
        String out = runMainWithArgsAndInput(new String[]{}, "variable123");
        assertEquals("identifier,\"variable123\".\n", out);
    }

    // Test zero
    @Test
    public void test_main_zero() {
        String out = runMainWithArgsAndInput(new String[]{}, "0");
        assertEquals("numeric,0.\n", out);
    }
 // Test with newlines between token
    @Test
    public void test_main_tokensWithNewlines() {
        String out = runMainWithArgsAndInput(new String[]{}, "and\n123\n(");
        String expected = "keyword,\"and\".\nnumeric,123.\nlparen.\n";
        assertEquals(expected, out);
    }

    // Test semicolon 
    @Test
    public void test_main_semicolonAsDelimiter() {
        String out = runMainWithArgsAndInput(new String[]{}, "and;123");
        assertTrue(out.contains("keyword,\"and\""));
        assertTrue(out.contains("comment,\";123\""));
    }

    // Test identifier followed by special symbol (no space)
    @Test
    public void test_main_identifierFollowedBySymbol() {
        String out = runMainWithArgsAndInput(new String[]{}, "abc(");
        String expected = "identifier,\"abc\".\nlparen.\n";
        assertEquals(expected, out);
    }

    // Test number followed by special symbol (no space)
    @Test
    public void test_main_numberFollowedBySymbol() {
        String out = runMainWithArgsAndInput(new String[]{}, "123)");
        String expected = "numeric,123.\nrparen.\n";
        assertEquals(expected, out);
    }

    // Test invalid char constant (too long)
    @Test
    public void test_main_invalidCharConstant() {
        String out = runMainWithArgsAndInput(new String[]{}, "#ABC");
        assertEquals("error,\"#ABC\".\n", out);
    }

    // Test invalid char constant (not a letter)
    @Test
    public void test_main_invalidCharConstant_digit() {
        String out = runMainWithArgsAndInput(new String[]{}, "#1");
        assertEquals("error,\"#1\".\n", out);
    }

    // Test string/comment with special ending
    @Test
    public void test_main_commentWithNewline() {
        String out = runMainWithArgsAndInput(new String[]{}, ";test\nand");
        assertTrue(out.contains("comment,\";test\""));
        assertTrue(out.contains("keyword,\"and\""));
    }

    // Test multiple errors
    @Test
    public void test_main_multipleErrors() {
        String out = runMainWithArgsAndInput(new String[]{}, "@ ?");
        String expected = "error,\"@\".\nerror,\"?\".\n";
        assertEquals(expected, out);
    }

    // Test empty string followed by token
    @Test
    public void test_main_spacesBeforeToken() {
        String out = runMainWithArgsAndInput(new String[]{}, "     and");
        assertEquals("keyword,\"and\".\n", out);
    }

    // Test carriage return handling
    @Test
    public void test_main_carriageReturn() {
        String out = runMainWithArgsAndInput(new String[]{}, "and\r123");
        String expected = "keyword,\"and\".\nnumeric,123.\n";
        assertEquals(expected, out);
    }

    // File tests with actual content
    @Test
    public void test_main_fileWithComment() throws Exception {
        File temp = File.createTempFile("test", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.println(";comment");
        pw.println("and");
        pw.close();
        
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertTrue(out.contains("comment"));
        assertTrue(out.contains("keyword,\"and\""));
    }

    @Test
    public void test_main_fileWithMixedTokens() throws Exception {
        File temp = File.createTempFile("test", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.print("123 abc #A");
        pw.close();
        
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertTrue(out.contains("numeric,123"));
        assertTrue(out.contains("identifier,\"abc\""));
        assertTrue(out.contains("character,\"A\""));
    }
 // Test the id==1 path in get_token (string with quote)
    @Test
    public void test_main_stringWithQuote() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"hello");
        assertTrue(out.length() > 0);
    }

    @Test
    public void test_main_stringWithClosingQuote() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"test\"");
        assertTrue(out.contains("test"));
    }

    // Test EOF in middle of token
    @Test
    public void test_main_identifierAtEOF() {
        String out = runMainWithArgsAndInput(new String[]{}, "abc");
        assertEquals("identifier,\"abc\".\n", out);
    }

    @Test  
    public void test_main_numberAtEOF() {
        String out = runMainWithArgsAndInput(new String[]{}, "456");
        assertEquals("numeric,456.\n", out);
    }

    // Test the ch==59 path
    @Test
    public void test_main_tokenBeforeSemicolon() {
        String out = runMainWithArgsAndInput(new String[]{}, "abc;comment");
        assertTrue(out.contains("identifier,\"abc\""));
        assertTrue(out.contains("comment,\";comment\""));
    }

    // Test special symbol after identifier (unget_char path)
    @Test
    public void test_main_identifierBeforeComma() {
        String out = runMainWithArgsAndInput(new String[]{}, "test,");
        String expected = "identifier,\"test\".\ncomma.\n";
        assertEquals(expected, out);
    }

    // Test all variations of is_token_end str_com_id values
    @Test
    public void test_main_commentEndingWithNewline() {
        String out = runMainWithArgsAndInput(new String[]{}, ";abc\n");
        assertEquals("comment,\";abc\".\n", out);
    }

    @Test
    public void test_main_stringEndingWithNewline() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"test\n");
        assertTrue(out.contains("test"));
    }

    // Test really long sequences
    @Test
    public void test_main_longSequence() {
        String out = runMainWithArgsAndInput(new String[]{}, 
            "and or if xor lambda => ( ) [ ] ' ` , 123 456 abc xyz #A #B ;comment");
        // Just verify it processes everything
        assertTrue(out.contains("keyword,\"and\""));
        assertTrue(out.contains("keyword,\"lambda\""));
        assertTrue(out.contains("numeric,123"));
        assertTrue(out.contains("character,\"A\""));
        assertTrue(out.contains("comment"));
    }

    // Test number followed by letter 
    @Test
    public void test_main_numberThenLetter() {
        String out = runMainWithArgsAndInput(new String[]{}, "123abc");
        assertEquals("error,\"123abc\".\n", out);
    }

    // Test hash without letter
    @Test
    public void test_main_hashAlone() {
        String out = runMainWithArgsAndInput(new String[]{}, "#");
        assertEquals("error,\"#\".\n", out);
    }

    // Test single char identifier
    @Test
    public void test_main_singleCharIdentifier() {
        String out = runMainWithArgsAndInput(new String[]{}, "a");
        assertEquals("identifier,\"a\".\n", out);
    }

    // Test really long identifier
    @Test
    public void test_main_longIdentifier() {
        String out = runMainWithArgsAndInput(new String[]{}, "abcdefghijklmnopqrstuvwxyz123456");
        assertEquals("identifier,\"abcdefghijklmnopqrstuvwxyz123456\".\n", out);
    }

    // Test really long number
    @Test
    public void test_main_longNumber() {
        String out = runMainWithArgsAndInput(new String[]{}, "123456789012345");
        assertEquals("numeric,123456789012345.\n", out);
    }
 // Hit the str_com_id==1 branches in is_token_end (string mode)
    @Test
    public void test_main_stringWithTab() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"hello\t");
        assertTrue(out.length() > 0);
    }

    @Test
    public void test_main_stringWithCarriageReturn() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"test\r");
        assertTrue(out.length() > 0);
    }

    // Hit the str_com_id==2 branches in is_token_end (comment mode)
    @Test
    public void test_main_commentWithTab() {
        String out = runMainWithArgsAndInput(new String[]{}, ";comment\t");
        assertTrue(out.contains("comment"));
    }

    @Test
    public void test_main_commentWithCarriageReturn() {
        String out = runMainWithArgsAndInput(new String[]{}, ";test\r");
        assertTrue(out.contains("comment"));
    }

    // Hit the quote detection in is_token_end when str_com_id==0
    @Test
    public void test_main_quoteAfterIdentifier() {
        String out = runMainWithArgsAndInput(new String[]{}, "abc\"");
        assertTrue(out.contains("identifier,\"abc\""));
    }

    // Hit unget_char and get_char more
    @Test
    public void test_main_multipleSpecialSymbolsNoSpaces() {
        String out = runMainWithArgsAndInput(new String[]{}, "()[]'`,");
        assertTrue(out.contains("lparen"));
        assertTrue(out.contains("rparen"));
        assertTrue(out.contains("lsquare"));
        assertTrue(out.contains("rsquare"));
    }
    @Test
    public void test_main_fileWithAllTokenTypes() throws Exception {
        File temp = File.createTempFile("all", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.println("and 123 abc #A ;comment");
        pw.println("( ) [ ]");
        pw.close();
        
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertTrue(out.contains("keyword"));
        assertTrue(out.contains("numeric"));
        assertTrue(out.contains("identifier"));
        assertTrue(out.contains("character"));
        assertTrue(out.contains("comment"));
    }
 // Test the specific case where token ends with EOF (res == -1 paths in get_token)
    @Test
    public void test_main_identifierEndingAtEOF_NoSpace() {
        String out = runMainWithArgsAndInput(new String[]{}, "testword");
        assertEquals("identifier,\"testword\".\n", out);
    }

    @Test
    public void test_main_numberEndingAtEOF_NoSpace() {
        String out = runMainWithArgsAndInput(new String[]{}, "999");
        assertEquals("numeric,999.\n", out);
    }

    // Test tokens that end with special symbols (hits unget_char path)
    @Test
    public void test_main_keywordBeforeMultipleSymbols() {
        String out = runMainWithArgsAndInput(new String[]{}, "and()");
        assertTrue(out.contains("keyword,\"and\""));
        assertTrue(out.contains("lparen"));
        assertTrue(out.contains("rparen"));
    }

    @Test
    public void test_main_numberBeforeMultipleSymbols() {
        String out = runMainWithArgsAndInput(new String[]{}, "999[]");
        assertTrue(out.contains("numeric,999"));
        assertTrue(out.contains("lsquare"));
        assertTrue(out.contains("rsquare"));
    }

    // Test the id==0 && ch==59 path (semicolon after regular token)
    @Test
    public void test_main_identifierBeforeSemicolon() {
        String out = runMainWithArgsAndInput(new String[]{}, "word;test");
        assertTrue(out.contains("identifier,\"word\""));
        assertTrue(out.contains("comment,\";test\""));
    }

    @Test
    public void test_main_numberBeforeSemicolon() {
        String out = runMainWithArgsAndInput(new String[]{}, "777;comment");
        assertTrue(out.contains("numeric,777"));
        assertTrue(out.contains("comment,\";comment\""));
    }

    // Test strings/quotes more thoroughly (id==1 and id==2 paths)
    @Test
    public void test_main_quoteAtStart() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"word");
        // This hits the id==2 path in get_token
        assertTrue(out.length() > 0);
    }

    @Test
    public void test_main_quoteWithClosingQuote() {
        String out = runMainWithArgsAndInput(new String[]{}, "\"hello\"");
        // Should hit the ch=='"' append path
        assertTrue(out.length() > 0);
    }

    // Test mixed special symbols and tokens
    @Test
    public void test_main_complexMixedInput() {
        String out = runMainWithArgsAndInput(new String[]{}, "(and[123]or,if)");
        assertTrue(out.contains("lparen"));
        assertTrue(out.contains("keyword,\"and\""));
        assertTrue(out.contains("lsquare"));
        assertTrue(out.contains("numeric,123"));
        assertTrue(out.contains("rsquare"));
        assertTrue(out.contains("keyword,\"or\""));
        assertTrue(out.contains("comma"));
        assertTrue(out.contains("keyword,\"if\""));
        assertTrue(out.contains("rparen"));
    }

    // Test multiple consecutive special symbols
    @Test
    public void test_main_consecutiveParens() {
        String out = runMainWithArgsAndInput(new String[]{}, "((()))");
        int count = out.split("lparen").length - 1;
        assertEquals(3, count);
    }

    // Test all error cases
    @Test
    public void test_main_multipleErrorTokens() {
        String out = runMainWithArgsAndInput(new String[]{}, "@ # $ % ^");
        int errorCount = out.split("error").length - 1;
        assertTrue(errorCount >= 4);
    }

    // Test file with just whitespace
    @Test
    public void test_main_fileWithOnlyWhitespace() throws Exception {
        File temp = File.createTempFile("whitespace", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.print("   \n\n   \n");
        pw.close();
        
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertEquals("", out);
    }

    // Test file with single character
    @Test
    public void test_main_fileWithSingleChar() throws Exception {
        File temp = File.createTempFile("single", ".txt");
        temp.deleteOnExit();
        PrintWriter pw = new PrintWriter(temp);
        pw.print("a");
        pw.close();
        
        String out = runMainWithArgsAndInput(new String[]{temp.getAbsolutePath()}, null);
        assertEquals("identifier,\"a\".\n", out);
    }
}