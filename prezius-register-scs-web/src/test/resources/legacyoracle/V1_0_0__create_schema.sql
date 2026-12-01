create sequence MERKMAL_SEQNR;

create sequence MRK_SEQ
    nocache;

create sequence INH_SEQNR;

create sequence INH_SEQ
    nocache;

create sequence MAN_SEQNR;

create sequence SEQ_SHAB_SEQNR;

create sequence RAM_SEQ
    nocache;

create sequence SHB_SEQ
    nocache;

create sequence SEQ_MAN_SEQNR;

create sequence RAHMEN_SEQNR;

create sequence MAN_SEQ
    nocache;

create sequence SHB_SEQNR;

create sequence SEQ_INH_SEQNR;

create table INHABER_JN
(
    JN_OPERATION   CHAR(3),
    JN_ORACLE_USER VARCHAR2(30),
    JN_DATETIME    DATE         not null,
    JN_NOTES       VARCHAR2(240),
    JN_APPLN       VARCHAR2(30),
    JN_SESSION     NUMBER(38),
    SEQNR          NUMBER(7),
    SPC            VARCHAR2(1),
    GUELTAB        DATE,
    VERFALL        DATE,
    VERSAND        VARCHAR2(1)
        check (versand IN ('1', '0')),
    GESCHART       VARCHAR2(240),
    NAME           VARCHAR2(100 char),
    ADRESS1        VARCHAR2(100 char),
    ADRESS2        VARCHAR2(100 char),
    ADRESS3        VARCHAR2(100 char),
    PLZ_PLZ        VARCHAR2(15),
    PLZ_ORT        VARCHAR2(50 char),
    LAND           VARCHAR2(40),
    TELEFON1       VARCHAR2(30),
    TELEFON2       VARCHAR2(30),
    TELEFAX1       VARCHAR2(30),
    TELEFAX2       VARCHAR2(30),
    KONPERSON      VARCHAR2(40),
    INTTEL         VARCHAR2(20),
    BEMERKUNG      VARCHAR2(500),
    DC             DATE,
    UC             VARCHAR2(30),
    DM             DATE,
    UM             VARCHAR2(30),
    E_MAIL         VARCHAR2(50),
    INTERNET       VARCHAR2(100),
    BILD           VARCHAR2(1)
);

create table PROMPTS
(
    MODUL  VARCHAR2(30)  not null
        check (MODUL IS NOT NULL),
    FELDNR NUMBER(3)     not null
        check (FELDNR IS NOT NULL),
    TEXTD  VARCHAR2(255) not null
        check (TEXTD IS NOT NULL),
    DC     DATE          not null
        check (DC IS NOT NULL),
    UC     VARCHAR2(30)  not null
        check (UC IS NOT NULL),
    TEXTF  VARCHAR2(255),
    TEXTI  VARCHAR2(255),
    DM     DATE,
    UM     VARCHAR2(30),
    constraint PR_PK
        primary key (MODUL, FELDNR)
);

comment on table PROMPTS is 'Mehrsprachige Bildschirmmasken';

comment on column PROMPTS.MODUL is 'Modulname';

comment on column PROMPTS.FELDNR is 'Feldnummer';

comment on column PROMPTS.TEXTD is 'Text deutsch';

comment on column PROMPTS.DC is 'Datum der Erstellung';

comment on column PROMPTS.UC is 'Ersteller des Eintrages';

comment on column PROMPTS.TEXTF is 'Text französich';

comment on column PROMPTS.TEXTI is 'Text italienisch';

comment on column PROMPTS.DM is 'Datum der Mutation';

comment on column PROMPTS.UM is 'Auslöser der Mutation';

create unique index MD_PK_I
    on PROMPTS (MODUL, FELDNR, TEXTD);

create table WIB_REPORT_TEXTE
(
    APPL       VARCHAR2(10) not null,
    REPORTNAME VARCHAR2(30) not null,
    TEXT_ID    NUMBER(10)   not null,
    LAENGE     NUMBER(10),
    DC         DATE         not null,
    UC         VARCHAR2(30) not null,
    DM         DATE,
    UM         VARCHAR2(30),
    SEQ        NUMBER(3)    not null,
    constraint WIB_REP_TXT
        primary key (APPL, REPORTNAME, SEQ)
);

create table BEWILLIGUNG_JN
(
    JN_OPERATION   CHAR(3)      not null,
    JN_ORACLE_USER VARCHAR2(30) not null,
    JN_DATETIME    DATE         not null,
    JN_NOTES       VARCHAR2(240),
    JN_APPLN       VARCHAR2(30),
    JN_SESSION     NUMBER(38),
    SEQNR          NUMBER(7),
    INH_SEQNR      NUMBER(7),
    TYP            NUMBER(1) default 1,
    MAN_SEQNR      NUMBER(7),
    HANDELSREG     VARCHAR2(2),
    STRAFREG       VARCHAR2(2),
    WOHNBEST       VARCHAR2(2),
    US             VARCHAR2(2),
    DIPLOM         VARCHAR2(2),
    GEMEINDE       VARCHAR2(2),
    EINGANG        DATE,
    GUELTAB        DATE,
    VERFALL        DATE,
    EINTRAG        DATE,
    ZAHLEIN        DATE,
    MAHNUNG        DATE,
    GELOESCHT      DATE,
    BEMERKUNG      VARCHAR2(500),
    DC             DATE,
    UC             VARCHAR2(30),
    DM             DATE,
    UM             VARCHAR2(30),
    BANK           NUMBER(1),
    ERNEUDAT       DATE,
    GEMAHNT        DATE
);

comment on table BEWILLIGUNG_JN is 'Journal table for bewilligung';

create index BEW_JN_FK_1
    on BEWILLIGUNG_JN (SEQNR, TYP, JN_NOTES, JN_OPERATION);

create table SYSTEMCODES
(
    TABLENAME VARCHAR2(30) not null
        check (TABLENAME IS NOT NULL),
    FELDNAME  VARCHAR2(30) not null
        check (FELDNAME IS NOT NULL),
    CODE      VARCHAR2(2)  not null
        check (CODE IS NOT NULL),
    TEXTD     VARCHAR2(60) not null
        check (TEXTD IS NOT NULL),
    DC        DATE         not null
        check (DC IS NOT NULL),
    UC        VARCHAR2(30) not null
        check (UC IS NOT NULL),
    TEXTF     VARCHAR2(60),
    TEXTI     VARCHAR2(60),
    DM        DATE,
    UM        VARCHAR2(240),
    constraint CD_PK
        primary key (TABLENAME, FELDNAME, CODE)
);

comment on table SYSTEMCODES is 'Gueltige Systemcodes.';

comment on column SYSTEMCODES.TABLENAME is 'Tablename';

comment on column SYSTEMCODES.FELDNAME is 'Feldname';

comment on column SYSTEMCODES.CODE is 'Code';

comment on column SYSTEMCODES.TEXTD is 'Text deutsch';

comment on column SYSTEMCODES.DC is 'Erfassungsdatum';

comment on column SYSTEMCODES.UC is 'Erfassungsuser';

comment on column SYSTEMCODES.TEXTF is 'Text franzoesisch';

comment on column SYSTEMCODES.TEXTI is 'Text italienisch';

comment on column SYSTEMCODES.DM is 'Mutationsuser';

comment on column SYSTEMCODES.UM is 'Mutationsdatum';

create table WIB_FORM_TEXTE
(
    APPL            VARCHAR2(10) not null,
    FORMNAME        VARCHAR2(30) not null,
    OBJ_TYPE        VARCHAR2(30) not null,
    OBJ_NAME        VARCHAR2(30) not null,
    OBJ_SPEZ        VARCHAR2(30),
    OBJ_DETAIL      VARCHAR2(30),
    TEXT_TYPE       VARCHAR2(30) not null,
    TEXT_ID         NUMBER(10)   not null,
    DC              DATE         not null,
    UC              VARCHAR2(30) not null,
    DM              DATE,
    UM              VARCHAR2(30),
    MAX_LENGTH      NUMBER(5),
    ITEM_QUERY_TYPE VARCHAR2(3)
);

create index WFT_I1
    on WIB_FORM_TEXTE (APPL, FORMNAME, OBJ_TYPE, OBJ_NAME, OBJ_SPEZ, TEXT_TYPE);

create table SHAB_LIEFERUNG
(
    SEQNR     NUMBER(16),
    RECORDART VARCHAR2(4),
    XMLDATEN  VARCHAR2(2000)
);

create table PLZ
(
    ORT_BEZ VARCHAR2(24) not null,
    ORT_PLZ VARCHAR2(15) not null
);

create table BERECHTIGUNGEN
(
    SYSUSR  VARCHAR2(30)            not null
        constraint BEN_PK
            primary key,
    DC      DATE                    not null,
    UC      VARCHAR2(30)            not null,
    SPRACHE VARCHAR2(1) default 'D' not null,
    DRUCKER VARCHAR2(30),
    DM      DATE,
    UM      VARCHAR2(30)
);

comment on table BERECHTIGUNGEN is 'Benutzer mit Druckern und Berechtigungen';

comment on column BERECHTIGUNGEN.SYSUSR is 'Benutzername';

comment on column BERECHTIGUNGEN.DC is 'Datum der Erstellung';

comment on column BERECHTIGUNGEN.UC is 'Ersteller des Eintrages';

comment on column BERECHTIGUNGEN.SPRACHE is 'verwendete Sprache (D,F,I)';

comment on column BERECHTIGUNGEN.DRUCKER is 'Defaultdrucker';

comment on column BERECHTIGUNGEN.DM is 'Datum der Mutation';

comment on column BERECHTIGUNGEN.UM is 'Auslöser der Mutation';

create table MODULE
(
    NAME  VARCHAR2(10) not null
        constraint MOD_PK
            primary key
        check (NAME IS NOT NULL),
    TEXTD VARCHAR2(60) not null
        check (TEXTD IS NOT NULL),
    TEXTF VARCHAR2(60),
    TEXTI VARCHAR2(60),
    DC    DATE,
    UC    VARCHAR2(30),
    DM    DATE,
    UM    VARCHAR2(30)
);

comment on table MODULE is 'Modulname für die Anzeige';

create table RAHMEN
(
    SEQNR       NUMBER(7)    not null
        constraint RAM_PK
            primary key,
    BESCHREIB_D VARCHAR2(30) not null,
    BESCHREIB_F VARCHAR2(30) not null,
    BESCHREIB_I VARCHAR2(30) not null,
    BESCHREIB_E VARCHAR2(30) not null,
    BEMERKUNG   VARCHAR2(240),
    DC          DATE         not null,
    DM          DATE
);

comment on column RAHMEN.SEQNR is 'Sequenznummer für Rahmen';

comment on column RAHMEN.BESCHREIB_D is 'Bezeichnung des Rahmens';

comment on column RAHMEN.BEMERKUNG is 'Bemerkung';

comment on column RAHMEN.DC is 'Datum der Erstellung';

comment on column RAHMEN.DM is 'Datum der Mutation';

create table TMP_MOD_DEF
(
    MDF_SHORT_NAME VARCHAR2(20) not null
        check (MDF_SHORT_NAME IS NOT NULL),
    MDF_TITEL      VARCHAR2(50) not null
        check (MDF_TITEL IS NOT NULL),
    MDF_PATH       VARCHAR2(80),
    MDF_COMMAND    VARCHAR2(80)
);

comment on table TMP_MOD_DEF is 'MODULE DEFINITION';

comment on column TMP_MOD_DEF.MDF_SHORT_NAME is 'Kurzname des Modules';

comment on column TMP_MOD_DEF.MDF_TITEL is 'Titel des Modules';

comment on column TMP_MOD_DEF.MDF_PATH is 'Path wo das Module sich befindet';

comment on column TMP_MOD_DEF.MDF_COMMAND is 'Aufruf-Befehl fuer das Module (Scripts)';

create table EMK_CONFIG
(
    CFG_ID    NUMBER(4)     not null
        constraint CFG_ID_PK
            primary key,
    CFG_NAME  VARCHAR2(50)  not null,
    CFG_VALUE VARCHAR2(200) not null,
    CFG_DESC  VARCHAR2(1000),
    CFG_AB    DATE          not null,
    CFG_BIS   DATE          not null,
    CFG_UC    VARCHAR2(11)  not null,
    CFG_DC    DATE          not null,
    CFG_UM    VARCHAR2(11),
    CFG_DM    DATE
);

comment on column EMK_CONFIG.CFG_ID is 'ID-Nummer';

comment on column EMK_CONFIG.CFG_NAME is 'Name';

comment on column EMK_CONFIG.CFG_VALUE is 'Wert';

comment on column EMK_CONFIG.CFG_DESC is 'Beschreibung';

comment on column EMK_CONFIG.CFG_AB is 'Gueltig ab';

comment on column EMK_CONFIG.CFG_BIS is 'Gueltig bis';

comment on column EMK_CONFIG.CFG_UC is 'User, welcher den Datensatz erstellt hat';

comment on column EMK_CONFIG.CFG_DC is 'Datum der Mutation';

comment on column EMK_CONFIG.CFG_UM is 'User, welcher die Mutation vorgenommen hat';

create table SYSTABCOL
(
    TABLENAME VARCHAR2(30) not null
        check (TABLENAME IS NOT NULL),
    FELDNAME  VARCHAR2(30) not null,
    constraint STC_PK
        primary key (TABLENAME, FELDNAME)
);

comment on table SYSTABCOL is 'Hilfstabelle für Systemcodes';

create table HILFEN
(
    MODUL    VARCHAR2(30) not null
        check (MODUL IS NOT NULL)
        check (MODUL IS NOT NULL),
    ZEILENNR NUMBER(3)    not null
        check (ZEILENNR IS NOT NULL)
        check (ZEILENNR IS NOT NULL),
    TEXTD    VARCHAR2(60) not null
        check (TEXTD IS NOT NULL)
        check (TEXTD IS NOT NULL),
    DC       DATE         not null
        check (DC IS NOT NULL)
        check (DC IS NOT NULL),
    UC       VARCHAR2(30) not null
        check (UC IS NOT NULL)
        check (UC IS NOT NULL),
    TEXTF    VARCHAR2(60),
    TEXTI    VARCHAR2(60),
    DM       DATE,
    UM       VARCHAR2(30),
    constraint HI_PK
        primary key (MODUL, ZEILENNR)
);

comment on table HILFEN is 'Hilfetexte auf Modul-, Block- und Feldstufe';

comment on column HILFEN.MODUL is 'Modulname';

comment on column HILFEN.ZEILENNR is 'Zeilennummer';

comment on column HILFEN.TEXTD is 'Text deutsch';

comment on column HILFEN.DC is 'Datum der Erstellung';

comment on column HILFEN.UC is 'Ersteller des Eintrages';

comment on column HILFEN.TEXTF is 'Text französisch';

comment on column HILFEN.TEXTI is 'Text italienisch';

comment on column HILFEN.DM is 'Datum der Mutation';

comment on column HILFEN.UM is 'Auslöser der Mutation';

create table BEWILLIGUNG
(
    SEQNR      NUMBER(7)           not null,
    INH_SEQNR  NUMBER(7),
    TYP        NUMBER(1) default 1 not null,
    MAN_SEQNR  NUMBER(7),
    HANDELSREG VARCHAR2(2),
    STRAFREG   VARCHAR2(2),
    WOHNBEST   VARCHAR2(2),
    US         VARCHAR2(2),
    DIPLOM     VARCHAR2(2),
    GEMEINDE   VARCHAR2(2),
    EINGANG    DATE,
    GUELTAB    DATE                not null,
    VERFALL    DATE,
    EINTRAG    DATE,
    ZAHLEIN    DATE,
    MAHNUNG    DATE,
    GELOESCHT  DATE,
    BEMERKUNG  VARCHAR2(500),
    DC         DATE                not null,
    UC         VARCHAR2(30),
    DM         DATE,
    UM         VARCHAR2(30),
    BANK       NUMBER(1),
    ERNEUDAT   DATE,
    GEMAHNT    DATE,
    constraint BEW_PK
        primary key (SEQNR, TYP)
);

comment on column BEWILLIGUNG.SEQNR is 'Sequenznummer der Bewilligung';

comment on column BEWILLIGUNG.INH_SEQNR is 'Sequenznummer für Person';

comment on column BEWILLIGUNG.HANDELSREG is 'Handelsregisterauszug (J/N)';

comment on column BEWILLIGUNG.STRAFREG is 'Strafregisterauszug (J/N)';

comment on column BEWILLIGUNG.WOHNBEST is 'Wohnsitzbestätigung (J/N)';

comment on column BEWILLIGUNG.US is 'Unterschriftenliste (J/N)';

comment on column BEWILLIGUNG.EINGANG is 'Eingangsdatum';

comment on column BEWILLIGUNG.GUELTAB is 'Gültig ab-Datum';

comment on column BEWILLIGUNG.VERFALL is 'Verfalldatum';

comment on column BEWILLIGUNG.EINTRAG is 'Eintragungsdatum';

comment on column BEWILLIGUNG.ZAHLEIN is 'Zahlungseingang';

comment on column BEWILLIGUNG.MAHNUNG is 'Mahndatum';

comment on column BEWILLIGUNG.GELOESCHT is 'Datum der Löschung';

comment on column BEWILLIGUNG.BEMERKUNG is 'Bemerkung';

comment on column BEWILLIGUNG.DC is 'Datum der Erstellung';

comment on column BEWILLIGUNG.UC is 'Ersteller des Eintrages';

comment on column BEWILLIGUNG.DM is 'Datum der Mutation';

comment on column BEWILLIGUNG.UM is 'Auslöser der Mutation';

create index BEW_INH_FK_I
    on BEWILLIGUNG (INH_SEQNR);

create index BEW_MAN_FK_I
    on BEWILLIGUNG (MAN_SEQNR);

create table WIB_TEXTE
(
    ID          NUMBER(10)   not null,
    SPR_CD      NUMBER(5)    not null,
    TEXT_LAENGE NUMBER(3)    not null,
    TEXT        VARCHAR2(80) not null,
    DC          DATE         not null,
    UC          VARCHAR2(30) not null,
    DM          DATE,
    UM          VARCHAR2(30),
    constraint WIB_TXT_PK
        primary key (ID, SPR_CD, TEXT_LAENGE)
);

create table MELDUNGEN
(
    APPLIKATION VARCHAR2(3)  not null,
    NUMMER      NUMBER(5)    not null,
    ANZEIGE     VARCHAR2(1)  not null,
    TYP         VARCHAR2(1)  not null,
    DC          DATE         not null,
    UC          VARCHAR2(30) not null,
    TEXTD       VARCHAR2(60),
    TEXTF       VARCHAR2(60),
    TEXTI       VARCHAR2(60),
    DM          DATE,
    UM          VARCHAR2(30),
    constraint MD_PK
        primary key (APPLIKATION, NUMMER)
);

comment on table MELDUNGEN is 'Gueltige Systemmeldungen (Warnings, Errors, Informations)';

comment on column MELDUNGEN.APPLIKATION is '(ORA)cle, (FOR)ms, (ANW)endung';

comment on column MELDUNGEN.NUMMER is 'Nummer';

comment on column MELDUNGEN.ANZEIGE is 'ORA(cle)/F(o)RM(s)/BEN(utzer)';

comment on column MELDUNGEN.TYP is 'W(arning)/I(nformation)/E(rror)';

comment on column MELDUNGEN.DC is 'Erfassungsdatum';

comment on column MELDUNGEN.UC is 'Erfassungsuser';

comment on column MELDUNGEN.TEXTD is 'Text deutsch';

comment on column MELDUNGEN.TEXTF is 'Text franzoesisch';

comment on column MELDUNGEN.TEXTI is 'Text italienisch';

comment on column MELDUNGEN.DM is 'Mutationsdatum';

comment on column MELDUNGEN.UM is 'Mutationsuser';

create table PLZ_1
(
    PLZ NUMBER(10)   not null,
    ORT VARCHAR2(30) not null,
    KT  VARCHAR2(2),
    constraint PLZ_PK
        primary key (PLZ, ORT)
);

comment on table PLZ_1 is 'PLZ/Ort/Kanton ab PTT-Diskette';

comment on column PLZ_1.PLZ is 'Postleitzahl';

comment on column PLZ_1.ORT is 'Ort';

comment on column PLZ_1.KT is 'Kanton';

create table PLAN_TABLE
(
    STATEMENT_ID    VARCHAR2(30),
    TIMESTAMP       DATE,
    REMARKS         VARCHAR2(80),
    OPERATION       VARCHAR2(30),
    OPTIONS         VARCHAR2(30),
    OBJECT_NODE     VARCHAR2(128),
    OBJECT_OWNER    VARCHAR2(30),
    OBJECT_NAME     VARCHAR2(30),
    OBJECT_INSTANCE NUMBER,
    OBJECT_TYPE     VARCHAR2(30),
    OPTIMIZER       VARCHAR2(255),
    SEARCH_COLUMNS  NUMBER,
    ID              NUMBER,
    PARENT_ID       NUMBER,
    POSITION        NUMBER,
    OTHER           LONG
);

create table ZU_KMINH_JN
(
    JN_OPERATION   CHAR(3)      not null,
    JN_ORACLE_USER VARCHAR2(30) not null,
    JN_DATETIME    DATE         not null,
    JN_NOTES       VARCHAR2(240),
    JN_APPLN       VARCHAR2(30),
    JN_SESSION     NUMBER(38),
    ZEI_SEQNR      NUMBER(7),
    ZEI_TYP        NUMBER(1),
    INH_SEQNR      NUMBER(7),
    KM_NR          NUMBER(3),
    GUELTAB        DATE,
    VERFALL        DATE,
    BEMERKUNG      VARCHAR2(500),
    DC             DATE,
    UC             VARCHAR2(30),
    DM             DATE,
    UM             VARCHAR2(30)
);

comment on table ZU_KMINH_JN is 'Journal table for zu_kminh';

create index ZUK_JN_FK_1
    on ZU_KMINH_JN (ZEI_SEQNR, ZEI_TYP, KM_NR, JN_NOTES, JN_OPERATION);

create table ZEICHEN_JN
(
    JN_OPERATION   CHAR(3)      not null,
    JN_ORACLE_USER VARCHAR2(30) not null,
    JN_DATETIME    DATE         not null,
    JN_NOTES       VARCHAR2(500),
    JN_APPLN       VARCHAR2(30),
    JN_SESSION     NUMBER(38),
    SEQNR          NUMBER(7),
    TYP            NUMBER(1) default 1,
    INH_SEQNR      NUMBER(7),
    MAN_SEQNR      NUMBER(7),
    BEW_SEQNR      NUMBER(7),
    BEW_TYP        NUMBER(1),
    ERHABEN        VARCHAR2(1),
    GUELTAB        DATE,
    VERFALL        DATE,
    KM             NUMBER(1) default 0,
    MANDANT        VARCHAR2(1),
    EINGANG        DATE,
    HR             VARCHAR2(1),
    PLATTE         VARCHAR2(1),
    ZEICHNUNG      VARCHAR2(1),
    ZAHLEIN        DATE,
    ANNAHME        DATE,
    ANTRAG         DATE,
    EINTRAG        DATE,
    MAHNUNG        DATE,
    GELOESCHT      DATE,
    BUKOMBI        VARCHAR2(30),
    ZAKOMBI        VARCHAR2(30),
    BEMERKUNG      VARCHAR2(500),
    DC             DATE,
    UC             VARCHAR2(30),
    DM             DATE,
    UM             VARCHAR2(30),
    ERNEUDAT       DATE,
    GEMAHNT        DATE,
    BILD           VARCHAR2(1)
);

comment on table ZEICHEN_JN is 'Journal table for zeichen';

create index ZEI_JN_FK_1
    on ZEICHEN_JN (SEQNR, TYP, JN_NOTES, JN_OPERATION);

create table TMP_FORMS_NAVIG
(
    FNV_CALLER_FORM  VARCHAR2(20) not null
        check (FNV_CALLER_FORM IS NOT NULL),
    FNV_FORM_TO_CALL VARCHAR2(20) not null
        check (FNV_FORM_TO_CALL IS NOT NULL),
    FNV_TITEL        VARCHAR2(50) not null
        check (FNV_TITEL IS NOT NULL),
    FNV_SEQ          NUMBER(3)    not null
        check (FNV_SEQ IS NOT NULL),
    FNV_MOD_TYP      VARCHAR2(3)  not null
        check (FNV_MOD_TYP IS NOT NULL)
);

comment on table TMP_FORMS_NAVIG is 'NAVIGATION';

comment on column TMP_FORMS_NAVIG.FNV_CALLER_FORM is 'Aktuelles Form';

comment on column TMP_FORMS_NAVIG.FNV_FORM_TO_CALL is 'Module zum Aufrufen';

comment on column TMP_FORMS_NAVIG.FNV_TITEL is 'Titel des Modules zum Aufrufen';

comment on column TMP_FORMS_NAVIG.FNV_SEQ is 'Sequenznummer des Modules zum Aufrufen';

comment on column TMP_FORMS_NAVIG.FNV_MOD_TYP is 'Typ des Modules (F45:Forms, R25:Report, HST:Script)';

create table TMP_FEHLERTEXT
(
    FTX_SEQNR    NUMBER(6)    not null
        check (FTX_SEQNR IS NOT NULL),
    FTX_ART      VARCHAR2(1)  not null
        check (FTX_ART IS NOT NULL),
    FTX_ANZART   VARCHAR2(1)  not null
        check (FTX_ANZART IS NOT NULL),
    FTX_BELL     VARCHAR2(1)  not null
        check (FTX_BELL IS NOT NULL),
    FTX_RAISE    VARCHAR2(1)  not null
        check (FTX_RAISE IS NOT NULL),
    FTX_TEXT     VARCHAR2(2000),
    FTX_BENUTZER VARCHAR2(30) not null
        check (FTX_BENUTZER IS NOT NULL),
    FTX_MUDAT    DATE         not null
        check (FTX_MUDAT IS NOT NULL)
);

comment on table TMP_FEHLERTEXT is 'FEHLERTEXT';

comment on column TMP_FEHLERTEXT.FTX_SEQNR is 'Nummer des Fehlers';

comment on column TMP_FEHLERTEXT.FTX_ART is 'Art des Fehlers (I:Info/W:Warning/F:Fehler/S:System Error)';

comment on column TMP_FEHLERTEXT.FTX_ANZART is 'Anzeigeart des Fehlers (A:Alert/M:Message)';

comment on column TMP_FEHLERTEXT.FTX_BELL is 'Flag, Y -> bell';

comment on column TMP_FEHLERTEXT.FTX_RAISE is 'Flag, Y -> Raise Form_Trigger_Failure';

comment on column TMP_FEHLERTEXT.FTX_TEXT is 'Fehlerbeschreibung';

comment on column TMP_FEHLERTEXT.FTX_BENUTZER is 'Erfasst, geaendert von';

comment on column TMP_FEHLERTEXT.FTX_MUDAT is 'Mutationsdatum';

create table MERKMAL
(
    SEQNR     NUMBER(7)    not null
        constraint MRK_PK
            primary key,
    BEZEICH_D VARCHAR2(30) not null,
    BEZEICH_F VARCHAR2(30) not null,
    BEZEICH_I VARCHAR2(30) not null,
    BEZEICH_E VARCHAR2(30) not null,
    BEMERKUNG VARCHAR2(240),
    DC        DATE         not null,
    DM        DATE
);

comment on column MERKMAL.SEQNR is 'Sequenznummer für Merkmal';

comment on column MERKMAL.BEZEICH_D is 'Bezeichnung des Merkmales';

comment on column MERKMAL.BEMERKUNG is 'Bemerkung';

comment on column MERKMAL.DC is 'Datum der Erstellung';

comment on column MERKMAL.DM is 'Datum der Mutation';

create table INHABER
(
    SEQNR     NUMBER(7)          not null
        constraint INH_PK
            primary key,
    SPC       VARCHAR2(1)        not null,
    GUELTAB   DATE,
    VERSAND   VARCHAR2(1),
    GESCHART  VARCHAR2(240),
    NAME      VARCHAR2(100 char) not null,
    ADRESS1   VARCHAR2(100 char),
    ADRESS2   VARCHAR2(100 char),
    ADRESS3   VARCHAR2(100 char),
    PLZ_PLZ   VARCHAR2(15),
    PLZ_ORT   VARCHAR2(50 char)  not null,
    LAND      VARCHAR2(40),
    TELEFON1  VARCHAR2(30),
    TELEFON2  VARCHAR2(30),
    TELEFAX1  VARCHAR2(30),
    TELEFAX2  VARCHAR2(30),
    KONPERSON VARCHAR2(40),
    INTTEL    VARCHAR2(20),
    BEMERKUNG VARCHAR2(500),
    DC        DATE               not null,
    DM        DATE,
    E_MAIL    VARCHAR2(50),
    INTERNET  VARCHAR2(100),
    BILD      VARCHAR2(1)
);

create table SHAB
(
    SEQNR        NUMBER(7)    not null
        constraint SHB_PK
            primary key,
    PUBLART      VARCHAR2(2)  not null,
    GUELTAB      DATE,
    VERFALL      DATE,
    SHAB_NR      VARCHAR2(10),
    SHAB_DAT     DATE,
    ERNEUDAT     DATE,
    GEDRUCKT     VARCHAR2(1),
    ZEI_SEQNR    NUMBER(7),
    ZEI_TYP      NUMBER(1),
    ZUK_KM_NR    NUMBER(3),
    BEW_SEQNR    NUMBER(7),
    BEW_TYP      NUMBER(1),
    INH_SEQNR    NUMBER(7),
    BEMERKUNG    VARCHAR2(500),
    DC           DATE,
    UC           VARCHAR2(30),
    DM           DATE,
    UM           VARCHAR2(30),
    DRUCKDAT     DATE,
    AUSLAENDISCH VARCHAR2(1),
    EINTRAG      DATE
);

comment on column SHAB.SEQNR is 'Sequenznummer';

comment on column SHAB.PUBLART is 'Publikationsart (Abschnitt in SHAB)';

comment on column SHAB.GUELTAB is 'Gültig ab-Datum';

comment on column SHAB.VERFALL is 'Verfalldatum';

comment on column SHAB.SHAB_NR is 'SHAB-Ausgabenummer';

comment on column SHAB.SHAB_DAT is 'SHAB-Ausgabedatum';

comment on column SHAB.ERNEUDAT is 'Datum der Erneuerung';

comment on column SHAB.GEDRUCKT is 'Druck ausgelöst (J/N)';

comment on column SHAB.ZEI_SEQNR is 'Sequenznummer für Zeichen';

comment on column SHAB.BEW_SEQNR is 'Sequenznummer der Bewilligung';

comment on column SHAB.INH_SEQNR is 'Sequenznummer für Person';

comment on column SHAB.BEMERKUNG is 'Bemerkung';

comment on column SHAB.DC is 'Datum der Erstellung';

comment on column SHAB.UC is 'Ersteller des Eintrages';

comment on column SHAB.DM is 'Datum der Mutation';

comment on column SHAB.UM is 'Auslöser der Mutation';

create index SHB_BEW_FK_I
    on SHAB (BEW_SEQNR, BEW_TYP);

create index SHB_ZEI_FK_I
    on SHAB (ZEI_SEQNR, ZEI_TYP);

create index SHB_SHAB_PUBL_I
    on SHAB (SHAB_NR, PUBLART);

create index SHB_INH_FK_I
    on SHAB (INH_SEQNR);

create index SHB_DRUCKDAT_I
    on SHAB (DRUCKDAT);

create table ZEICHEN
(
    SEQNR     NUMBER(7)           not null,
    TYP       NUMBER(1) default 1 not null,
    INH_SEQNR NUMBER(7),
    MAN_SEQNR NUMBER(7),
    BEW_SEQNR NUMBER(7),
    BEW_TYP   NUMBER(1),
    ERHABEN   VARCHAR2(1),
    GUELTAB   DATE                not null,
    VERFALL   DATE,
    KM        NUMBER(1) default 0,
    EINGANG   DATE,
    HR        VARCHAR2(1),
    PLATTE    VARCHAR2(1),
    ZEICHNUNG VARCHAR2(1),
    ZAHLEIN   DATE,
    ANNAHME   DATE,
    ANTRAG    DATE,
    EINTRAG   DATE,
    MAHNUNG   DATE,
    GELOESCHT DATE,
    BUKOMBI   VARCHAR2(30),
    ZAKOMBI   VARCHAR2(30),
    BEMERKUNG VARCHAR2(500),
    DC        DATE                not null,
    DM        DATE,
    ERNEUDAT  DATE,
    GEMAHNT   DATE,
    BILD      VARCHAR2(1),
    MARKE     BLOB,
    constraint ZEI_PK
        primary key (SEQNR, TYP),
    constraint ZEI_BEW_FK
        foreign key (BEW_SEQNR, BEW_TYP) references BEWILLIGUNG
);

comment on column ZEICHEN.SEQNR is 'Sequenznummer für Zeichen';

comment on column ZEICHEN.INH_SEQNR is 'Sequenznummer für Person';

comment on column ZEICHEN.ERHABEN is 'Erhaben oder vertieft';

comment on column ZEICHEN.GUELTAB is 'Gültig ab-Datum';

comment on column ZEICHEN.VERFALL is 'Verfalldatum';

comment on column ZEICHEN.KM is 'Kollektivmarke (J/N)';

comment on column ZEICHEN.EINGANG is 'Eingang des Gesuchs/Antrag';

comment on column ZEICHEN.HR is 'HR-Auszug oder Wohnsitzbescheinigung (J/N)';

comment on column ZEICHEN.PLATTE is 'Metallplättchen (J/N)';

comment on column ZEICHEN.ZEICHNUNG is 'Reinzeichnung (J/N)';

comment on column ZEICHEN.ZAHLEIN is 'Zahlungseingang';

comment on column ZEICHEN.ANNAHME is 'Akzeptierung des Zeichens';

comment on column ZEICHEN.EINTRAG is 'Eintragungsdatum';

comment on column ZEICHEN.MAHNUNG is 'Mahndatum';

comment on column ZEICHEN.GELOESCHT is 'Datum der Löschung';

comment on column ZEICHEN.BUKOMBI is 'Buchstabenkombination';

comment on column ZEICHEN.ZAKOMBI is 'Zahlenkombination';

comment on column ZEICHEN.BEMERKUNG is 'Bemerkung';

comment on column ZEICHEN.DC is 'Datum der Erstellung';

comment on column ZEICHEN.DM is 'Datum der Mutation';

comment on column ZEICHEN.BILD is 'Zeichen vorhanden (J / N)';

comment on column ZEICHEN.MARKE is 'Verantwortlichkeitsmarke';

create table ZU_MERKMAL
(
    MRK_SEQNR NUMBER(7)    not null,
    ZEI_SEQNR NUMBER(7)    not null,
    ZEI_TYP   NUMBER(1)    not null,
    GUELTAB   DATE,
    VERFALL   DATE,
    BEMERKUNG VARCHAR2(240),
    DC        DATE         not null,
    UC        VARCHAR2(30),
    DM        DATE,
    UM        VARCHAR2(30),
    constraint ZUM_PK
        primary key (MRK_SEQNR, ZEI_SEQNR, ZEI_TYP)
);

comment on column ZU_MERKMAL.MRK_SEQNR is 'Sequenznummer für Merkmal';

comment on column ZU_MERKMAL.ZEI_SEQNR is 'Sequenznummer für Zeichen';

comment on column ZU_MERKMAL.GUELTAB is 'Gültig ab-Datum';

comment on column ZU_MERKMAL.VERFALL is 'Verfalldatum';

comment on column ZU_MERKMAL.BEMERKUNG is 'Bemerkung';

comment on column ZU_MERKMAL.DC is 'Datum der Erstellung';

comment on column ZU_MERKMAL.UC is 'Ersteller des Eintrages';

comment on column ZU_MERKMAL.DM is 'Datum der Mutation';

comment on column ZU_MERKMAL.UM is 'Auslöser der Mutation';

create index ZUM_MRK_FK_I
    on ZU_MERKMAL (MRK_SEQNR);

create index ZUM_ZEI_FK_I
    on ZU_MERKMAL (ZEI_SEQNR, ZEI_TYP);

create table ZU_RAHMEN
(
    RAM_SEQNR NUMBER(7)    not null,
    ZEI_SEQNR NUMBER(7)    not null,
    ZEI_TYP   NUMBER(1)    not null,
    GUELTAB   DATE,
    VERFALL   DATE,
    BEMERKUNG VARCHAR2(240),
    DC        DATE         not null,
    UC        VARCHAR2(30),
    DM        DATE,
    UM        VARCHAR2(30),
    constraint ZUR_PK
        primary key (RAM_SEQNR, ZEI_SEQNR, ZEI_TYP)
);

comment on column ZU_RAHMEN.RAM_SEQNR is 'Sequenznummer für Rahmen';

comment on column ZU_RAHMEN.ZEI_SEQNR is 'Sequenznummer für Zeichen';

comment on column ZU_RAHMEN.GUELTAB is 'Gültig ab-Datum';

comment on column ZU_RAHMEN.VERFALL is 'Verfalldatum';

comment on column ZU_RAHMEN.BEMERKUNG is 'Bemerkung';

comment on column ZU_RAHMEN.DC is 'Datum der Erstellung';

comment on column ZU_RAHMEN.UC is 'Ersteller des Eintrages';

comment on column ZU_RAHMEN.DM is 'Datum der Mutation';

comment on column ZU_RAHMEN.UM is 'Auslöser der Mutation';

create index ZUR_RAM_FK_I
    on ZU_RAHMEN (RAM_SEQNR);

create index ZUR_ZEI_FK_I
    on ZU_RAHMEN (ZEI_SEQNR, ZEI_TYP);

create table ZU_KMINH
(
    ZEI_SEQNR NUMBER(7)    not null,
    ZEI_TYP   NUMBER(1)    not null,
    INH_SEQNR NUMBER(7)    not null,
    KM_NR     NUMBER(3)    not null,
    GUELTAB   DATE         not null,
    VERFALL   DATE,
    BEMERKUNG VARCHAR2(500),
    DC        DATE         not null,
    UC        VARCHAR2(30) not null,
    DM        DATE,
    UM        VARCHAR2(30),
    constraint ZUK_PK
        primary key (ZEI_SEQNR, ZEI_TYP, INH_SEQNR, KM_NR),
    constraint ZUK_ZEI_FK
        foreign key (ZEI_SEQNR, ZEI_TYP) references ZEICHEN
);

comment on column ZU_KMINH.ZEI_SEQNR is 'Sequenznummer für Zeichen';

comment on column ZU_KMINH.INH_SEQNR is 'Sequenznummer für Person';

comment on column ZU_KMINH.GUELTAB is 'Gültig ab-Datum';

comment on column ZU_KMINH.VERFALL is 'Verfalldatum';

comment on column ZU_KMINH.BEMERKUNG is 'Bemerkung';

comment on column ZU_KMINH.DC is 'Datum der Erstellung';

comment on column ZU_KMINH.UC is 'Ersteller des Eintrages';

comment on column ZU_KMINH.DM is 'Datum der Mutation';

comment on column ZU_KMINH.UM is 'Auslöser der Mutation';

create index ZUK_INH_FK_I
    on ZU_KMINH (INH_SEQNR);

create index ZUK_KM_I
    on ZU_KMINH (KM_NR);

create index ZUK_ZEI_FK_I
    on ZU_KMINH (ZEI_SEQNR, ZEI_TYP);

create index ZEI_BEW_FK_I
    on ZEICHEN (BEW_SEQNR, BEW_TYP);

create index ZEI_INH_FK_I
    on ZEICHEN (INH_SEQNR);
