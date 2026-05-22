
public enum TokenType {
    // Literals
    INTEGER_LITERAL,
    FLOAT_LITERAL,
    STRING_LITERAL,
    BOOLEAN_LITERAL,

    // Identifiers
    IDENTIFIER,

    // Keywords (Bangla)
    // পূর্ণসংখ্যা = integer type
    // দশমিক     = float type
    // যদি       = if
    // নাহলে     = else
    // যতক্ষণ   = while
    // প্রতিটি  = for
    // ফেরত     = return
    // সত্য      = true
    // মিথ্যা   = false
    // লেখো     = print
    // পড়ো      = input
    KEYWORD_INT,
    KEYWORD_FLOAT,
    KEYWORD_IF,
    KEYWORD_ELSE,
    KEYWORD_WHILE,
    KEYWORD_FOR,
    KEYWORD_RETURN,
    KEYWORD_TRUE,
    KEYWORD_FALSE,
    KEYWORD_PRINT,
    KEYWORD_INPUT,
    KEYWORD_IN,
    KEYWORD_RANGE,

    // Operators
    PLUS,           // +
    MINUS,          // -
    MULTIPLY,       // *
    DIVIDE,         // /
    MODULO,         // %
    POWER,          // ^

    // Assignment
    ASSIGN,         // =

    // Comparison
    EQUAL,          // ==
    NOT_EQUAL,      // !=
    LESS_THAN,      // <
    GREATER_THAN,   // >
    LESS_EQUAL,     // <=
    GREATER_EQUAL,  // >=

    // Logical
    AND,            // &&
    OR,             // ||
    NOT,            // !

    // Delimiters
    LPAREN,         // (
    RPAREN,         // )
    LBRACE,         // {
    RBRACE,         // }
    LBRACKET,       // [
    RBRACKET,       // ]
    SEMICOLON,      // ;
    COLON,          // :
    COMMA,          // ,
    DOT,            // .

    // Special
    EOF,
    NEWLINE,
    UNKNOWN
}
