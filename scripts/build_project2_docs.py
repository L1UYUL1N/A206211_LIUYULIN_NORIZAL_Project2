from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ROOT = Path(r"E:\TTTM2213\A206211_LIUYULIN_NORIZAL_Project2")
SHOTS = ROOT / "screenshots"
INK = RGBColor(0x11, 0x11, 0x14)
BODY = RGBColor(0x33, 0x33, 0x38)
MUTED = RGBColor(0x6B, 0x6B, 0x74)
ORANGE = RGBColor(0xE8, 0x62, 0x24)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)


def shade(cell, fill):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill)
    tcPr.append(shd)


def no_borders(table):
    tblPr = table._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        el = OxmlElement(f"w:{edge}")
        el.set(qn("w:val"), "nil")
        borders.append(el)
    tblPr.append(borders)


def margins(table, top=55, bottom=55, left=70, right=70):
    tblPr = table._tbl.tblPr
    mar = OxmlElement("w:tblCellMar")
    for side, value in (("top", top), ("left", left), ("bottom", bottom), ("right", right)):
        node = OxmlElement(f"w:{side}")
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")
        mar.append(node)
    tblPr.append(mar)


def p(doc, text="", size=10.2, color=BODY, bold=False, italic=False,
      before=0, after=6, line=1.15, align=None):
    para = doc.add_paragraph()
    para.paragraph_format.space_before = Pt(before)
    para.paragraph_format.space_after = Pt(after)
    para.paragraph_format.line_spacing = line
    if align is not None:
        para.alignment = align
    r = para.add_run(text)
    r.font.size = Pt(size)
    r.font.color.rgb = color
    r.bold = bold
    r.italic = italic
    r.font.name = "Segoe UI"
    return para


def lead(doc, label, text, size=10.2):
    para = doc.add_paragraph()
    para.paragraph_format.space_before = Pt(2)
    para.paragraph_format.space_after = Pt(6)
    para.paragraph_format.line_spacing = 1.15
    r = para.add_run(label)
    r.bold = True
    r.font.size = Pt(size)
    r.font.color.rgb = ORANGE
    r.font.name = "Segoe UI"
    r = para.add_run(text)
    r.font.size = Pt(size)
    r.font.color.rgb = BODY
    r.font.name = "Segoe UI"
    return para


def heading(doc, text, size=13, before=9, after=3):
    para = doc.add_paragraph()
    para.paragraph_format.space_before = Pt(before)
    para.paragraph_format.space_after = Pt(after)
    r = para.add_run(text)
    r.bold = True
    r.font.size = Pt(size)
    r.font.color.rgb = ORANGE
    r.font.name = "Segoe UI"
    return para


def bullet(doc, text):
    para = doc.add_paragraph(style="List Bullet")
    para.paragraph_format.space_after = Pt(2)
    para.paragraph_format.line_spacing = 1.1
    r = para.add_run(text)
    r.font.size = Pt(9.7)
    r.font.color.rgb = BODY
    r.font.name = "Segoe UI"


def banner(doc, title, subtitle):
    table = doc.add_table(rows=1, cols=1)
    no_borders(table)
    c = table.rows[0].cells[0]
    shade(c, "111114")
    p0 = c.paragraphs[0]
    p0.paragraph_format.space_before = Pt(12)
    p0.paragraph_format.space_after = Pt(2)
    r = p0.add_run(title)
    r.bold = True
    r.font.size = Pt(24)
    r.font.color.rgb = WHITE
    r.font.name = "Segoe UI"
    p1 = c.add_paragraph()
    p1.paragraph_format.space_after = Pt(11)
    r = p1.add_run(subtitle)
    r.font.size = Pt(10.5)
    r.font.color.rgb = RGBColor(0xC9, 0xC9, 0xD2)
    r.font.name = "Segoe UI"


def footer(doc):
    fp = doc.sections[0].footer.paragraphs[0]
    fp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    r = fp.add_run("Huawei Health · Project 2 · A206211 · LIUYULIN · NORIZAL")
    r.font.size = Pt(8)
    r.font.color.rgb = MUTED
    r.font.name = "Segoe UI"


def base():
    doc = Document()
    s = doc.sections[0]
    s.page_width = Inches(8.27)
    s.page_height = Inches(11.69)
    s.top_margin = Inches(0.65)
    s.bottom_margin = Inches(0.65)
    s.left_margin = Inches(0.7)
    s.right_margin = Inches(0.7)
    style = doc.styles["Normal"]
    style.font.name = "Segoe UI"
    style.font.size = Pt(10.2)
    style.font.color.rgb = BODY
    footer(doc)
    return doc


def table(doc, headers, rows, widths, font=8.3):
    t = doc.add_table(rows=len(rows) + 1, cols=len(headers))
    t.style = "Table Grid"
    margins(t)
    for i, text in enumerate(headers):
        c = t.rows[0].cells[i]
        shade(c, "111114")
        r = c.paragraphs[0].add_run(text)
        r.bold = True
        r.font.size = Pt(8.5)
        r.font.color.rgb = WHITE
        r.font.name = "Segoe UI"
    for ri, values in enumerate(rows, 1):
        for ci, value in enumerate(values):
            c = t.rows[ri].cells[ci]
            if ri % 2 == 0:
                shade(c, "F7F7F9")
            para = c.paragraphs[0]
            para.paragraph_format.space_after = Pt(0)
            r = para.add_run(value)
            r.font.size = Pt(font)
            r.font.color.rgb = INK
            r.font.name = "Segoe UI"
    for row in t.rows:
        for i, width in enumerate(widths):
            row.cells[i].width = Inches(width)
    return t


# =====================================================================
# Project 2 report
# =====================================================================
doc = base()
banner(doc, "HUAWEI HEALTH", "Project 2 · Advanced Data, APIs & Sensor Integration · SDG 3, Malaysia")
p(doc, "Student: LIUYULIN    ·    Matric: A206211    ·    Instructor: NORIZAL",
  9.4, INK, True, before=9, after=7)

heading(doc, "1. SDG theme continuation", 14, 4, 2)
lead(doc, "SDG 3 — Good Health and Well-being (Malaysia). ",
     "Huawei Health continues the Project 1 problem: Malaysian university students are physically "
     "inactive and sleep poorly, and health apps often track only one habit. Project 2 keeps the "
     "same five bottom-bar functions (Today, History, Add, Insights, Profile) but adds four "
     "screens so the flow is now nine screens in total. The new features connect the app to the "
     "real world: Room stores check-ins permanently, Firestore shares a wellness board, Retrofit "
     "loads live air-quality data, and the GPS and accelerometer sensors supply live input. "
     "The extra context helps students make safer outdoor-activity decisions as well as track "
     "their daily habits.")

heading(doc, "2. Expanded UI: 9 screens", 13, 8, 2)
table(
    doc,
    ["#", "Screen", "Route", "Role / Project 2 feature"],
    [
        ("1", "Today", "home", "Dashboard + Live Tools entry points"),
        ("2", "History", "history", "Room-backed list, filters, weekly totals"),
        ("3", "New check-in", "log?type={type}", "Form input; writes to Room"),
        ("4", "Insights", "insights", "Weekly score, chart, goals"),
        ("5", "Profile", "profile", "Name, goals, milestones, reset"),
        ("6", "Detail", "detail/{entryId}", "One record, delete"),
        ("7", "Environment", "environment", "REST API + GPS sensor"),
        ("8", "Movement sensor", "movement", "Accelerometer live values + peaks"),
        ("9", "Community", "community", "Firestore community board + backup"),
    ],
    [0.3, 1.15, 1.3, 3.85],
    8.1,
)
p(doc, "Today’s Live Tools card opens Environment, Movement sensor and Community. The bottom "
       "bar remains five tabs, so the main navigation is uncluttered while the minimum seven-screen "
       "requirement is exceeded.", 9.4, MUTED, italic=True, before=4, after=6)

heading(doc, "3. Four technical pillars", 13, 7, 2)
lead(doc, "Room — local persistence. ",
     "HealthDatabase/DAO/Entity in data/local, wrapped by RoomHealthRepository. The ViewModel "
     "collects the DAO Flow; writes go ViewModel → repository → Room. Check-ins and profile goals "
     "survive app restarts. The screenshot with 42 active minutes remained after force-stop.")
lead(doc, "Firebase Firestore — community and backup. ",
     "CloudRepository.kt contains FirestoreCloudRepository. It reads and writes community_posts, "
     "and backs up every Room entry under users/{androidId}/entries. CommunityScreen shows a local "
     "demo board until app/google-services.json is supplied; the Gradle script then applies the "
     "Google Services plugin automatically. See FIREBASE_SETUP.md and firestore.rules.")
lead(doc, "Retrofit — live internet data. ",
     "AirQuality.kt defines the @GET(\"v1/air-quality\") interface and response models; "
     "AirQualityApiClient sets https://air-quality-api.open-meteo.com/ (free, no key). "
     "EnvironmentScreen shows PM2.5, PM10, NO2, O3, CO, SO2, an approximate US AQI and outdoor "
     "advice. A live test returned 15.5 µg/m³ PM2.5 (AQI ~58, Moderate).")
lead(doc, "Sensors — hardware input. ",
     "EnvironmentScreen uses FusedLocationProviderClient for GPS (with a 4-second timeout and a "
     "Kuala Lumpur fallback). MovementScreen registers a SensorEventListener with SensorManager "
     "for the accelerometer: live X/Y/Z, total acceleration and motion peaks; it can log a "
     "10-minute stretch into Room.")

heading(doc, "4. Architecture and data flow", 13, 7, 2)
p(doc, "MainActivity creates one HealthViewModel through a factory, passing both the Room "
       "repository and the optional Firestore repository. The same ViewModel is passed into the "
       "NavHost. uiState is the existing observable health state; airQuality and communityPosts "
       "are additional mutableStateOf fields. This keeps one shared state object while allowing "
       "the Project 2 screens to react to network and sensor results.", 9.6, BODY, after=5)

heading(doc, "5. Screenshots", 13, 7, 2)
shots = [
    (SHOTS / "01_today_project2.png", "Today + Live Tools"),
    (SHOTS / "02_environment_api.png", "Environment: live API + GPS"),
]
row = doc.add_table(rows=1, cols=2)
no_borders(row)
margins(row, 20, 20, 20, 20)
for i, (path, caption) in enumerate(shots):
    cell = row.rows[0].cells[i]
    cell.width = Inches(3.2)
    para = cell.paragraphs[0]
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    para.add_run().add_picture(str(path), width=Inches(2.75))
    cap = cell.add_paragraph()
    cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = cap.add_run(caption)
    r.font.size = Pt(8)
    r.font.color.rgb = MUTED
    r.font.name = "Segoe UI"
row2 = doc.add_table(rows=1, cols=2)
no_borders(row2)
margins(row2, 100, 20, 20, 20)
for i, (path, caption) in enumerate([
    (SHOTS / "03_movement_sensor.png", "Movement: accelerometer"),
    (SHOTS / "04_community_firestore.png", "Community: Firestore board (local fallback shown)"),
]):
    cell = row2.rows[0].cells[i]
    cell.width = Inches(3.2)
    para = cell.paragraphs[0]
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    para.add_run().add_picture(str(path), width=Inches(2.75))
    cap = cell.add_paragraph()
    cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = cap.add_run(caption)
    r.font.size = Pt(8)
    r.font.color.rgb = MUTED
    r.font.name = "Segoe UI"

heading(doc, "6. Testing and results", 13, 8, 2)
for text in [
    "Debug APK assembled with AGP 8.5.2, Kotlin 1.9.24, KSP Room, compileSdk 34.",
    "11 JVM unit tests passed (Room repository writes, add/delete, goals, profile name, PM2.5 → AQI).",
    "Live API verified on the emulator: PM2.5 15.5 µg/m³, AQI 58 (Moderate), pollutants populated.",
    "Accelerometer verified: stationary total acceleration 9.81 m/s²; live X/Y/Z values.",
    "Room persistence verified: a 10-minute sensor stretch raised Today to 42 active minutes and remained after restart.",
    "Firestore code is included; live cloud writes require the student's own app/google-services.json, explained in FIREBASE_SETUP.md.",
]:
    bullet(doc, text)

heading(doc, "7. Lessons learned", 13, 7, 2)
p(doc, "The biggest change was moving from a single in-memory ViewModel to layered data sources. "
       "Room taught me to map entity rows to domain models and to observe a Flow instead of copying "
       "lists. Retrofit required handling null fields and network errors so the UI stays usable. "
       "The sensor screens introduced lifecycle issues: listeners must be registered and removed in "
       "DisposableEffect, and GPS needs permission plus a timeout/fallback. Firestore also showed "
       "that cloud services need project configuration and security rules; keeping a local fallback "
       "let the rest of the app remain testable. Overall, Project 2 made the app more realistic "
       "while keeping the same SDG 3 mission and the same shared HealthViewModel.", 9.7, BODY, after=4)

p(doc, "VSR script: VSR_SCRIPT_Project2.md  ·  Setup: FIREBASE_SETUP.md  ·  Naming: A206211_LIUYULIN_NORIZAL_Project2",
  8.2, MUTED, italic=True, before=7, after=0)
out_report = ROOT / "A206211_LIUYULIN_NORIZAL_Project2_Report.docx"
doc.save(out_report)
print("saved", out_report)


# =====================================================================
# VSR script DOCX (from the markdown content, English)
# =====================================================================
doc = base()
banner(doc, "HUAWEI HEALTH", "Project 2 VSR Script · Maximum 3 Minutes · English")
p(doc, "Student: LIUYULIN  ·  Matric: A206211  ·  Instructor: NORIZAL  ·  SDG 3, Malaysia",
  9.4, INK, True, before=9, after=7)

heading(doc, "Timed script and screen actions", 12, 4, 2)
script = [
    ("0:00–0:25", "Today; HUAWEI HEALTH visible at the top.",
     "\u201cGood morning. This is Huawei Health, my Project Two continuation of SDG 3, Good Health and "
     "Well-being in Malaysia. Many university students are inactive and sleep poorly, and health apps "
     "often track only one habit. Huawei Health brings movement, sleep, food and weight into one simple "
     "daily picture.\u201d"),
    ("0:25–0:50", "Point to the 5 bottom tabs and the Live Tools card.",
     "\u201cProject Two upgrades the app with four technical pillars: Room for local persistence, Firebase "
     "Firestore for community data and backup, a Retrofit REST API for live air quality, and hardware "
     "sensors. The app now has nine screens: five bottom tabs, detail, Environment, Movement sensor and "
     "Community.\u201d"),
    ("0:50–1:30", "History → Detail → Back; Add; Insights; Profile.",
     "\u201cHere is the expanded flow. Today is the dashboard, History lists every check-in, Add is the "
     "form, Insights shows the weekly score and Profile stores my goals. Opening a record shows Detail. "
     "From Today I can also open the three new Project Two screens.\u201d"),
    ("1:30–2:00", "Environment refresh; Movement sensor → Start sensor; move phone.",
     "\u201cOn Environment, the app reads the live Open-Meteo Air Quality API through Retrofit and shows "
     "PM2.5, PM10, NO2, ozone and an estimated AQI. The location comes from GPS; if permission is denied, "
     "it falls back to Kuala Lumpur. On Movement sensor, the accelerometer gives live X, Y and Z values "
     "and counts motion peaks.\u201d"),
    ("2:00–2:30", "Log a 10-min stretch; back to Today; Community screen.",
     "\u201cA check-in is saved in Room. If I log a stretch from the sensor screen, the activity total "
     "changes on Today and survives an app restart. The Community screen sends a wellness pledge to "
     "Firebase Firestore and can back up all Room check-ins.\u201d"),
    ("2:30–3:00", "Android Studio: AirQuality.kt, MovementScreen.kt, HealthDatabase.kt.",
     "\u201cIn code, AirQualityApi is the Retrofit interface; AirQualityApiClient sets the Open-Meteo "
     "URL. MovementScreen registers a SensorEventListener with SensorManager. HealthDatabase and DAO "
     "are the Room layer, while FirestoreCloudRepository implements community posts and backup. That is "
     "Huawei Health: nine screens, one ViewModel, Room, Retrofit, Firestore and two sensors, serving SDG 3.\u201d"),
]
t = doc.add_table(rows=len(script) + 1, cols=3)
t.style = "Table Grid"
margins(t, 50, 50, 65, 65)
for i, text in enumerate(["Time", "On screen", "Voiceover"]):
    c = t.rows[0].cells[i]
    shade(c, "111114")
    r = c.paragraphs[0].add_run(text)
    r.bold = True
    r.font.size = Pt(8.3)
    r.font.color.rgb = WHITE
    r.font.name = "Segoe UI"
for ri, values in enumerate(script, 1):
    trPr = t.rows[ri]._tr.get_or_add_trPr()
    trPr.append(OxmlElement("w:cantSplit"))
    for ci, value in enumerate(values):
        c = t.rows[ri].cells[ci]
        if ri % 2 == 0:
            shade(c, "F7F7F9")
        para = c.paragraphs[0]
        para.paragraph_format.space_after = Pt(0)
        para.paragraph_format.line_spacing = 1.04
        r = para.add_run(value)
        r.font.size = Pt(7.8)
        r.font.color.rgb = INK
        r.font.name = "Segoe UI"
for row in t.rows:
    row.cells[0].width = Inches(0.7)
    row.cells[1].width = Inches(1.95)
    row.cells[2].width = Inches(3.95)

heading(doc, "Files to show in the code section", 11, 8, 2)
for text in [
    "data/AirQuality.kt — @GET(\"v1/air-quality\") and response models",
    "data/CloudRepository.kt — Firestore community + backup",
    "data/local/HealthDatabase.kt — Room database",
    "ui/screens/MovementScreen.kt — accelerometer SensorEventListener",
    "viewmodel/HealthViewModel.kt — uiState, airQuality, communityPosts",
]:
    bullet(doc, text)

p(doc, "If Firestore is not configured yet, say: \u201cThis build shows the local demo board; adding "
       "google-services.json activates the same Firestore code.\u201d  Do not claim live cloud data "
       "unless the status says Live from Firestore.", 8.5, MUTED, italic=True, before=6, after=0)

out_vsr = ROOT / "A206211_LIUYULIN_NORIZAL_Project2_VSR_Script.docx"
doc.save(out_vsr)
print("saved", out_vsr)
