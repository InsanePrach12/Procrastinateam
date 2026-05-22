
import java.util.*;

/**
 * Lexer for the Bangla programming language.
 * Tokenizes Bangla Unicode source code into a list of Tokens.
 *
 * Bangla Keywords:
 *   পূর্ণসংখ্যা  -> int type
 *   দশমিক        -> float type
 *   যদি          -> if
 *   নাহলে        -> else
 *   যতক্ষণ       -> while
 *   প্রতিটি      -> for
 *   ফেরত         -> return
 *   সত্য         -> true
 *   মিথ্যা       -> false
 *   লেখো         -> print
 *   পড়ো          -> input
 *   রেঞ্জ        -> range
 *   মধ্যে        -> in
 */
public class Lexer {
    private final String source;
    private int pos;
    private int line;
    private int column;
    private final List<String> errors;

    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();

    static {
        KEYWORDS.put("পূর্ণসংখ্যা", TokenType.KEYWORD_INT);
        KEYWORDS.put("দশমিক",        TokenType.KEYWORD_FLOAT);
        KEYWORDS.put("যদি",          TokenType.KEYWORD_IF);
        KEYWORDS.put("নাহলে",        TokenType.KEYWORD_ELSE);
        KEYWORDS.put("যতক্ষণ",       TokenType.KEYWORD_WHILE);
        KEYWORDS.put("প্রতিটি",      TokenType.KEYWORD_FOR);
        KEYWORDS.put("ফেরত",         TokenType.KEYWORD_RETURN);
        KEYWORDS.put("সত্য",         TokenType.KEYWORD_TRUE);
        KEYWORDS.put("মিথ্যা",       TokenType.KEYWORD_FALSE);
        KEYWORDS.put("লেখো",         TokenType.KEYWORD_PRINT);
        KEYWORDS.put("পড়ো",          TokenType.KEYWORD_INPUT);
        KEYWORDS.put("রেঞ্জ",        TokenType.KEYWORD_RANGE);
        KEYWORDS.put("মধ্যে",        TokenType.KEYWORD_IN);
    }

    public Lexer(String source) {
        this.source = source;
        this.pos = 0;
        this.line = 1;
        this.column = 1;
        this.errors = new ArrayList<>();
    }

    public List<String> getErrors() {
        return errors;
    }

    private char current() {
        if (pos >= source.length()) return '\0';
        return source.charAt(pos);
    }

    private char peek(int offset) {
        int idx = pos + offset;
        if (idx >= source.length()) return '\0';
        return source.charAt(idx);
    }

    private char advance() {
        char c = source.charAt(pos++);
        if (c == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return c;
    }

    private boolean isBanglaLetter(char c) {
        // Unicode range for Bangla script: U+0980–U+09FF
        return (c >= '\u0980' && c <= '\u09FF');
    }

    private boolean isBanglaDigit(char c) {
        // Bangla digits: ০১২৩৪৫৬৭৮৯ (U+09E6–U+09EF)
        return (c >= '\u09E6' && c <= '\u09EF');
    }

    private boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isDigit(char c) {
        return isAsciiDigit(c) || isBanglaDigit(c);
    }

    private boolean isLetterOrDigit(char c) {
        return isBanglaLetter(c) || isAsciiLetter(c) || isDigit(c) || c == '_';
    }

    private boolean isAsciiLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private int banglaDigitToInt(char c) {
        if (isBanglaDigit(c)) return c - '\u09E6';
        return c - '0';
    }

    private String normalizeBanglaNumber(String raw) {
        StringBuilder sb = new StringBuilder();
        for (char c : raw.toCharArray()) {
            if (isBanglaDigit(c)) {
                sb.append((char)('0' + banglaDigitToInt(c)));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void skipWhitespace() {
        while (pos < source.length() && (current() == ' ' || current() == '\t' || current() == '\r' || current() == '\n')) {
            advance();
        }
    }

    private void skipLineComment() {
        // Comment starts with # or //
        while (pos < source.length() && current() != '\n') {
            advance();
        }
    }

    private Token readNumber(int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        boolean isFloat = false;

        while (pos < source.length() && (isDigit(current()))) {
            sb.append(advance());
        }

        if (pos < source.length() && current() == '.' && isDigit(peek(1))) {
            isFloat = true;
            sb.append(advance()); // consume '.'
            while (pos < source.length() && isDigit(current())) {
                sb.append(advance());
            }
        }

        String normalized = normalizeBanglaNumber(sb.toString());
        TokenType type = isFloat ? TokenType.FLOAT_LITERAL : TokenType.INTEGER_LITERAL;
        return new Token(type, normalized, startLine, startCol);
    }

    private Token readIdentifierOrKeyword(int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && isLetterOrDigit(current())) {
            sb.append(advance());
        }
        String word = sb.toString();
        TokenType type = KEYWORDS.getOrDefault(word, TokenType.IDENTIFIER);
        return new Token(type, word, startLine, startCol);
    }

    private Token readString(int startLine, int startCol) {
        char quote = advance(); // consume opening quote
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && current() != quote) {
            if (current() == '\\') {
                advance();
                char esc = advance();
                switch (esc) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case '\\': sb.append('\\'); break;
                    case '"': sb.append('"'); break;
                    case '\'': sb.append('\''); break;
                    default: sb.append('\\'); sb.append(esc);
                }
            } else {
                sb.append(advance());
            }
        }
        if (pos < source.length()) advance(); // consume closing quote
        else errors.add("Line " + startLine + ": Unterminated string literal");
        return new Token(TokenType.STRING_LITERAL, sb.toString(), startLine, startCol);
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < source.length()) {
            skipWhitespace();
            if (pos >= source.length()) break;

            int startLine = line;
            int startCol = column;
            char c = current();

            // Comments
            if (c == '#') {
                skipLineComment();
                continue;
            }
            if (c == '/' && peek(1) == '/') {
                skipLineComment();
                continue;
            }

            // String literals
            if (c == '"' || c == '\'') {
                tokens.add(readString(startLine, startCol));
                continue;
            }

            // Numbers (Bangla or ASCII)
            if (isDigit(c)) {
                tokens.add(readNumber(startLine, startCol));
                continue;
            }

            // Identifiers and keywords
            if (isBanglaLetter(c) || isAsciiLetter(c) || c == '_') {
                tokens.add(readIdentifierOrKeyword(startLine, startCol));
                continue;
            }

            // Operators and delimiters
            advance();
            switch (c) {
                case '+': tokens.add(new Token(TokenType.PLUS, "+", startLine, startCol)); break;
                case '-': tokens.add(new Token(TokenType.MINUS, "-", startLine, startCol)); break;
                case '*': tokens.add(new Token(TokenType.MULTIPLY, "*", startLine, startCol)); break;
                case '/': tokens.add(new Token(TokenType.DIVIDE, "/", startLine, startCol)); break;
                case '%': tokens.add(new Token(TokenType.MODULO, "%", startLine, startCol)); break;
                case '^': tokens.add(new Token(TokenType.POWER, "^", startLine, startCol)); break;
                case '(': tokens.add(new Token(TokenType.LPAREN, "(", startLine, startCol)); break;
                case ')': tokens.add(new Token(TokenType.RPAREN, ")", startLine, startCol)); break;
                case '{': tokens.add(new Token(TokenType.LBRACE, "{", startLine, startCol)); break;
                case '}': tokens.add(new Token(TokenType.RBRACE, "}", startLine, startCol)); break;
                case '[': tokens.add(new Token(TokenType.LBRACKET, "[", startLine, startCol)); break;
                case ']': tokens.add(new Token(TokenType.RBRACKET, "]", startLine, startCol)); break;
                case ';': tokens.add(new Token(TokenType.SEMICOLON, ";", startLine, startCol)); break;
                case ':': tokens.add(new Token(TokenType.COLON, ":", startLine, startCol)); break;
                case ',': tokens.add(new Token(TokenType.COMMA, ",", startLine, startCol)); break;
                case '.': tokens.add(new Token(TokenType.DOT, ".", startLine, startCol)); break;
                case '=':
                    if (current() == '=') { advance(); tokens.add(new Token(TokenType.EQUAL, "==", startLine, startCol)); }
                    else tokens.add(new Token(TokenType.ASSIGN, "=", startLine, startCol));
                    break;
                case '!':
                    if (current() == '=') { advance(); tokens.add(new Token(TokenType.NOT_EQUAL, "!=", startLine, startCol)); }
                    else tokens.add(new Token(TokenType.NOT, "!", startLine, startCol));
                    break;
                case '<':
                    if (current() == '=') { advance(); tokens.add(new Token(TokenType.LESS_EQUAL, "<=", startLine, startCol)); }
                    else tokens.add(new Token(TokenType.LESS_THAN, "<", startLine, startCol));
                    break;
                case '>':
                    if (current() == '=') { advance(); tokens.add(new Token(TokenType.GREATER_EQUAL, ">=", startLine, startCol)); }
                    else tokens.add(new Token(TokenType.GREATER_THAN, ">", startLine, startCol));
                    break;
                case '&':
                    if (current() == '&') { advance(); tokens.add(new Token(TokenType.AND, "&&", startLine, startCol)); }
                    else { errors.add("Line " + startLine + ": Unexpected character '&'"); }
                    break;
                case '|':
                    if (current() == '|') { advance(); tokens.add(new Token(TokenType.OR, "||", startLine, startCol)); }
                    else { errors.add("Line " + startLine + ": Unexpected character '|'"); }
                    break;
                default:
                    errors.add("Line " + startLine + ": Unknown character '" + c + "' (U+" + String.format("%04X", (int) c) + ")");
                    tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(c), startLine, startCol));
            }
        }

        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }
}
