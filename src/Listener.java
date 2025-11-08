import org.antlr.v4.runtime.Token;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Listener extends SysYParserBaseListener {
    SysYParser parser;

    StringBuffer Tabs = new StringBuffer();

    Set<String> funcNames = new HashSet<>();

    public class RainbowColors {
        static final String[] rainbowColors = { ConsoleColors.RED_BRIGHT, ConsoleColors.GREEN_BRIGHT,
                ConsoleColors.YELLOW_BRIGHT, ConsoleColors.BLUE_BRIGHT, ConsoleColors.PURPLE_BRIGHT,
                ConsoleColors.CYAN_BRIGHT };
        static int rainbowIdx = 0;

        public static String getColor() {
            return rainbowColors[rainbowIdx];
        }

        public static void increase() {
            rainbowIdx = (rainbowIdx + 1) % rainbowColors.length;
        }

        public static void decrease() {
            rainbowIdx = (rainbowIdx - 1 + rainbowColors.length) % rainbowColors.length;
        }
    }

    boolean isInDecl = false, isAfterPCond = false, isAfterElse = false;
    int InStmt = 0;

    String HighLight(Token token) {
        // keywords -> bright cyan
        List<Integer> Keywords = new ArrayList<Integer>(
                Arrays.asList(SysYParser.CONST, SysYParser.INT, SysYParser.VOID, SysYParser.IF,
                        SysYParser.ELSE, SysYParser.WHILE, SysYParser.BREAK, SysYParser.CONTINUE, SysYParser.RETURN));
        // operators -> bright red
        List<Integer> Ops = new ArrayList<>(Arrays.asList(SysYParser.PLUS, SysYParser.MINUS, SysYParser.MUL,
                SysYParser.DIV, SysYParser.MOD, SysYParser.ASSIGN, SysYParser.EQ, SysYParser.NEQ, SysYParser.LT,
                SysYParser.GT, SysYParser.GE, SysYParser.LE, SysYParser.NOT, SysYParser.AND, SysYParser.OR,
                SysYParser.COMMA, SysYParser.SEMICOLON));
        // rainbow brakets
        List<Integer> Brackets = new ArrayList<>(Arrays.asList(SysYParser.L_PAREN, SysYParser.R_PAREN,
                SysYParser.L_BRACKT, SysYParser.R_BRACKT, SysYParser.L_BRACE, SysYParser.R_BRACE));

        String color = ConsoleColors.RESET;
        String underlined = isInDecl ? ConsoleColors.UNDERLINED : ConsoleColors.RESET_UNDERLINED;
        String text = token != null ? token.getText() : " ";
        Integer type = token != null ? token.getType() : 0;

        if (Keywords.contains(type)) {
            color = ConsoleColors.CYAN_BRIGHT;
        } else if (Ops.contains(type)) {
            color = ConsoleColors.RED_BRIGHT;
        } else if (Brackets.contains(type)) {
            color = RainbowColors.getColor();
        } else if (type == 0) {
            color = ConsoleColors.RESET; // space
        } else if (type == SysYParser.INTEGER_CONST) {
            color = ConsoleColors.PURPLE; // number
        } else if (funcNames.contains(text)) {
            color = ConsoleColors.YELLOW_BRIGHT; // funcName
        } else if (InStmt > 0) {
            color = ConsoleColors.WHITE; // stmt
        } else if (isInDecl) {
            color = ConsoleColors.PURPLE_BRIGHT; // decl
        }
        return underlined + color + text + ConsoleColors.RESET;
    }

    public Listener(SysYParser parser) {
        this.parser = parser;
    }

    @Override
    public void enterDecl(SysYParser.DeclContext ctx) {
        System.out.print(Tabs);
        isInDecl = true;
    }

    @Override
    public void exitDecl(SysYParser.DeclContext ctx) {
        isInDecl = false;
    }

    @Override
    public void enterConstDecl(SysYParser.ConstDeclContext ctx) {
        System.out.print(HighLight(ctx.CONST().getSymbol()) + " ");
    }

    @Override
    public void exitConstDecl(SysYParser.ConstDeclContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterBType(SysYParser.BTypeContext ctx) {
        System.out.print(HighLight(ctx.type) + " ");
    }

    @Override
    public void enterCommaConstDef(SysYParser.CommaConstDefContext ctx) {
        System.out.print(HighLight(ctx.COMMA().getSymbol()) + " ");
    }

    @Override
    public void enterConstDef(SysYParser.ConstDefContext ctx) {
        System.out.print(HighLight(ctx.IDENT().getSymbol()));
    }

    @Override
    public void enterBracktExp(SysYParser.BracktExpContext ctx) {
        System.out.print(HighLight(ctx.L_BRACKT().getSymbol()));
        RainbowColors.increase();
    }

    @Override
    public void exitBracktExp(SysYParser.BracktExpContext ctx) {
        RainbowColors.decrease();
        System.out.print(HighLight(ctx.R_BRACKT().getSymbol()));
    }

    @Override
    public void enterAssignInitVal(SysYParser.AssignInitValContext ctx) {
        System.out.print(" " + HighLight(ctx.ASSIGN().getSymbol()) + " ");
    }

    @Override
    public void enterInitVal(SysYParser.InitValContext ctx) {
        if (ctx.L_BRACE() != null) {
            System.out.print(HighLight(ctx.L_BRACE().getSymbol()));
            RainbowColors.increase();
        }
    }

    @Override
    public void exitInitVal(SysYParser.InitValContext ctx) {
        if (ctx.R_BRACE() != null) {
            RainbowColors.decrease();
            System.out.print(HighLight(ctx.R_BRACE().getSymbol()));
        }
    }

    @Override
    public void enterCommaInitVal(SysYParser.CommaInitValContext ctx) {
        System.out.print(HighLight(ctx.COMMA().getSymbol()) + " ");
    }

    @Override
    public void exitVarDecl(SysYParser.VarDeclContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterVarDef(SysYParser.VarDefContext ctx) {
        System.out.print(HighLight(ctx.IDENT().getSymbol()));
    }

    @Override
    public void enterCommaVarDef(SysYParser.CommaVarDefContext ctx) {
        System.out.print(HighLight(ctx.COMMA().getSymbol()) + " ");
    }

    @Override
    public void enterFuncType(SysYParser.FuncTypeContext ctx) {
        if (ctx.type.getLine() != 1) {
            System.out.println();
        }
        System.out.print(HighLight(ctx.type) + " ");
    }

    @Override
    public void enterFuncName(SysYParser.FuncNameContext ctx) {
        // System.out.print(ConsoleColors.YELLOW_BRIGHT + ctx.IDENT().getText() + ConsoleColors.RESET);
        funcNames.add(ctx.IDENT().getText());
        System.out.print(HighLight(ctx.IDENT().getSymbol()));
    }

    @Override
    public void enterParenFuncFParams(SysYParser.ParenFuncFParamsContext ctx) {
        System.out.print(HighLight(ctx.L_PAREN().getSymbol()));
        RainbowColors.increase();
    }

    @Override
    public void exitParenFuncFParams(SysYParser.ParenFuncFParamsContext ctx) {
        RainbowColors.decrease();
        System.out.print(HighLight(ctx.R_PAREN().getSymbol()) + " ");
    }

    @Override
    public void enterCommaFuncFParam(SysYParser.CommaFuncFParamContext ctx) {
        System.out.print(HighLight(ctx.COMMA().getSymbol()) + " ");
    }

    @Override
    public void enterFuncFParamIdent(SysYParser.FuncFParamIdentContext ctx) {
        System.out.print(HighLight(ctx.IDENT().getSymbol()));
        if (ctx.L_BRACKT() != null) {
            System.out.print(HighLight(ctx.L_BRACKT().getSymbol()));
            System.out.print(HighLight(ctx.R_BRACKT().getSymbol()));
        }
    }

    @Override
    public void enterBlock(SysYParser.BlockContext ctx) {
        System.out.println(HighLight(ctx.L_BRACE().getSymbol()));
        Tabs.append("\t");
        RainbowColors.increase();
    }

    @Override
    public void exitBlock(SysYParser.BlockContext ctx) {
        Tabs.deleteCharAt(Tabs.length() - 1);
        RainbowColors.decrease();
        System.out.println(Tabs + HighLight(ctx.R_BRACE().getSymbol()));
    }

    @Override
    public void enterLVal(SysYParser.LValContext ctx) {
        System.out.print(HighLight(ctx.IDENT().getSymbol()));
    }

    @Override
    public void enterStmt(SysYParser.StmtContext ctx) {
        InStmt++;
    }

    @Override
    public void exitStmt(SysYParser.StmtContext ctx) {
        InStmt--;
        isAfterElse = isAfterPCond = false;
    }

    @Override
    public void enterAssignExp(SysYParser.AssignExpContext ctx) {
        System.out.print(" " + HighLight(ctx.ASSIGN().getSymbol()) + " ");
    }

    @Override
    public void enterStmtAssign(SysYParser.StmtAssignContext ctx) {
        System.out.print(((isAfterElse || isAfterPCond) ? "\n\t" : "") + Tabs);
    }

    @Override
    public void exitStmtAssign(SysYParser.StmtAssignContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterStmtExp(SysYParser.StmtExpContext ctx) {
        System.out.print(((isAfterElse || isAfterPCond) ? "\n\t" : "") + Tabs);
    }

    @Override
    public void exitStmtExp(SysYParser.StmtExpContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterStmtBlock(SysYParser.StmtBlockContext ctx) {
        if (!isAfterPCond && !isAfterElse)
            System.out.print(Tabs);
        else
            System.out.print(" ");
        isAfterElse = isAfterPCond = false;
    }

    @Override
    public void enterStmtIf(SysYParser.StmtIfContext ctx) {
        System.out.print(isAfterElse ? " " : Tabs);
        System.out.print(HighLight(ctx.IF().getSymbol()) + " ");
    }

    @Override
    public void exitStmtIf(SysYParser.StmtIfContext ctx) {
        
    }

    @Override
    public void enterElseStmt(SysYParser.ElseStmtContext ctx) {
        System.out.print(Tabs + HighLight(ctx.ELSE().getSymbol()));
        isAfterElse = true;
    }

    @Override
    public void exitElseStmt(SysYParser.ElseStmtContext ctx) {

    }

    @Override
    public void enterStmtWhile(SysYParser.StmtWhileContext ctx) {
        System.out.print(Tabs + HighLight(ctx.WHILE().getSymbol()) + " ");
    }

    @Override
    public void exitStmtWhile(SysYParser.StmtWhileContext ctx) {

    }

    @Override
    public void enterStmtBreak(SysYParser.StmtBreakContext ctx) {
        System.out.print(((isAfterElse || isAfterPCond) ? "\n\t" : "") + Tabs);
        System.out.print(HighLight(ctx.BREAK().getSymbol()));
    }

    @Override
    public void exitStmtBreak(SysYParser.StmtBreakContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterStmtContinue(SysYParser.StmtContinueContext ctx) {
        System.out.print(((isAfterElse || isAfterPCond) ? "\n\t" : "") + Tabs);
        System.out.print(HighLight(ctx.CONTINUE().getSymbol()));
    }

    @Override
    public void exitStmtContinue(SysYParser.StmtContinueContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterStmtReturn(SysYParser.StmtReturnContext ctx) {
        System.out.print(((isAfterElse || isAfterPCond) ? "\n\t" : "") + Tabs);
        System.out.print(HighLight(ctx.RETURN().getSymbol()));
        if (ctx.exp() != null)
            System.out.print(" ");
    }

    @Override
    public void exitStmtReturn(SysYParser.StmtReturnContext ctx) {
        System.out.println(HighLight(ctx.SEMICOLON().getSymbol()));
    }

    @Override
    public void enterParenCond(SysYParser.ParenCondContext ctx) {
        System.out.print(HighLight(ctx.L_PAREN().getSymbol()));
        RainbowColors.increase();
    }

    @Override
    public void exitParenCond(SysYParser.ParenCondContext ctx) {
        RainbowColors.decrease();
        System.out.print(HighLight(ctx.R_PAREN().getSymbol()));
        isAfterPCond = true;
    }

    @Override
    public void enterNumber(SysYParser.NumberContext ctx) {
        System.out.print(HighLight(ctx.INTEGER_CONST().getSymbol()));
    }

    @Override
    public void enterCommaExp(SysYParser.CommaExpContext ctx) {
        System.out.print(HighLight(ctx.COMMA().getSymbol()) + " ");
    }

    @Override
    public void enterOpCond(SysYParser.OpCondContext ctx) {
        System.out.print(" " + HighLight(ctx.op) + " ");
    }

    @Override
    public void enterUnaryOp(SysYParser.UnaryOpContext ctx) {
        System.out.print(HighLight(ctx.op));
    }

    @Override
    public void enterExpParen(SysYParser.ExpParenContext ctx) {
        System.out.print(HighLight(ctx.L_PAREN().getSymbol()));
        RainbowColors.increase();
    }

    @Override
    public void exitExpParen(SysYParser.ExpParenContext ctx) {
        RainbowColors.decrease();
        System.out.print(HighLight(ctx.R_PAREN().getSymbol()));
    }

    @Override
    public void enterExpFuncR(SysYParser.ExpFuncRContext ctx) {
        System.out.print(HighLight(ctx.IDENT().getSymbol()) + HighLight(ctx.L_PAREN().getSymbol()));
        RainbowColors.increase();
    }

    @Override
    public void exitExpFuncR(SysYParser.ExpFuncRContext ctx) {
        RainbowColors.decrease();
        System.out.print(HighLight(ctx.R_PAREN().getSymbol()));
    }

    @Override
    public void enterOpExp(SysYParser.OpExpContext ctx) {
        System.out.print(" " + HighLight(ctx.op) + " ");
    }

}
