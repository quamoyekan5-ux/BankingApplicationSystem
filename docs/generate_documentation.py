"""
Generates a complete Word document describing the OLY BANK MVP.

Run with:  python docs/generate_documentation.py

The script only needs python-docx (pip install python-docx). It reads no project
files at runtime so the document is reproducible and does not depend on MySQL.
"""

from pathlib import Path

from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor

# ---------------------------------------------------------------------------
# Theme constants (matched to the Swing application's UiTheme colours)
# ---------------------------------------------------------------------------
NAVY = RGBColor(18, 37, 67)
BLUE = RGBColor(32, 91, 160)
GREEN = RGBColor(27, 132, 79)
GREY = RGBColor(90, 105, 125)

OUT_FILE = Path(__file__).resolve().parent.parent / "OLY_BANK_Project_Documentation.docx"


# ---------------------------------------------------------------------------
# Low-level helpers
# ---------------------------------------------------------------------------
def shade_paragraph(paragraph, fill="F2F4F7"):
    """Applies a solid background colour to a paragraph."""
    p_pr = paragraph._p.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill)
    p_pr.append(shd)


def shade_cell(cell, fill="122543"):
    """Applies a solid background colour to a table cell."""
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell_text(cell, text, bold=False, color=None, size=9):
    """Writes text into a table cell with explicit formatting."""
    cell.text = ""
    paragraph = cell.paragraphs[0]
    paragraph.paragraph_format.space_after = Pt(2)
    paragraph.paragraph_format.space_before = Pt(2)
    run = paragraph.add_run(str(text))
    run.bold = bold
    run.font.name = "Calibri"
    run.font.size = Pt(size)
    if color is not None:
        run.font.color.rgb = color


def add_table(doc, headers, rows, widths=None):
    """Adds a formatted table with a shaded header row."""
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False

    for index, header in enumerate(headers):
        cell = table.rows[0].cells[index]
        set_cell_text(cell, header, bold=True, color=RGBColor(255, 255, 255), size=9)
        shade_cell(cell, "123425")

    for row_values in rows:
        cells = table.add_row().cells
        for index, value in enumerate(row_values):
            set_cell_text(cells[index], value, size=9)

    if widths:
        for row in table.rows:
            for index, width in enumerate(widths):
                row.cells[index].width = Inches(width)

    doc.add_paragraph()
    return table


def add_code(doc, code, caption=None):
    """Adds a syntax-neutral monospaced code block with a light background."""
    if caption:
        cap = doc.add_paragraph()
        run = cap.add_run(caption)
        run.bold = True
        run.font.size = Pt(9)
        run.font.color.rgb = GREY
        cap.paragraph_format.space_after = Pt(2)

    paragraph = doc.add_paragraph()
    paragraph.paragraph_format.left_indent = Inches(0.18)
    paragraph.paragraph_format.right_indent = Inches(0.1)
    paragraph.paragraph_format.space_before = Pt(3)
    paragraph.paragraph_format.space_after = Pt(8)
    paragraph.paragraph_format.line_spacing = 1.0
    shade_paragraph(paragraph)
    run = paragraph.add_run(code.strip("\n"))
    run.font.name = "Consolas"
    run.font.size = Pt(8.5)
    return paragraph


def add_note(doc, text, fill="E8F2EA", color=GREEN):
    """Adds a coloured callout box for tips and warnings."""
    paragraph = doc.add_paragraph()
    paragraph.paragraph_format.left_indent = Inches(0.12)
    paragraph.paragraph_format.right_indent = Inches(0.12)
    paragraph.paragraph_format.space_before = Pt(4)
    paragraph.paragraph_format.space_after = Pt(8)
    shade_paragraph(paragraph, fill)
    run = paragraph.add_run(text)
    run.font.name = "Calibri"
    run.font.size = Pt(10)
    run.italic = True
    run.font.color.rgb = color
    return paragraph


def add_bullets(doc, items, level=0):
    """Adds a list of bullet points."""
    for item in items:
        paragraph = doc.add_paragraph(style="List Bullet")
        paragraph.paragraph_format.left_indent = Inches(0.25 + 0.25 * level)
        paragraph.paragraph_format.space_after = Pt(3)
        run = paragraph.add_run(item)
        run.font.size = Pt(10.5)


def add_numbered(doc, items):
    """Adds a list of numbered steps."""
    for item in items:
        paragraph = doc.add_paragraph(style="List Number")
        paragraph.paragraph_format.left_indent = Inches(0.3)
        paragraph.paragraph_format.space_after = Pt(3)
        run = paragraph.add_run(item)
        run.font.size = Pt(10.5)


def add_body(doc, text, bold_lead=None):
    """Adds a normal body paragraph, optionally with a bold leading phrase."""
    paragraph = doc.add_paragraph()
    paragraph.paragraph_format.space_after = Pt(7)
    paragraph.paragraph_format.line_spacing = 1.12
    if bold_lead:
        lead = paragraph.add_run(bold_lead)
        lead.bold = True
        lead.font.size = Pt(10.5)
    run = paragraph.add_run(text)
    run.font.size = Pt(10.5)
    return paragraph


def heading(doc, text, level=1):
    """Adds a styled heading and returns it."""
    return doc.add_heading(text, level=level)


def page_break(doc):
    """Inserts a manual page break."""
    paragraph = doc.add_paragraph()
    paragraph.add_run().add_break(WD_BREAK.PAGE)


# ---------------------------------------------------------------------------
# Document setup
# ---------------------------------------------------------------------------
def configure_styles(doc):
    """Sets the document-wide fonts and heading colours."""
    normal = doc.styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(10.5)
    normal.paragraph_format.space_after = Pt(6)

    for name, size in (("Heading 1", 17), ("Heading 2", 13), ("Heading 3", 11.5)):
        style = doc.styles[name]
        style.font.name = "Segoe UI"
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = NAVY if name == "Heading 1" else BLUE
        style.paragraph_format.space_before = Pt(14 if name == "Heading 1" else 10)
        style.paragraph_format.space_after = Pt(6)

    section = doc.sections[0]
    section.left_margin = Inches(0.85)
    section.right_margin = Inches(0.85)
    section.top_margin = Inches(0.8)
    section.bottom_margin = Inches(0.8)


def add_footer(doc):
    """Adds a small page-number footer to the section."""
    footer = doc.sections[0].footer
    paragraph = footer.paragraphs[0]
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run("OLY BANK - Group 1 - Project Documentation   |   Page ")
    run.font.size = Pt(8)
    run.font.color.rgb = GREY
    field = OxmlElement("w:fldSimple")
    field.set(qn("w:instr"), "PAGE")
    paragraph._p.append(field)


def build_cover(doc):
    """Builds the title page."""
    spacer = doc.add_paragraph()
    spacer.paragraph_format.space_after = Pt(70)

    title = doc.add_paragraph()
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = title.add_run("OLY BANK")
    run.bold = True
    run.font.name = "Segoe UI"
    run.font.size = Pt(40)
    run.font.color.rgb = NAVY

    subtitle = doc.add_paragraph()
    subtitle.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = subtitle.add_run("Banking Management System")
    run.bold = True
    run.font.name = "Segoe UI"
    run.font.size = Pt(24)
    run.font.color.rgb = BLUE

    doc.add_paragraph()
    tagline = doc.add_paragraph()
    tagline.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = tagline.add_run("Complete Project Documentation")
    run.font.size = Pt(16)
    run.font.color.rgb = GREY

    add_note(
        doc,
        "Academic simulation only - no real money, real bank connection or real customer data is used.",
        fill="FDF2E9",
        color=RGBColor(150, 90, 20),
    )

    spacer = doc.add_paragraph()
    spacer.paragraph_format.space_after = Pt(90)

    details = [
        ("Prepared by", "Group 1"),
        ("Course", "SEN 311 - Object-Oriented Programming using Java"),
        ("Institution project", "Banking Management System (MVP)"),
        ("Date", "26 November 2026"),
        ("Repository", "Local Git repository - BankingManagementSystem"),
    ]
    table = doc.add_table(rows=0, cols=2)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    for label, value in details:
        cells = table.add_row().cells
        set_cell_text(cells[0], label, bold=True, color=NAVY, size=10)
        set_cell_text(cells[1], value, size=10)
        cells[0].width = Inches(1.6)
        cells[1].width = Inches(4.4)

    page_break(doc)


def build_toc(doc):
    """Builds a simple, always-visible manual table of contents."""
    heading(doc, "Table of Contents", 1)
    sections = [
        ("1.", "Introduction"),
        ("2.", "Requirements Analysis"),
        ("3.", "Technology Stack and Tools"),
        ("4.", "System Architecture"),
        ("5.", "Database Design"),
        ("6.", "Implementation Details"),
        ("7.", "Security Implementation"),
        ("8.", "Build, Run and Configuration Guide"),
        ("9.", "Testing and Verification"),
        ("10.", "Git History and Development Process"),
        ("11.", "Challenges and Solutions"),
        ("12.", "Summary and Conclusion"),
        ("A.", "Appendix A - Complete Source File Listing"),
        ("B.", "Appendix B - Key Code Snippets Explained"),
        ("C.", "Appendix C - Glossary for New Java Developers"),
    ]
    for number, title in sections:
        paragraph = doc.add_paragraph()
        paragraph.paragraph_format.left_indent = Inches(0.35)
        paragraph.paragraph_format.space_after = Pt(4)
        run = paragraph.add_run(f"{number}  {title}")
        run.font.size = Pt(11)
        run.font.color.rgb = NAVY if number[0].isdigit() else BLUE
        run.bold = True

    add_note(
        doc,
        "Each numbered section begins on a new page so the printed document is easy to navigate.",
        fill="F2F4F7",
        color=GREY,
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 1. Introduction
# ---------------------------------------------------------------------------
def section_1(doc):
    heading(doc, "1. Introduction", 1)

    heading(doc, "1.1 Project purpose", 2)
    add_body(
        doc,
        "OLY BANK is a desktop banking management application built by Group 1 for the "
        "SEN 311 Object-Oriented Programming using Java coursework. The goal was to turn "
        "the supplied Product Requirements Document (PRD) and system architecture notes "
        "into a working Minimum Viable Product (MVP) that demonstrates both Java "
        "programming skill and sound software design.",
    )
    add_body(
        doc,
        "The application lets a customer open an account, log in, check a balance, deposit, "
        "withdraw, transfer money to another OLY BANK account, review transaction history, "
        "update a profile and change a PIN. A separate administrator area can list and "
        "search customers, enable or disable accounts, review all transactions and edit "
        "customer contact details.",
    )

    heading(doc, "1.2 Scope boundaries", 2)
    add_body(
        doc,
        "The project is deliberately a simulation. The following items are out of scope and "
        "were not implemented:",
    )
    add_bullets(
        doc,
        [
            "Real money movement, payment gateways or ATM hardware integration.",
            "Loans, credit scoring, interest calculation, cheques and card issuing.",
            "Real customer records, KYC documents or regulatory reporting.",
            "A web or mobile front end; the MVP is a Java Swing desktop application.",
            "Multiple branches, multi-currency accounts or external bank transfers.",
        ],
    )
    add_note(
        doc,
        "Deposits are recorded as simulated ledger entries. They do not contact any external "
        "financial system and no value is transferred in the real world.",
    )

    heading(doc, "1.3 Purpose and audience of this document", 2)
    add_body(
        doc,
        "This document explains everything that was built, why each design decision was "
        "made and how the pieces fit together. It is written in plain language for group "
        "members who are still learning Java, while still containing the technical detail "
        "needed by a lecturer or marker. Code snippets are included with explanations "
        "rather than presented as unexplained walls of text.",
    )

    heading(doc, "1.4 Source documents", 2)
    add_table(
        doc,
        ["Source", "How it was used"],
        [
            ["JAVA BANKING APPLICATION.docx", "PRD: functional and non-functional requirements, actor journeys, validation rules."],
            ["OLY_BANK_System_Architecture.pdf", "Package/class names and layered architecture. Diagram boxes are images, so captions and text notes were used."],
            ["SEN 311.pdf", "Coursework context and OOP/design expectations; it guided rather than limited the implementation."],
        ],
        widths=[2.4, 4.4],
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 2. Requirements
# ---------------------------------------------------------------------------
def section_2(doc):
    heading(doc, "2. Requirements Analysis", 1)

    heading(doc, "2.1 Functional requirements", 2)
    add_body(
        doc,
        "The PRD describes two actors: a Customer and an Administrator. Every requirement "
        "below was implemented and mapped to a concrete service method, so it is possible "
        "to trace a requirement from the document to the code.",
    )
    add_table(
        doc,
        ["ID", "Requirement", "Implemented by"],
        [
            ["FR01", "Customer registration with personal details and PIN", "RegistrationService.register"],
            ["FR02", "System-generated unique account number", "AccountNumberGenerator + AccountDao.exists"],
            ["FR03", "Customer login with account number and PIN", "AuthService.loginCustomer"],
            ["FR04", "Administrator login with username and password", "AuthService.loginAdmin"],
            ["FR05", "Dashboard with balance inquiry", "BankingService.getDashboard"],
            ["FR06", "Deposit money", "BankingService.deposit"],
            ["FR07", "Withdraw money with PIN confirmation", "BankingService.withdraw"],
            ["FR08", "Internal transfer between bank accounts", "TransferService.transfer"],
            ["FR09", "Customer transaction history", "TransactionService.getCustomerHistory"],
            ["FR10", "Customer profile update", "BankingService.updateProfile"],
            ["FR11", "PIN change and logout", "BankingService.changePin / AuthService.logout"],
            ["AFR01", "Admin customer list", "AdminService.listCustomers"],
            ["AFR02", "Admin customer search", "AdminService.searchCustomers"],
            ["AFR03", "Admin account status management", "AdminService.setAccountStatus"],
            ["AFR04", "Admin transaction review", "TransactionService.getAllTransactions"],
            ["AFR05", "Admin customer profile editing", "AdminService.updateCustomerProfile"],
        ],
        widths=[0.65, 3.35, 2.8],
    )

    heading(doc, "2.2 Non-functional requirements", 2)
    add_table(
        doc,
        ["ID", "Requirement", "How it was satisfied"],
        [
            ["NFR-01", "Correct money handling", "BigDecimal in Java, DECIMAL(15,2) in MySQL, scale validated at input."],
            ["NFR-02", "Role-based access", "ServiceGuard checks customer ownership and admin sessions before data access."],
            ["NFR-03", "Atomic financial operations", "Single JDBC transaction per deposit/withdrawal/transfer with commit and rollback."],
            ["NFR-04", "Credential protection", "PBKDF2-HMAC-SHA256 with a random salt and 120,000 iterations; no plain-text storage."],
            ["NFR-05", "Safe SQL", "Prepared statements and try-with-resources in every DAO method."],
            ["NFR-06", "Graceful errors", "Checked BankingException subclasses carry friendly messages; SQL details are logged, not shown."],
            ["NFR-07", "Layered architecture", "Model, DAO, Service and UI packages with no business logic inside event handlers."],
            ["NFR-08", "Simulation safety", "Explicit banners and README note stating no real money is moved."],
        ],
        widths=[0.7, 1.85, 4.25],
    )

    heading(doc, "2.3 Technology constraints", 2)
    add_bullets(
        doc,
        [
            "The implementation language must be Java.",
            "The database must be MySQL and Java must communicate with it through JDBC.",
            "The user interface must use Java AWT/Swing.",
            "Maven must be the build manager and the project must open in NetBeans.",
            "The architecture must separate the model, service, data-access and UI concerns.",
        ],
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 3. Technology
# ---------------------------------------------------------------------------
def section_3(doc):
    heading(doc, "3. Technology Stack and Tools", 1)

    add_table(
        doc,
        ["Technology", "Version used", "Why it was chosen"],
        [
            ["Java", "JDK 27", "Required language; modern JDK includes PBKDF2 and BigDecimal in the standard library."],
            ["Swing / AWT", "JDK built-in", "Required desktop UI toolkit; no extra download and works in NetBeans."],
            ["JDBC", "JDK built-in", "Required database API; gives full control over transactions and prepared statements."],
            ["MySQL", "26.7 server", "Required database; DECIMAL gives exact money storage."],
            ["MySQL Connector/J", "26.10.0", "Official JDBC driver, added as a Maven dependency."],
            ["Maven", "3.9.9 (NetBeans-bundled also works)", "Dependency management, test runner and shaded runnable jar."],
            ["JUnit", "5.14.4", "Unit tests for validation, hashing, generators and the account hierarchy."],
            ["Git", "local repository", "Feature-by-feature commits with clear messages for the group."],
            ["NetBeans", "IDE", "The required IDE; opens the folder directly as a Maven project."],
        ],
        widths=[1.25, 1.55, 4.0],
    )

    heading(doc, "3.1 Maven configuration (pom.xml)", 2)
    add_body(
        doc,
        "The POM declares the compiler release, the MySQL driver, JUnit and two build "
        "plugins. The shade plugin is the important one for the group: it copies every "
        "runtime dependency into a single JAR so the application can be started with one "
        "command instead of assembling a classpath by hand.",
    )
    add_code(
        doc,
        r"""
<dependencies>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>26.10.0</version>
    </dependency>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.14.4</version>
        <scope>test</scope>
    </dependency>
</dependencies>
""",
        caption="Key Maven dependencies",
    )
    add_body(
        doc,
        "The exec plugin supports `mvn exec:java` for quick development runs, and the "
        "shade plugin sets the Main-Class in the manifest and bundles the MySQL driver.",
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 4. Architecture
# ---------------------------------------------------------------------------
def section_4(doc):
    heading(doc, "4. System Architecture", 1)

    heading(doc, "4.1 Layered design", 2)
    add_body(
        doc,
        "The application follows a classic four-layer design. Each layer only talks to the "
        "layer directly below it. This means a Swing button never writes SQL and a DAO "
        "never decides business rules.",
    )
    add_code(
        doc,
        r"""
+---------------------------------------------------------------+
|  UI LAYER        WelcomeFrame, dashboards, dialogs             |
|  (Swing)         Reads form input, calls services, shows result|
+---------------------------------------------------------------+
                            |
                            v
+---------------------------------------------------------------+
|  SERVICE LAYER   Auth, Registration, Banking, Transfer,        |
|                  Transaction, Admin services                  |
|                  Validation, permissions, transactions, DTOs  |
+---------------------------------------------------------------+
                            |
                            v
+---------------------------------------------------------------+
|  DAO LAYER       Interfaces + Jdbc* implementations            |
|                  PreparedStatement, row mapping, SQL only here|
+---------------------------------------------------------------+
                            |
                            v
+---------------------------------------------------------------+
|  MODEL LAYER     Customer, Admin, Account hierarchy,           |
|                  Transaction, Transfer, sessions, enums        |
+---------------------------------------------------------------+
                            |
                            v
                    MySQL database
""",
        caption="Layered architecture of the MVP",
    )

    heading(doc, "4.2 Package structure", 2)
    add_code(
        doc,
        r"""
com.groupone.bankingmanagementsystem
|-- BankingManagementSystem.java   application entry point
|-- model/                         domain objects, enums, sessions
|-- dao/                           data-access interfaces
|   `-- jdbc/                      JDBC implementations
|-- service/                       business rules and transactions
|   |-- dto/                       UI/service data carriers
|   `-- exception/                 user-safe checked exceptions
|-- ui/                            frames, dashboards, dialogs
|   `-- dialogs/                   modal operation forms
`-- util/                          config, hashing, validation, generators
""",
        caption="Source package tree",
    )

    heading(doc, "4.3 Example data flow: clicking Deposit", 2)
    add_numbered(
        doc,
        [
            "The user types 50000 into DepositDialog and presses the Deposit button.",
            "The dialog calls BankingService.deposit(session, amountText, description).",
            "The service validates the amount with InputValidator, opens a JDBC connection and turns auto-commit off.",
            "The service locks the account row with SELECT ... FOR UPDATE through AccountDao.",
            "The new balance is written with AccountDao.updateBalance, then a ledger row is written with TransactionDao.insert.",
            "The service calls commit(); if anything fails, rollbackQuietly() reverses the work.",
            "A Receipt DTO is returned to the dialog, which displays reference, amount and new balance.",
            "The dashboard reloads fresh data so the displayed balance matches the database.",
        ],
    )

    heading(doc, "4.4 Object-oriented concepts in the code", 2)
    add_body(doc, "Encapsulation", bold_lead="Encapsulation. ")
    add_body(
        doc,
        "Fields are private and changed through controlled methods. For example, an "
        "Account balance cannot be set directly from the UI; credit() and debit() are the "
        "only ways to change it, and debit() refuses an overdraft.",
    )
    add_body(doc, "Inheritance", bold_lead="Inheritance. ")
    add_body(
        doc,
        "Account is an abstract base class. SavingsAccount and CurrentAccount extend it "
        "and add their own product descriptions and cheque-book support.",
    )
    add_code(
        doc,
        r"""
public abstract class Account {
    private BigDecimal balance;

    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (!hasSufficientFunds(amount)) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        balance = balance.subtract(amount);
    }
}

public final class SavingsAccount extends Account {
    @Override
    public String getProductDescription() {
        return "Savings Account - simple deposits and withdrawals";
    }
}
""",
        caption="Simplified extract from the account hierarchy",
    )
    add_body(doc, "Polymorphism", bold_lead="Polymorphism. ")
    add_body(
        doc,
        "AccountFactory.create(type, ...) returns an Account reference that may point to a "
        "SavingsAccount or a CurrentAccount. Callers use the same methods regardless of the "
        "concrete object. The UI calls getProductDescription() without checking the type.",
    )
    add_body(doc, "Abstraction", bold_lead="Abstraction. ")
    add_body(
        doc,
        "Services depend on DAO interfaces such as AccountDao, not on the JDBC classes. "
        "This hides SQL details and also makes unit testing possible with fake DAOs.",
    )

    heading(doc, "4.5 Important design decisions", 2)
    add_table(
        doc,
        ["Decision", "Reason"],
        [
            ["BigDecimal everywhere for money", "double/float introduce rounding errors; DECIMAL in MySQL matches BigDecimal exactly."],
            ["DTOs between service and UI", "Keeps database entities out of Swing components and gives the UI exactly the data it needs."],
            ["Checked BankingException hierarchy", "Forces the UI to handle errors; messages are safe to show to users."],
            ["In-memory session objects", "A desktop MVP has no web server, so logout simply discards the session object."],
            ["Multiple accounts per customer supported", "Schema allows growth; registration creates one account for the MVP."],
            ["Stable row-lock order for transfers", "Locking accounts in account-number order prevents deadlocks between opposite transfers."],
        ],
        widths=[2.35, 4.45],
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 5. Database
# ---------------------------------------------------------------------------
def section_5(doc):
    heading(doc, "5. Database Design", 1)

    heading(doc, "5.1 Schema overview", 2)
    add_body(
        doc,
        "The database is named banking_management_system. It contains eight tables. "
        "Customer identity, credentials and accounts are separated so that a PIN hash is "
        "never mixed with profile data, and a customer can later own more than one account.",
    )
    add_code(
        doc,
        r"""
customers (1) ---------- (1..N) accounts
customers (1) ---------- (1) customer_credentials

admins (1) ------------- (1) admin_credentials
admins (1) ------------- (1..N) account_status_changes
accounts (1) ----------- (1..N) account_status_changes

accounts (1) ----------- (0..N) transactions
accounts (1) ----------- (0..N) transfers [sender side]
accounts (1) ----------- (0..N) transfers [recipient side]
""",
        caption="Relationships between the eight tables",
    )

    heading(doc, "5.2 Table details", 2)
    add_table(
        doc,
        ["Table", "Important columns", "Purpose"],
        [
            ["customers", "customer_id (PK), first_name, last_name, phone (unique), email (unique), address, date_of_birth, gender, occupation, created_at", "Customer profile data."],
            ["accounts", "account_id (PK), account_number (unique), customer_id (FK), type, balance DECIMAL(15,2), status, created_at", "One bank account with an exact decimal balance."],
            ["customer_credentials", "customer_id (PK/FK), password_hash VARCHAR(255)", "Salted PBKDF2 PIN hash, separated from profile data."],
            ["admins", "admin_id (PK), username (unique), full_name, created_at", "Administrator identity."],
            ["admin_credentials", "admin_id (PK/FK), password_hash VARCHAR(255)", "Salted PBKDF2 administrator password hash."],
            ["transactions", "transaction_id (PK), reference (unique), account_id (FK), type, amount DECIMAL, balance_after DECIMAL, status, related_account_number, description, created_at", "Double-entry-style ledger for every operation."],
            ["transfers", "transfer_id (PK), reference (unique), sender_account_id (FK), recipient_account_id (FK), amount DECIMAL, status, created_at", "Groups the two ledger rows of one transfer."],
            ["account_status_changes", "change_id (PK), account_id (FK), admin_id (FK), old_status, new_status, changed_at", "Audit trail for admin enable/disable actions."],
        ],
        widths=[1.35, 3.05, 2.4],
    )

    heading(doc, "5.3 Constraints and indexes", 2)
    add_bullets(
        doc,
        [
            "Primary keys are BIGINT AUTO_INCREMENT; account numbers are separate unique VARCHAR(10) values.",
            "Foreign keys prevent orphan accounts, credentials, ledger rows and audit rows.",
            "CHECK constraints restrict account type, account status, transaction type/status and transfer status to known values.",
            "Indexes on account_number, customer_id, email, phone, account_id + created_at and reference keep login, dashboard and admin queries fast.",
        ],
    )

    heading(doc, "5.4 Seed data and migration", 2)
    add_body(
        doc,
        "database/seed.sql inserts one administrator with username admin and password "
        "Admin@123, hashed with the same PBKDF2 format the application produces. "
        "database/migrations/001_status_audit.sql adds the account_status_changes table for "
        "databases created before the admin audit feature; the main schema file also "
        "contains the table for fresh installs.",
    )
    add_note(
        doc,
        "The schema originally used CREATE INDEX IF NOT EXISTS, which MySQL 26.7 does not "
        "support in that form. It was replaced with a conditional PREPARE/EXECUTE block. "
        "See section 11 for the full list of fixes made during development.",
        fill="FDF2E9",
        color=RGBColor(150, 90, 20),
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 6. Implementation
# ---------------------------------------------------------------------------
def section_6(doc):
    heading(doc, "6. Implementation Details", 1)

    heading(doc, "6.1 Configuration and connection handling", 2)
    add_body(
        doc,
        "DatabaseConfig reads src/main/resources/db.properties first and falls back to the "
        "environment variables DB_URL, DB_USER and DB_PASSWORD. DBConnection exposes a "
        "single getConnection() helper used by every DAO, plus isAvailable() for the "
        "green/red status label on the welcome screen. try-with-resources guarantees that "
        "connections, statements and result sets are closed even when an error occurs.",
    )
    add_code(
        doc,
        r"""
try (Connection connection = DBConnection.getConnection();
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, accountNumber);
    try (ResultSet result = statement.executeQuery()) {
        return result.next() ? Optional.of(result.getString(1)) : Optional.empty();
    }
}
""",
        caption="Typical DAO method: safe resource handling",
    )

    heading(doc, "6.2 Model layer", 2)
    add_table(
        doc,
        ["Class", "Responsibility"],
        [
            ["User / Customer / Admin", "Base user type plus customer and administrator profiles."],
            ["Account (abstract)", "Account number, type, status, balance and controlled credit/debit methods."],
            ["SavingsAccount / CurrentAccount", "Concrete products with different descriptions and features."],
            ["Transaction", "One ledger row: reference, type, amount, balance after, status, counterparty, note, time."],
            ["Transfer", "Header grouping the sender and recipient ledger rows of one transfer."],
            ["CustomerSession / AdminSession", "In-memory proof of a successful login; sessions carry identity and login time."],
            ["Enums", "AccountType, AccountStatus, TransactionType, TransactionStatus - no magic strings."],
        ],
        widths=[1.9, 4.9],
    )

    heading(doc, "6.3 Utility layer", 2)
    add_table(
        doc,
        ["Utility", "Responsibility"],
        [
            ["InputValidator", "Central validation for names, phone, e-mail, PIN, account number, dates and money amounts."],
            ["PasswordHasher", "PBKDF2-HMAC-SHA256 hashing, salting, verification and malformed-hash handling."],
            ["AccountNumberGenerator", "SecureRandom 10-digit numbers with a duplicate-check callback."],
            ["ReferenceGenerator", "Human-readable TXN- and TRF- references using date, time and random digits."],
            ["AccountFactory", "Creates the correct Account subclass from an AccountType."],
            ["MoneyFormatter", "Consistent Naira formatting shared by the UI."],
            ["DBConnection / DatabaseConfig", "Connection factory and configuration loading."],
        ],
        widths=[1.9, 4.9],
    )
    add_body(
        doc,
        "InputValidator accepts user-friendly money text such as ₦50,000.50, removes the "
        "symbol and commas, parses it as BigDecimal, then rejects zero, negative values and "
        "more than two decimal places. This is the first line of defence for every service.",
    )

    heading(doc, "6.4 DAO layer", 2)
    add_body(
        doc,
        "The interfaces declare what data access is needed; the Jdbc* classes implement it "
        "with prepared statements. CustomerDao and AccountDao support transactional overloads "
        "that accept a Connection, so several writes share one commit. Query methods without "
        "a Connection open their own short-lived connection.",
    )
    add_table(
        doc,
        ["DAO", "Main operations"],
        [
            ["CustomerDao", "findById, findByEmail, findByPhone, findAll, search, insert, updateProfile."],
            ["AccountDao", "findByAccountNumber, findByCustomerId, findForUpdate, exists, insert, updateBalance, debitIfSufficient, credit, updateStatus."],
            ["CredentialDao", "findHashByAccountNumber, findHashByCustomerId, insertCustomerHash, updateCustomerHash."],
            ["AdminDao", "findAuthByUsername, insert."],
            ["TransactionDao", "insert, findByAccountId, findAll(limit)."],
            ["TransferDao", "insert transfer header."],
            ["AuditDao", "recordStatusChange inside the admin transaction."],
        ],
        widths=[1.45, 5.35],
    )
    add_body(
        doc,
        "The conditional debit is especially important. The SQL updates the balance only if "
        "the current balance still covers the amount, so a race between two withdrawals "
        "cannot overdraw the account even if both threads read the same starting balance.",
    )
    add_code(
        doc,
        r"""
UPDATE accounts
SET balance = balance - ?
WHERE account_id = ? AND balance >= ?
-- executeUpdate() == 1 means the debit succeeded
""",
        caption="Conditional debit SQL used by withdrawals and transfers",
    )

    heading(doc, "6.5 Service layer", 2)
    add_table(
        doc,
        ["Service", "Public operations and behaviour"],
        [
            ["AuthService", "loginCustomer and loginAdmin validate input, verify hashes and return sessions. Bad account numbers and bad PINs deliberately produce the same message."],
            ["RegistrationService", "register validates the form, checks duplicate e-mail/phone, generates a unique account number, hashes the PIN and inserts customer + account + credential in one transaction."],
            ["BankingService", "getDashboard, deposit, withdraw, changePin, getProfile and updateProfile. Handles locks, funds checks, ledger rows and receipts."],
            ["TransferService", "transfer verifies the PIN, locks both accounts in order, debits and credits, writes two ledger rows and one transfer header, then commits."],
            ["TransactionService", "getCustomerHistory for a customer; getAllTransactions(limit) for an admin."],
            ["AdminService", "listCustomers, searchCustomers, setAccountStatus (with audit row) and updateCustomerProfile."],
            ["ServiceGuard", "requireOwnAccount, requireAdmin and requireActive enforce permissions and account state."],
            ["TransactionSupport", "rollbackQuietly reverses failed work and logs technical detail without leaking it to the UI."],
        ],
        widths=[1.5, 5.3],
    )

    heading(doc, "6.6 Transaction and receipt DTOs", 2)
    add_body(
        doc,
        "RegistrationRequest carries registration form data into the service. Receipt "
        "carries the reference, amount and committed balance back after a deposit or "
        "withdrawal. TransferResult carries the grouping transfer reference plus both "
        "ledger references. DashboardData pairs a fresh customer with a fresh account. "
        "CustomerSummary is one row of the admin table.",
    )

    heading(doc, "6.7 UI layer", 2)
    add_table(
        doc,
        ["Screen", "What it does"],
        [
            ["WelcomeFrame", "Entry menu: Create Account, Customer Login, Admin Login, Exit, plus a live database status footer."],
            ["RegisterFrame", "Registration form with account type, optional date of birth and PIN confirmation; shows the generated number."],
            ["CustomerLoginFrame / AdminLoginFrame", "Credential forms that open the matching dashboard on success."],
            ["CustomerDashboard", "Balance card and eight buttons: balance, deposit, withdraw, transfer, history, profile, PIN change, logout."],
            ["AdminDashboard", "Tabbed view: searchable customer table with enable/disable/edit, and read-only system transaction table."],
            ["Dialogs", "Deposit, Withdrawal, Transfer, ChangePin, Profile, TransactionHistory and AdminCustomerEdit modal forms."],
            ["UiTheme", "Shared colours, fonts, buttons, headers, money/date formatting and screen centring."],
        ],
        widths=[1.85, 4.95],
    )
    add_body(
        doc,
        "Every button handler follows the same simple pattern: read the form, call a "
        "service, catch BankingException and show the friendly message, then reload data. "
        "No SQL and no business rules appear inside these handlers.",
    )

    heading(doc, "6.8 Application entry point", 2)
    add_body(
        doc,
        "BankingManagementSystem.main sets the Nimbus look and feel (falling back safely if "
        "it is unavailable) and uses SwingUtilities.invokeLater to create the welcome "
        "frame on the Swing event-dispatch thread, which keeps the UI thread-safe.",
    )
    add_code(
        doc,
        r"""
SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
""",
        caption="Starting the UI on the event-dispatch thread",
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 7. Security
# ---------------------------------------------------------------------------
def section_7(doc):
    heading(doc, "7. Security Implementation", 1)

    heading(doc, "7.1 PIN and password hashing", 2)
    add_body(
        doc,
        "PINs and administrator passwords are never stored as plain text. PasswordHasher "
        "uses PBKDF2-HMAC-SHA256 with a fresh 16-byte random salt and 120,000 iterations. "
        "The stored string includes the algorithm, iteration count, salt and hash so it is "
        "self-describing:",
    )
    add_code(
        doc,
        r"""
$PBKDF2-HMAC-SHA256$120000$<base64 salt>$<base64 hash>
""",
        caption="Stored credential format",
    )
    add_body(
        doc,
        "During login, the supplied PIN is combined with the stored salt and iterated the "
        "same number of times; only the resulting hash is compared. A wrong PIN fails the "
        "comparison. Malformed stored values return false rather than crashing the login "
        "screen. The demo admin hash in seed.sql was produced by this same class.",
    )

    heading(doc, "7.2 Role-based access", 2)
    add_bullets(
        doc,
        [
            "ServiceGuard.requireOwnAccount compares the requested account number with the logged-in session before any balance or history read.",
            "ServiceGuard.requireAdmin blocks every admin method when the session is null.",
            "ServiceGuard.requireActive stops deposits, withdrawals and transfers on disabled accounts.",
            "Withdrawals and transfers ask for the PIN again even though the user is already logged in - a second factor for money-moving actions.",
        ],
    )

    heading(doc, "7.3 SQL injection and input safety", 2)
    add_body(
        doc,
        "Every SQL statement that contains user input uses a PreparedStatement with ? "
        "placeholders. User text is never concatenated into SQL. try-with-resources closes "
        "all JDBC objects, and InputValidator rejects malformed amounts, e-mails, phone "
        "numbers and dates before the database is touched.",
    )

    heading(doc, "7.4 Error handling", 2)
    add_body(
        doc,
        "Technical exceptions (SQLException) are caught in services and converted into "
        "BankingException objects with short, friendly messages such as \"Unable to "
        "complete the transfer. Please try again.\" The original exception is logged for "
        "development but never rendered in a dialog, so users do not see table names or SQL.",
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 8. Run guide
# ---------------------------------------------------------------------------
def section_8(doc):
    heading(doc, "8. Build, Run and Configuration Guide", 1)

    heading(doc, "8.1 First-time database setup", 2)
    add_numbered(
        doc,
        [
            "Start MySQL and confirm it is listening on port 3306.",
            "Run database/00_create_database.sql as a MySQL account that has CREATE DATABASE permission.",
            "Run database/banking_app_db.sql and database/seed.sql as the application database user.",
            "If the database predates the audit feature, also run database/migrations/001_status_audit.sql.",
            "Copy src/main/resources/db.properties.example to src/main/resources/db.properties and set db.url, db.user and db.password.",
        ],
    )

    heading(doc, "8.2 Configuration options", 2)
    add_table(
        doc,
        ["Option", "Details"],
        [
            ["db.properties", "Ignored by Git. Contains db.url, db.user and db.password for local development."],
            ["Environment variables", "DB_URL, DB_USER and DB_PASSWORD can replace the file, which is useful on another machine."],
            ["Demo administrator", "Username admin, password Admin@123 (created by seed.sql)."],
            ["Customer credentials", "The 10-digit account number shown after registration plus the chosen 4-digit PIN."],
        ],
        widths=[1.7, 5.1],
    )

    heading(doc, "8.3 Build and run commands", 2)
    add_code(
        doc,
        r"""
# Run the unit tests
mvn test

# Build the shaded, runnable jar
mvn clean package

# Start the application from the jar
java -jar target/BankingManagementSystem-1.0-SNAPSHOT.jar

# Quick development run without building a jar
mvn exec:java
""",
        caption="Command-line workflow",
    )
    add_body(
        doc,
        "In NetBeans, choose File > Open Project and select the project folder. NetBeans "
        "recognises it as a Maven project; the Run button starts BankingManagementSystem. "
        "On this machine Maven is not on the PATH, so the local copy at "
        "C:\\Users\\User\\AppData\\Local\\Temp\\opencode\\maven\\apache-maven-3.9.9\\bin\\mvn "
        "was used with MAVEN_OPTS=--enable-native-access=ALL-UNNAMED to reduce JDK warnings.",
    )
    add_note(
        doc,
        "The shaded jar embeds db.properties. Rebuild the jar from a clean checkout before "
        "sharing it, so local credentials are not copied to another machine.",
        fill="FDF2E9",
        color=RGBColor(150, 90, 20),
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 9. Testing
# ---------------------------------------------------------------------------
def section_9(doc):
    heading(doc, "9. Testing and Verification", 1)

    heading(doc, "9.1 Unit tests (JUnit 5)", 2)
    add_body(
        doc,
        "Nineteen unit tests were written for the parts that can be tested without a "
        "database. All pass with `mvn test`.",
    )
    add_table(
        doc,
        ["Test class", "Tests", "What is verified"],
        [
            ["InputValidatorTest", "9", "Phone normalisation, e-mail format, 4-digit PIN, formatted BigDecimal amounts, account numbers, optional ISO dates and rejection of bad values."],
            ["PasswordHasherTest", "4", "Correct PIN verifies, wrong PIN fails, two hashes of the same PIN differ (unique salts), malformed/null hashes fail safely."],
            ["GeneratorTest", "3", "Ten-digit account numbers without leading zero, duplicate skipping through the ExistenceCheck callback, TXN/TRF reference patterns."],
            ["AccountTest", "3", "Factory returns the correct subclass, credit/debit keep the balance consistent, overdraft is rejected."],
        ],
        widths=[1.65, 0.55, 4.6],
    )

    heading(doc, "9.2 End-to-end verification against MySQL", 2)
    add_body(
        doc,
        "A temporary Java harness exercised every service against the real database. "
        "Twenty-five checks passed; the full output is reproduced below.",
    )
    add_code(
        doc,
        r"""
=== OLY BANK end-to-end check ===
[PASS] register sender                        9602007059
[PASS] register recipient                     3700403568
[PASS] reject wrong PIN at login              Invalid account number or PIN.
[PASS] customer login                         9602007059
[PASS] deposit                                balance=50000.00
[PASS] withdrawal                             balance=40000.00
[PASS] reject wrong PIN at withdrawal         Incorrect PIN.
[PASS] reject overdraft                       Insufficient balance.
[PASS] transfer                               sender balance=25000.00
[PASS] reject self-transfer                   You cannot transfer to your own account.
[PASS] customer history                       rows=3
[PASS] recipient login                        3700403568
[PASS] recipient credited                     balance=15000.00
[PASS] admin login                            admin
[PASS] admin customer list                    rows=2
[PASS] admin customer search                  rows=1
[PASS] admin transaction review               rows=4
[PASS] admin disable                          DISABLED
[PASS] reject login on disabled account       This account is disabled. Contact an administrator.
[PASS] admin enable                           ACTIVE
[PASS] admin profile update                   ok
[PASS] PIN change and login                   9602007059
[PASS] reject old PIN after change            Invalid account number or PIN.
[PASS] customer profile update                10 My Street
[PASS] reject duplicate email registration    That email is already registered.
=== 25 passed, 0 failed ===
""",
        caption="End-to-end test output",
    )
    add_body(
        doc,
        "The harness covered both happy paths and negative cases. After the run, the test "
        "customer and transaction records were deleted so the delivered database contains "
        "only the demo administrator.",
    )

    heading(doc, "9.3 Build artefact verification", 2)
    add_bullets(
        doc,
        [
            "`mvn clean test package` completes with BUILD SUCCESS from a clean target directory.",
            "The manifest of target/BankingManagementSystem-1.0-SNAPSHOT.jar declares Main-Class: com.groupone.bankingmanagementsystem.BankingManagementSystem.",
            "The jar contains the application classes, db.properties and com/mysql/cj/jdbc/Driver.class, so `java -jar` needs no external classpath.",
        ],
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 10. Git history
# ---------------------------------------------------------------------------
def section_10(doc):
    heading(doc, "10. Git History and Development Process", 1)
    add_body(
        doc,
        "A Git repository was initialised inside the project folder (the parent folder is "
        "a different repository). Work was committed one feature at a time so every stage "
        "can be inspected or reverted independently.",
    )
    add_table(
        doc,
        ["Commit", "Message", "Contents"],
        [
            ["2e2c9b1", "chore: set up Maven project, dependencies and repo scaffolding", "Maven POM, .gitignore, README, entry class."],
            ["28a9ad6", "feat(db): add MySQL schema, seed data and JDBC configuration", "SQL schema, seed, config loader and connection helper."],
            ["4817664", "feat(model): add domain classes, account hierarchy and validation utilities", "Model classes, enums, hashing, validators, generators, factory."],
            ["a388648", "feat(dao): add JDBC data-access classes with prepared statements", "All DAO interfaces and JDBC implementations."],
            ["bb9d24b", "feat(service): add registration, auth, banking, transfer and admin rules", "Business layer, DTOs, exceptions and status-change migration."],
            ["0122fa2", "feat(ui): build Swing welcome, customer and admin screens", "All frames, dashboards, dialogs and the wired entry point."],
            ["910e4f2", "feat(test): add audit DAO and unit tests for core rules", "Audit DAO plus 19 JUnit tests."],
            ["deb7886", "docs: document the completed MVP, demo login and verification", "Finished README with run instructions and verification summary."],
            ["fd970e8", "fix(ui): exit cleanly when a window is closed", "Window close behaviour changed to EXIT_ON_CLOSE."],
        ],
        widths=[0.85, 3.0, 2.95],
    )
    add_body(
        doc,
        "No remote was configured; all commits are local. The working tree is clean at the "
        "end of the project.",
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 11. Challenges
# ---------------------------------------------------------------------------
def section_11(doc):
    heading(doc, "11. Challenges and Solutions", 1)
    add_table(
        doc,
        ["Problem encountered", "Fix applied"],
        [
            ["MySQL rejected CREATE INDEX IF NOT EXISTS with error 1064.", "Replaced it with a conditional PREPARE/EXECUTE block so the schema can be re-run safely."],
            ["PasswordHasher had an overlapping multi-catch (NumberFormatException is a subclass of IllegalArgumentException).", "Removed the overlapping catch and handled the broader exception once."],
            ["PasswordHasher.hash() did not declare checked exceptions used inside it.", "Wrapped key-factory exceptions in an unchecked wrapper and kept verify() fail-safe."],
            ["Services called methods that throw SQLException from methods that only declare BankingException.", "Added verifyPinForUser wrappers that convert SQLException into a friendly BankingException."],
            ["RegistrationService caught a BankingException that its inner block could not throw.", "Removed the unreachable catch so the code compiles cleanly."],
            ["A test expected +234 phone formatting but InputValidator normalises to 11 local digits.", "Changed the test to use a realistic local-format phone number."],
            ["CustomerDashboard added a footer to BorderLayout.PAGE_END after the buttons were already there.", "Wrapped buttons and footer in one bottom panel with its own BorderLayout."],
            ["AdminDashboard used fragile component indexing to find the selected table row.", "Stored a direct customerTable field and used convertRowIndexToModel."],
            ["Transaction has no getAccountNumber(), so the admin table showed an internal ID.", "Labelled the column as Account # and used getAccountId()."],
            ["Child windows could be closed leaving no visible window but a running process.", "Changed close operation to EXIT_ON_CLOSE on every frame."],
            ["PDF architecture diagrams are image-based and could not be read as text.", "Used the extracted captions and detailed class/package/ERD notes from the same documents; stated this limitation in the README."],
        ],
        widths=[3.25, 3.55],
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# 12. Conclusion
# ---------------------------------------------------------------------------
def section_12(doc):
    heading(doc, "12. Summary and Conclusion", 1)
    add_body(
        doc,
        "The OLY BANK MVP delivers every feature requested in the PRD: customer "
        "registration with generated account numbers, customer and administrator login, a "
        "customer dashboard with balance inquiry, deposit, withdrawal, transfer, history, "
        "profile update, PIN change and logout, and an administrator dashboard with "
        "customer search, status management, profile editing and transaction review.",
    )
    add_body(
        doc,
        "The implementation uses the required technologies - Java, Swing, JDBC, MySQL and "
        "Maven - and keeps business rules out of the UI through a clean Model/DAO/Service/UI "
        "split. Money uses BigDecimal and DECIMAL, credentials are salted PBKDF2 hashes, "
        "financial operations are transactional, and access is role-checked in the service "
        "layer. The code is documented with Javadoc and explanatory comments to help group "
        "members who are new to Java.",
    )
    add_body(
        doc,
        "Verification is complete: 19 unit tests and 25 live-database checks pass, the "
        "shaded jar builds and declares the correct main class, and the database has been "
        "cleaned of test records. The repository contains nine feature commits with a clean "
        "working tree.",
    )
    add_note(
        doc,
        "Remember: this is an academic simulation. No real money moves, no external bank is "
        "contacted, and all data is local test data.",
    )
    page_break(doc)


# ---------------------------------------------------------------------------
# Appendices
# ---------------------------------------------------------------------------
def appendix_a(doc):
    heading(doc, "Appendix A - Complete Source File Listing", 1)
    add_code(
        doc,
        r"""
BankingManagementSystem/
|-- pom.xml
|-- README.md
|-- .gitignore
|-- database/
|   |-- 00_create_database.sql
|   |-- banking_app_db.sql
|   |-- seed.sql
|   `-- migrations/001_status_audit.sql
|-- docs/
|   |-- generate_documentation.py
|   `-- OLY_BANK_Project_Documentation.docx
`-- src/
    |-- main/
    |   |-- resources/
    |   |   |-- db.properties.example   (tracked)
    |   |   `-- db.properties           (local, ignored)
    |   `-- java/com/groupone/bankingmanagementsystem/
    |       |-- BankingManagementSystem.java
    |       |-- model/
    |       |   |-- User.java, Customer.java, Admin.java
    |       |   |-- Account.java, SavingsAccount.java, CurrentAccount.java
    |       |   |-- Transaction.java, Transfer.java
    |       |   |-- CustomerSession.java, AdminSession.java
    |       |   `-- AccountType.java, AccountStatus.java,
    |       |       TransactionType.java, TransactionStatus.java
    |       |-- dao/
    |       |   |-- CustomerDao.java, AccountDao.java, CredentialDao.java
    |       |   |-- AdminDao.java, AdminAuth.java, AuditDao.java
    |       |   |-- TransactionDao.java, TransferDao.java
    |       |   `-- jdbc/
    |       |       |-- JdbcCustomerDao.java, JdbcAccountDao.java
    |       |       |-- JdbcCredentialDao.java, JdbcAdminDao.java
    |       |       |-- JdbcTransactionDao.java, JdbcTransferDao.java
    |       |       `-- JdbcAuditDao.java
    |       |-- service/
    |       |   |-- AuthService.java, RegistrationService.java
    |       |   |-- BankingService.java, TransferService.java
    |       |   |-- TransactionService.java, AdminService.java
    |       |   |-- ServiceGuard.java, TransactionSupport.java
    |       |   |-- dto/
    |       |   |   |-- RegistrationRequest.java, Receipt.java
    |       |   |   `-- TransferResult.java, DashboardData.java, CustomerSummary.java
    |       |   `-- exception/
    |       |       |-- BankingException.java, ValidationException.java
    |       |       |-- AuthenticationException.java, NotFoundException.java
    |       |       `-- InsufficientFundsException.java
    |       |-- ui/
    |       |   |-- UiTheme.java, WelcomeFrame.java, RegisterFrame.java
    |       |   |-- CustomerLoginFrame.java, AdminLoginFrame.java
    |       |   |-- CustomerDashboard.java, AdminDashboard.java
    |       |   `-- dialogs/
    |       |       |-- ReceiptDialog.java, DepositDialog.java
    |       |       |-- WithdrawalDialog.java, TransferDialog.java
    |       |       |-- ChangePinDialog.java, ProfileDialog.java
    |       |       |-- TransactionHistoryDialog.java
    |       |       `-- AdminCustomerEditDialog.java
    |       `-- util/
    |           |-- DBConnection.java, DatabaseConfig.java
    |           |-- PasswordHasher.java, InputValidator.java
    |           |-- AccountNumberGenerator.java, ReferenceGenerator.java
    |           |-- AccountFactory.java, MoneyFormatter.java
    `-- test/java/com/groupone/bankingmanagementsystem/
        |-- model/AccountTest.java
        `-- util/InputValidatorTest.java, PasswordHasherTest.java, GeneratorTest.java
""",
        caption="Complete project tree",
    )
    page_break(doc)


def appendix_b(doc):
    heading(doc, "Appendix B - Key Code Snippets Explained", 1)

    heading(doc, "B.1 Atomic transfer (simplified)", 2)
    add_code(
        doc,
        r"""
connection.setAutoCommit(false);
try {
    Account sender = accountDao.findForUpdate(connection, senderNumber).orElseThrow(...);
    Account receiver = accountDao.findForUpdate(connection, recipientNumber).orElseThrow(...);

    accountDao.debitIfSufficient(connection, sender.getAccountId(), amount);
    accountDao.credit(connection, receiver.getAccountId(), amount);
    transactionDao.insert(connection, debitLedgerRow);
    transactionDao.insert(connection, creditLedgerRow);
    transferDao.insert(connection, transferHeader);

    connection.commit();          // everything becomes visible together
} catch (BankingException | SQLException failure) {
    TransactionSupport.rollbackQuietly(connection, failure);
    throw new BankingException("Unable to complete the transfer. Please try again.", failure);
}
""",
    )
    add_body(
        doc,
        "Explanation: auto-commit is switched off so several writes form one unit of work. "
        "FOR UPDATE locks the two account rows until commit. If any step fails, rollback "
        "removes all partial writes; the user never sees a debited sender with an "
        "uncredited recipient.",
    )

    heading(doc, "B.2 Checking a PIN", 2)
    add_code(
        doc,
        r"""
String storedHash = credentialDao.findHashByCustomerId(customerId)
        .orElseThrow(() -> new AuthenticationException("PIN could not be verified."));
if (!PasswordHasher.verify(pin, storedHash)) {
    throw new AuthenticationException("Incorrect PIN.");
}
""",
    )
    add_body(
        doc,
        "Explanation: the raw PIN is never compared with a stored value. verify() repeats "
        "the PBKDF2 derivation using the salt embedded in storedHash and compares the "
        "resulting bytes.",
    )

    heading(doc, "B.3 Preventing cross-customer access", 2)
    add_code(
        doc,
        r"""
public static void requireOwnAccount(CustomerSession session, String accountNumber)
        throws AuthenticationException, ValidationException {
    if (session == null) {
        throw new AuthenticationException("Please log in first.");
    }
    if (!session.owns(accountNumber)) {
        throw new ValidationException("You can access only your own account.");
    }
}
""",
    )
    add_body(
        doc,
        "Explanation: the check lives in the service layer, not in a single button. Every "
        "customer operation calls it, so a user cannot request another account's data by "
        "typing a different number.",
    )
    page_break(doc)


def appendix_c(doc):
    heading(doc, "Appendix C - Glossary for New Java Developers", 1)
    add_table(
        doc,
        ["Term", "Plain-language meaning"],
        [
            ["DAO", "Data Access Object: a class whose only job is reading and writing database rows."],
            ["DTO", "Data Transfer Object: a simple carrier used to pass data between layers."],
            ["JDBC", "The Java API for talking to a relational database."],
            ["PreparedStatement", "A SQL statement with ? placeholders; safer and faster than building SQL with string concatenation."],
            ["Transaction", "A group of database writes that either all succeed together or are all undone together."],
            ["Commit / rollback", "Commit saves a transaction permanently; rollback undoes it."],
            ["FOR UPDATE", "A SQL clause that locks selected rows until the transaction finishes."],
            ["BigDecimal", "Java's exact decimal number type; the correct choice for money."],
            ["Salt", "Random data mixed into a password before hashing so identical PINs produce different hashes."],
            ["PBKDF2", "A slow hashing algorithm that makes brute-force guessing expensive."],
            ["Inheritance", "A class reusing and extending another class's fields and methods."],
            ["Polymorphism", "Calling the same method on different objects and getting each object's own behaviour."],
            ["Encapsulation", "Keeping fields private and exposing controlled methods to change them."],
            ["Javadoc", "Comments written as /** ... */ that describe classes and methods for other developers."],
            ["Maven", "A build tool that downloads libraries, runs tests and packages the application."],
        ],
        widths=[1.5, 5.3],
    )
    add_note(
        doc,
        "End of documentation. Generated with Python and python-docx from the completed "
        "project on 26 November 2026.",
        fill="F2F4F7",
        color=GREY,
    )


# ---------------------------------------------------------------------------
# Entry point
# ---------------------------------------------------------------------------
def main():
    doc = Document()
    configure_styles(doc)
    add_footer(doc)

    build_cover(doc)
    build_toc(doc)

    section_1(doc)
    section_2(doc)
    section_3(doc)
    section_4(doc)
    section_5(doc)
    section_6(doc)
    section_7(doc)
    section_8(doc)
    section_9(doc)
    section_10(doc)
    section_11(doc)
    section_12(doc)

    appendix_a(doc)
    appendix_b(doc)
    appendix_c(doc)

    doc.save(OUT_FILE)
    print(f"Saved: {OUT_FILE}")


if __name__ == "__main__":
    main()
