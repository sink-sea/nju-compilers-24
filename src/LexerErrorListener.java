import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Recognizer;

public class LexerErrorListener extends BaseErrorListener {
    private boolean hasError = false;
    private List<String> errorMsgs = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
        hasError = true;
        errorMsgs.add("Error type A at Line " + line + ": " + msg);
    }

    public void printLexerErrorInformation() {
        for (String msg : errorMsgs) {
            System.err.println(msg);
        }
    }

    public boolean hasError() {
        return hasError;
    }
}
