import java.io.IOException;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.*;

public class Main {
    public static void printTokenInformation(Token t) {
        var rulenames = SysYLexer.ruleNames;
        String rule = rulenames[t.getType() - 1];
        String val = t.getText();
        if (rule == "INTEGER_CONST") {
            int num;
            if (val.length() >= 2 && val.toLowerCase().startsWith("0x")) {
                num = Integer.parseInt(val.substring(2), 16);
            } else if (val.startsWith("0")) {
                num = Integer.parseInt(val, 8);
            } else {
                num = Integer.parseInt(val);
            }
            System.err.println(rule + ' ' + num + " at Line " + t.getLine() + '.');
        } else {
            System.err.println(rule + ' ' + val + " at Line " + t.getLine() + '.');
        }
    }

    public static void main(String[] args) throws IOException, RecognitionException {
        if (args.length < 1) {
            System.err.println("missing filename");
            return;
        }
        CharStream input = CharStreams.fromFileName(args[0]);
        SysYLexer lexer = new SysYLexer(input);
        LexerErrorListener myErrorListener = new LexerErrorListener();

        lexer.removeErrorListeners();
        lexer.addErrorListener(myErrorListener);

        var Tokens = lexer.getAllTokens();
        if (myErrorListener.hasError()) {
            myErrorListener.printLexerErrorInformation();
        } else {
            for (var token : Tokens) {
                printTokenInformation(token);
            }
        }
    }
}