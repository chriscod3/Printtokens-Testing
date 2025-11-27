import static org.junit.Assert.*;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.*;


public class NonMainMethodsTests {


    //  is_spec_symbol tests

    @Test
    public void test_isSpecSymbol_lparen_true() {
        assertTrue(Printtokens.is_spec_symbol('('));
    }

    @Test
    public void test_isSpecSymbol_rparen_true() {
        assertTrue(Printtokens.is_spec_symbol(')'));
    }

    @Test
    public void test_isSpecSymbol_lsquare_true() {
        assertTrue(Printtokens.is_spec_symbol('['));
    }

    @Test
    public void test_isSpecSymbol_rsquare_true() {
        assertTrue(Printtokens.is_spec_symbol(']'));
    }

    @Test
    public void test_isSpecSymbol_slash_true() {
        assertTrue(Printtokens.is_spec_symbol('/'));
    }

    @Test
    public void test_isSpecSymbol_backquote_true() {
        assertTrue(Printtokens.is_spec_symbol('`'));
    }

    @Test
    public void test_isSpecSymbol_comma_true() {
        assertTrue(Printtokens.is_spec_symbol(','));
    }

    @Test
    public void test_isSpecSymbol_space_false() {
        assertFalse(Printtokens.is_spec_symbol(' '));
    }

    // Helper print_spec_symbol output 
   
    private String capturePrintSpecSymbolOutput(String s) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            Printtokens.print_spec_symbol(s);
        } finally {
            System.setOut(originalOut);
        }
        return out.toString();
    }

    //  print_spec_symbol tests 
    @Test
    public void test_printSpecSymbol_lparen() {
        String out = capturePrintSpecSymbolOutput("(");
        assertEquals("lparen.\n", out);
    }

    @Test
    public void test_printSpecSymbol_rparen() {
        String out = capturePrintSpecSymbolOutput(")");
        assertEquals("rparen.\n", out);
    }

    @Test
    public void test_printSpecSymbol_lsquare() {
        String out = capturePrintSpecSymbolOutput("[");
        assertEquals("lsquare.\n", out);
    }

    @Test
    public void test_printSpecSymbol_rsquare() {
        String out = capturePrintSpecSymbolOutput("]");
        assertEquals("rsquare.\n", out);
    }

    @Test
    public void test_printSpecSymbol_quote() {
        String out = capturePrintSpecSymbolOutput("'");
        assertEquals("quote.\n", out);
    }

    @Test
    public void test_printSpecSymbol_backquote() {
        
        String out = capturePrintSpecSymbolOutput("`");
        assertEquals("bquote.\n", out);
    }

    @Test
    public void test_printSpecSymbol_comma() {
        String out = capturePrintSpecSymbolOutput(",");
        assertEquals("comma.\n", out);
    }

    @Test
    public void test_printSpecSymbol_semicolon_empty() {
        String out = capturePrintSpecSymbolOutput(";");
        assertEquals("", out);
    }
    // is_identifier tests 

    @Test
    public void test_isIdentifier_123abc_false() {
        assertFalse(Printtokens.is_identifier("123abc"));
    }

    @Test
    public void test_isIdentifier_a1dash_false() {
        assertFalse(Printtokens.is_identifier("a1-"));
    }

    @Test
    public void test_isIdentifier_adash_false() {
        assertFalse(Printtokens.is_identifier("a-"));
    }

    @Test
    public void test_isIdentifier_ab1_true() {
        assertTrue(Printtokens.is_identifier("ab1"));
    }
    // is_str_constant tests 

    @Test
    public void test_isStrConstant_123abc_false() {
        assertFalse(Printtokens.is_str_constant("123abc"));
    }

    @Test
    public void test_isStrConstant_abc_true() {
        assertTrue(Printtokens.is_str_constant("abc"));
    }

    @Test
    public void test_isStrConstant_ab1dash_false() {
        assertFalse(Printtokens.is_str_constant("ab1-"));
    }

    @Test
    public void test_isStrConstant_aDash_false() {
        assertFalse(Printtokens.is_str_constant("a-"));
    }
    
    //  is_num_constant tests

    @Test
    public void test_isNumConstant_abc_false() {
        assertFalse(Printtokens.is_num_constant("abc"));
    }

    @Test
    public void test_isNumConstant_12a_false() {
        assertFalse(Printtokens.is_num_constant("12a"));
    }

    @Test
    public void test_isNumConstant_123_true() {
        assertTrue(Printtokens.is_num_constant("123"));
    }

    @Test
    public void test_isNumConstant_1a_false() {
        assertFalse(Printtokens.is_num_constant("1a"));
    }
    // is_char_constant tests

    @Test
    public void test_isCharConstant_hashA_true() {
        assertTrue(Printtokens.is_char_constant("#A"));
    }

    @Test
    public void test_isCharConstant_12_false() {
        assertFalse(Printtokens.is_char_constant("12"));
    }

    @Test
    public void test_isCharConstant_hashAB_false() {
        assertFalse(Printtokens.is_char_constant("#AB"));
    }

    // is_keyword tests 
    @Test
    public void test_isKeyword_and_true() {
        assertTrue(Printtokens.is_keyword("and"));
    }

    @Test
    public void test_isKeyword_begin_false() {
        assertFalse(Printtokens.is_keyword("begin"));
    }

    // is_comment tests

    @Test
    public void test_isComment_semicolon_true() {
        assertTrue(Printtokens.is_comment(";"));
    }

    @Test
    public void test_isComment_a_false() {
        assertFalse(Printtokens.is_comment("a"));
    }
    
    // Helper to get output from print_token
    
    private String capturePrintTokenOutput(String tok) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            Printtokens pt = new Printtokens();
            pt.print_token(tok);
        } finally {
            System.setOut(originalOut);
        }
        return out.toString();
    }
   
    // print_token tests 
    @Test
    public void test_printToken_error_invalid_token() {
        String out = capturePrintTokenOutput("invalid_token");
        assertEquals("error,\"invalid_token\".\n", out);
    }

    @Test
    public void test_printToken_keyword_and() {
        String out = capturePrintTokenOutput("and");
        assertEquals("keyword,\"and\".\n", out);
    }

    @Test
    public void test_printToken_specSymbol_lparen() {
        String out = capturePrintTokenOutput("(");
        assertEquals("lparen.\n", out);
    }

    @Test
    public void test_printToken_identifier_abc() {
        String out = capturePrintTokenOutput("abc");
        assertEquals("identifier,\"abc\".\n", out);
    }

    @Test
    public void test_printToken_numConstant_123() {
        String out = capturePrintTokenOutput("123");
        assertEquals("numeric,123.\n", out);
    }

    @Test
    public void test_printToken_charConstant_hashA() {
        String out = capturePrintTokenOutput("#A");
        assertEquals("character,\"A\".\n", out);
    }

    @Test
    public void test_printToken_comment_semicolon() {
        String out = capturePrintTokenOutput(";");
        assertEquals("comment,\";\".\n", out);
    }

    // token_type tests
    
    @Test
    public void test_tokenType_lparen_specSymbol() {
        assertEquals(Printtokens.spec_symbol, Printtokens.token_type("("));
    }

    @Test
    public void test_tokenType_at_error() {
        assertEquals(Printtokens.error, Printtokens.token_type("@"));
    }

    @Test
    public void test_tokenType_rparen_specSymbol() {
        assertEquals(Printtokens.spec_symbol, Printtokens.token_type(")"));
    }

    @Test
    public void test_tokenType_question_error() {
        assertEquals(Printtokens.error, Printtokens.token_type("?"));
    }

    @Test
    public void test_tokenType_abc_identifier() {
        assertEquals(Printtokens.identifier, Printtokens.token_type("abc"));
    }

    @Test
    public void test_tokenType_12a_error() {
        assertEquals(Printtokens.error, Printtokens.token_type("12a"));
    }

    @Test
    public void test_tokenType_123_numConstant() {
        assertEquals(Printtokens.num_constant, Printtokens.token_type("123"));
    }

    @Test
    public void test_tokenType_123a_error() {
        assertEquals(Printtokens.error, Printtokens.token_type("123a"));
    }


    @Test
    public void test_tokenType_hi_identifier() {
        assertEquals(Printtokens.identifier, Printtokens.token_type("hi"));
    }

    @Test
    public void test_tokenType_gi2_identifier() {
        assertEquals(Printtokens.identifier, Printtokens.token_type("gi2"));
    }

    @Test
    public void test_tokenType_hashA_charConst() {
        assertEquals(Printtokens.char_constant, Printtokens.token_type("#A"));
    }

    @Test
    public void test_tokenType_hashA4_error() {
        assertEquals(Printtokens.error, Printtokens.token_type("#A4"));
    }

    @Test
    public void test_tokenType_semicolon_comment() {
        assertEquals(Printtokens.comment, Printtokens.token_type(";"));
    }

    @Test
    public void test_tokenType_space_error() {
        assertEquals(Printtokens.error, Printtokens.token_type(" "));
    }
    // is_token_end tests

    @Test
    public void test_isTokenEnd_id0_eof_true() {
        assertTrue(Printtokens.is_token_end(0, -1));
    }

    @Test
    public void test_isTokenEnd_id0_quote_true() {
        assertTrue(Printtokens.is_token_end(0, (int) '"'));
    }

    @Test
    public void test_isTokenEnd_id1_A_false() {
        assertFalse(Printtokens.is_token_end(1, (int) 'A'));
    }

    @Test
    public void test_isTokenEnd_id2_newline_true() {
        assertTrue(Printtokens.is_token_end(2, (int) '\n'));
    }

    @Test
    public void test_isTokenEnd_id2_a_false() {
        assertFalse(Printtokens.is_token_end(2, (int) 'a'));
    }

    @Test
    public void test_isTokenEnd_id0_space_true() {
        assertTrue(Printtokens.is_token_end(0, (int) ' '));
    }

    @Test
    public void test_isTokenEnd_id0_a_false() {
        assertFalse(Printtokens.is_token_end(0, (int) 'a'));
    }
    
    // Helper call get_token
    private String getTokenFromString(String input) {
        Printtokens pt = new Printtokens();
        BufferedReader br = new BufferedReader(new StringReader(input));
        return pt.get_token(br);
    }
    
    // get_token tests 
    @Test
    public void test_getToken_eof_null() {
        assertNull(getTokenFromString(""));
    }

    @Test
    public void test_getToken_lparen() {
        assertEquals("(", getTokenFromString("("));
    }

    @Test
    public void test_getToken_keyword_and() {
        assertEquals("and", getTokenFromString("and"));
    }

    @Test
    public void test_getToken_string_hello() {
        assertEquals("\"hello\"", getTokenFromString("\"hello\""));
    }

    @Test
    public void test_getToken_comment() {
        assertEquals(";this is a comment", getTokenFromString(";this is a comment"));
    }

    @Test
    public void test_getToken_identifier_with_digits() {
        assertEquals("abc123", getTokenFromString("abc123 "));
    }

    @Test
    public void test_getToken_charConstant_hashA() {
        assertEquals("#A", getTokenFromString("#A "));
    }

    @Test
    public void test_getToken_num_like_123a() {
        assertEquals("123a", getTokenFromString("123a "));
    }
    
    @Test
    public void test_openCharacterStream_null_usesStdin() {
        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_character_stream(null);
        assertNotNull(br);
    }
    // open_character_stream test
    
    @Test
    public void test_openCharacterStream_validFile_opensFile() throws Exception {
        
    	// create a temp file
        File temp = File.createTempFile("testfile", ".txt");
        PrintWriter pw = new PrintWriter(temp);
        pw.println("abc");
        pw.close();

        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_character_stream(temp.getAbsolutePath());

        assertNotNull(br);
        br.close();
        temp.deleteOnExit(); //clean the file
    }
    
    // open_token_stream tests
    
    @Test
    public void test_openTokenStream_emptyString_notNull() {
        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_token_stream("");
        assertNotNull(br);
    }
    
    @Test
    public void test_openTokenStream_validFile_readsContent() throws Exception {
        
    	// Create a temp file
        File temp = File.createTempFile("tokens", ".txt");
        PrintWriter pw = new PrintWriter(temp);
        pw.println("hello");
        pw.close();

        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_token_stream(temp.getAbsolutePath());

        String line = br.readLine();
        br.close();

        assertEquals("hello", line);
    }
    
    	// unget_char test
    @Test
    public void test_ungetChar() {
    	
        Printtokens pt = new Printtokens();
        BufferedReader br = new BufferedReader(new StringReader("abc"));
     // read 'a'
        pt.get_char(br); 
        char result = pt.unget_char('a', br);
        assertEquals(0, result);
    }
    
    	// get_char test
    @Test
    public void test_getChar_readsFirstCharacter() throws Exception {
        Printtokens pt = new Printtokens();

        BufferedReader br = new BufferedReader(new StringReader("abc"));

        int ch = pt.get_char(br);

        assertEquals('a', ch);
    }
    // test open_character_stream
    @Test
    public void test_openCharacterStream_null() {
        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_character_stream(null);
        assertNotNull(br);
    }
    
    @Test
    public void test_openCharacterStream_validFile() throws Exception {
    	
        //  temp file
        File tempFile = File.createTempFile("test", ".txt");
        tempFile.deleteOnExit();

        PrintWriter writer = new PrintWriter(tempFile);
        writer.println("abc");
        writer.close();

        Printtokens pt = new Printtokens();
        BufferedReader br = pt.open_character_stream(tempFile.getAbsolutePath());

        assertNotNull(br);

        String line = br.readLine();
        assertEquals("abc", line);
    }

}
