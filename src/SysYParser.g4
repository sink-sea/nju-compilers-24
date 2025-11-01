parser grammar SysYParser;

options { tokenVocab = SysYLexer; }

program : compUnit ;

compUnit
    : (decl | funcDef)+ EOF
    ;

decl : constDecl | varDecl ;

constDecl : CONST bType constDef (COMMA constDef)*? SEMICOLON;

bType : INT ;

constDef : IDENT (bracktExp)*? ASSIGN constInitVal ;

bracktExp: L_BRACKT exp R_BRACKT ;

constInitVal 
    : exp
    | L_BRACE (constInitVal (COMMA constInitVal)*?)? R_BRACE
    ;

varDecl : bType varDef (COMMA varDef)*? SEMICOLON;

varDef 
    : IDENT (bracktExp)*? ASSIGN initVal #varDefInit
    | IDENT (bracktExp)*? #varDefNoInit;

initVal 
    : exp
    | L_BRACE (initVal (COMMA initVal)*?)? R_BRACE
    ;

funcDef : funcType funcName L_PAREN (funcFParams)? R_PAREN block ;

funcName : IDENT ;

funcType : VOID | INT ;

funcFParams : funcFParam (COMMA funcFParam)? ;

funcFParam : bType IDENT (L_BRACKT R_BRACKT (bracktExp)*?)? ;

block : L_BRACE (blockItem)*? R_BRACE ;

blockItem : decl | stmt ;

stmt 
    : lVal ASSIGN exp SEMICOLON #stmtAssign
    | exp? SEMICOLON #stmtExp
    | block #stmtBlock
    | IF L_PAREN cond R_PAREN stmt (ELSE stmt)? #stmtIf
    | WHILE L_PAREN cond R_PAREN stmt #stmtWhile
    | BREAK SEMICOLON #stmtBreak
    | CONTINUE SEMICOLON #stmtContinue
    | RETURN exp? SEMICOLON #stmtReturn
    ;

lVal : IDENT (bracktExp)*? ;

cond 
    : exp #condExp
    | cond op=(LT | GT | LE | GE) cond #condLG
    | cond op=(EQ | NEQ) cond #condEq
    | cond AND cond #condAnd
    | cond OR cond # condOr
    ;

number : INTEGER_CONST ;

unaryOp : PLUS | MINUS | NOT ;

funcRParams : exp (COMMA exp)*? ;

exp : L_PAREN exp R_PAREN # expPAREN
    | lVal #expLVal
    | number # expNumber
    | IDENT L_PAREN funcRParams? R_PAREN # expFuncR
    | unaryOp exp #expUnary
    | exp op=(MUL | DIV | MOD) exp # expHigher
    | exp op=(PLUS | MINUS) exp #expLower
    ;
