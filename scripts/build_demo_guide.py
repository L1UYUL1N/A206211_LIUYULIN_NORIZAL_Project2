from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ROOT = Path(r"E:\TTTM2213\A206211_LIUYULIN_NORIZAL_Project2")
INK = RGBColor(0x11, 0x11, 0x14)
BODY = RGBColor(0x33, 0x33, 0x38)
MUTED = RGBColor(0x6B, 0x6B, 0x74)
ORANGE = RGBColor(0xE8, 0x62, 0x24)
MINT = RGBColor(0x1F, 0x9E, 0x76)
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


def margins(table, top=40, bottom=40, left=60, right=60):
    tblPr = table._tbl.tblPr
    mar = OxmlElement("w:tblCellMar")
    for side, value in (("top", top), ("left", left), ("bottom", bottom), ("right", right)):
        node = OxmlElement(f"w:{side}")
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")
        mar.append(node)
    tblPr.append(mar)


def p(doc, text="", size=9.6, color=BODY, bold=False, italic=False,
      before=0, after=4, line=1.12, align=None):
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


def heading(doc, text, size=11.5, before=5, after=1):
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
    para.paragraph_format.space_after = Pt(1)
    para.paragraph_format.line_spacing = 1.08
    r = para.add_run(text)
    r.font.size = Pt(9.0)
    r.font.color.rgb = BODY
    r.font.name = "Segoe UI"


def table(doc, headers, rows, widths, font=7.6):
    t = doc.add_table(rows=len(rows) + 1, cols=len(headers))
    t.style = "Table Grid"
    margins(t, 30, 30, 50, 50)
    for i, text in enumerate(headers):
        c = t.rows[0].cells[i]
        shade(c, "111114")
        r = c.paragraphs[0].add_run(text)
        r.bold = True
        r.font.size = Pt(7.9)
        r.font.color.rgb = WHITE
        r.font.name = "Segoe UI"
    for ri, values in enumerate(rows, 1):
        for ci, value in enumerate(values):
            c = t.rows[ri].cells[ci]
            if ri % 2 == 0:
                shade(c, "F7F7F9")
            para = c.paragraphs[0]
            para.paragraph_format.space_after = Pt(0)
            para.paragraph_format.line_spacing = 1.05
            r = para.add_run(value)
            r.font.size = Pt(font)
            r.font.color.rgb = INK
            r.font.name = "Segoe UI"
    for row in t.rows:
        for i, width in enumerate(widths):
            row.cells[i].width = Inches(width)
    return t


doc = Document()
s = doc.sections[0]
s.page_width = Inches(8.27)
s.page_height = Inches(11.69)
s.top_margin = Inches(0.5)
s.bottom_margin = Inches(0.5)
s.left_margin = Inches(0.65)
s.right_margin = Inches(0.65)
style = doc.styles["Normal"]
style.font.name = "Segoe UI"
style.font.size = Pt(9.6)
style.font.color.rgb = BODY

# Banner
banner = doc.add_table(rows=1, cols=1)
no_borders(banner)
c = banner.rows[0].cells[0]
shade(c, "111114")
cp = c.paragraphs[0]
cp.paragraph_format.space_before = Pt(8)
cp.paragraph_format.space_after = Pt(1)
r = cp.add_run("HUAWEI HEALTH")
r.bold = True
r.font.size = Pt(21)
r.font.color.rgb = WHITE
r.font.name = "Segoe UI"
cp2 = c.add_paragraph()
cp2.paragraph_format.space_after = Pt(7)
r = cp2.add_run("Project 2 · Quick Demo Guide · 9 screens · 3 minutes")
r.font.size = Pt(9.4)
r.font.color.rgb = RGBColor(0xC9, 0xC9, 0xD2)
r.font.name = "Segoe UI"

p(doc, "Student: LIUYULIN   ·   Matric: A206211   ·   Instructor: NORIZAL   ·   SDG 3, Malaysia",
  8.8, INK, True, before=7, after=5)

# Opening
heading(doc, "30-second opening")
p(doc, "“Good morning. Huawei Health is my SDG 3 app for Malaysian university students. "
       "Project 1 helped students log movement, sleep, meals and weight. Project 2 makes it persistent "
       "and connected: Room stores data locally, Firestore supports a community board and backup, "
       "Retrofit loads live air quality, and the GPS and accelerometer sensors add live input. "
       "The app now has nine screens with the same five bottom tabs.”", 8.8, BODY, after=4)

# What is new
heading(doc, "What is new in Project 2")
table(
    doc,
    ["Pillar", "Implementation", "One-line explanation"],
    [
        ("Local persistence", "Room: HealthDatabase, HealthEntryDao, RoomHealthRepository",
         "Check-ins and profile goals survive app restarts."),
        ("Cloud", "Firestore: FirestoreCloudRepository, CommunityScreen",
         "Community wellness board + backup of Room entries; local demo fallback until google-services.json is added."),
        ("Web API", "Retrofit: AirQualityApi + Open-Meteo Air Quality API",
         "Live PM2.5, PM10, NO2, O3 and estimated AQI; no API key."),
        ("Sensors", "GPS (FusedLocationProviderClient) + Accelerometer (SensorManager)",
         "GPS supplies API coordinates; Movement screen shows live X/Y/Z and motion peaks."),
        ("UI expansion", "5 bottom tabs + Detail + Environment + Movement + Community",
         "9 screens, exceeding the minimum of 7; Live Tools card on Today opens the new tools."),
    ],
    [1.15, 2.25, 3.25],
    7.9,
)

# Screen map
heading(doc, "Screen map")
table(
    doc,
    ["#", "Screen", "How to open", "What to show"],
    [
        ("1", "Today", "Bottom tab", "Dashboard + Live Tools · Project 2 card"),
        ("2", "History", "Bottom tab", "Room-backed list and filters"),
        ("3", "Add", "Bottom tab", "New check-in form → Save → Detail"),
        ("4", "Insights", "Bottom tab", "Weekly score, chart, goals"),
        ("5", "Profile", "Bottom tab", "LIUYULIN, A206211, Instructor NORIZAL"),
        ("6", "Detail", "Tap a History/recent row", "Single record; delete"),
        ("7", "Environment", "Today → Live Tools → Environment", "Live API + GPS sensor"),
        ("8", "Movement", "Today → Live Tools → Movement sensor", "Accelerometer values/peaks"),
        ("9", "Community", "Today → Live Tools → Community & cloud", "Firestore board + backup"),
    ],
    [0.28, 1.0, 2.0, 3.37],
    7.3,
)

# Demo flow
heading(doc, "3-minute demo flow")
table(
    doc,
    ["Time", "Tap / show", "Say"],
    [
        ("0:00–0:30", "Today; point to HUAWEI HEALTH and 5 bottom tabs.",
         "Opening sentence above; explain 9 screens and four new pillars."),
        ("0:30–1:05", "History → Detail → Back; Add; Insights; Profile.",
         "Five original tabs still work; Detail is the 6th screen; Project 2 adds three more."),
        ("1:05–1:40", "Today → Environment → Refresh; back → Movement → Start sensor.",
         "Retrofit + Open-Meteo live data; GPS permission/fallback; accelerometer X/Y/Z and peaks."),
        ("1:40–2:15", "Movement → Log a 10-min stretch → Back to Today; show 42 min; History; Community.",
         "Room persistence: data survives restart; Community shows Firestore board (or local fallback)."),
        ("2:15–2:50", "Android Studio: AirQuality.kt, MovementScreen.kt, HealthDatabase.kt, CloudRepository.kt.",
         "Explain the four files and one HealthViewModel."),
        ("2:50–3:00", "Close on Today/Profile.",
         "“Nine screens, one ViewModel, Room, Retrofit, Firestore and two sensors, serving SDG 3.”"),
    ],
    [0.62, 3.15, 2.88],
    7.2,
)

# Page 2
doc.add_page_break()
heading(doc, "Code to show (point at these, do not scroll randomly)", 11.5, 0, 2)
table(
    doc,
    ["File", "What it proves", "What to say"],
    [
        ("data/AirQuality.kt", "Retrofit interface @GET(\"v1/air-quality\"); Gson models; PM2.5→AQI.",
         "“This is my API interface; Retrofit turns JSON into AirQualityResponse.”"),
        ("data/AirQualityApiClient.kt", "Retrofit + Gson base URL.",
         "“This is the singleton client for Open-Meteo.”"),
        ("ui/screens/EnvironmentScreen.kt", "FusedLocationProviderClient + permission + timeout fallback.",
         "“GPS is the sensor; if unavailable, I fall back to Kuala Lumpur.”"),
        ("ui/screens/MovementScreen.kt", "SensorManager + SensorEventListener (accelerometer).",
         "“I register the listener in DisposableEffect and remove it on dispose.”"),
        ("data/local/HealthDatabase.kt", "RoomDatabase singleton; DAO/Entity.",
         "“Room stores health_entries and user profile; the DAO returns a Flow.”"),
        ("data/CloudRepository.kt", "FirestoreCloudRepository: community_posts + users/{id}/entries.",
         "“This is my Firestore community and backup code.”"),
        ("viewmodel/HealthViewModel.kt", "uiState, airQuality, communityPosts; repository Flow.",
         "“One ViewModel manages shared state; Room/API/Firestore update it.”"),
    ],
    [1.3, 2.65, 2.7],
    7.5,
)

heading(doc, "Likely teacher questions")
table(
    doc,
    ["Question", "Answer in one line"],
    [
        ("Why Room?", "Offline persistence: Room + DAO Flow; RoomHealthRepository maps rows to UI models; data survives app restart."),
        ("How does ViewModel connect to Room?", "MainActivity creates one ViewModel via factory; repository is injected; Flow updates uiState; writes go ViewModel → repository → Room."),
        ("What API do you use?", "Open-Meteo Air Quality via Retrofit/Gson; GET v1/air-quality; no API key; shows PM2.5, PM10, NO2, O3, CO, SO2 and AQI."),
        ("What sensor is used?", "Accelerometer in MovementScreen (no permission); GPS in EnvironmentScreen (runtime permission; fallback to Kuala Lumpur)."),
        ("What does Firestore store?", "community_posts (author/title/note/createdAt) and users/{androidId}/entries backup + profile."),
        ("Is Firestore live now?", "Code is complete. Add app/google-services.json (package com.huaweihealth.app) and Firestore rules; the build applies the plugin automatically. Without it, Community shows local demo mode."),
        ("How are 9 screens reached?", "4 new screens: Environment, Movement, Community via Live Tools; Detail via rows; 5 bottom tabs remain."),
        ("What is shared state?", "One HealthViewModel; uiState (Room/profile), airQuality (API), communityPosts (cloud/demo); all screens observe the same instance."),
    ],
    [1.55, 5.1],
    7.8,
)

heading(doc, "Live code changes you can make on the spot")
for text in [
    "Motion threshold: MovementScreen.kt — change 12.5f to 14.0f and rebuild (counts fewer peaks).",
    "API fields: AirQuality.kt — edit the default current = \"pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,ozone,sulphur_dioxide\".",
    "API base URL: AirQualityApiClient.kt — change BASE_URL (must end with /).",
    "Firestore collection: CloudRepository.kt — change COLLECTION = \"community_posts\" (create/use the same collection in Firebase).",
    "AQI bands: AirQuality.kt — edit the when branches in pm25ToUsAqi / aqiCategory.",
    "Screen route: HuaweiHealthApp.kt — add a route in Routes and a composable(Routes.X) NavHost entry.",
]:
    bullet(doc, text)

heading(doc, "Before the demo")
for text in [
    "Install the latest APK / run from Android Studio; confirm HUAWEI HEALTH at the top of Today.",
    "Grant location permission once; optionally set emulator location with adb emu geo fix 101.6869 3.1390.",
    "Open Environment once so live data is cached; test Refresh with internet.",
    "Open Movement, Start sensor, move the phone; Log a 10-min stretch and confirm Today shows 42 min.",
    "For live cloud: add app/google-services.json, create Firestore and apply firestore.rules; otherwise explain local demo mode.",
    "Keep Android Studio open at HealthViewModel.kt, AirQuality.kt, MovementScreen.kt and HealthDatabase.kt.",
]:
    bullet(doc, text)

# Callout note
note = doc.add_table(rows=1, cols=1)
no_borders(note)
margins(note, 70, 70, 100, 100)
nc = note.rows[0].cells[0]
shade(nc, "FFF1E9")
np = nc.paragraphs[0]
np.paragraph_format.space_after = Pt(0)
r = np.add_run("Key demo evidence: ")
r.bold = True
r.font.size = Pt(8.8)
r.font.color.rgb = ORANGE
r.font.name = "Segoe UI"
r = np.add_run("Room persistence (42 min after restart) · live API 15.5 µg/m³ PM2.5 / AQI 58 · "
               "accelerometer 9.81 m/s² · 11 unit tests passed. "
               "These are the numbers to quote if you need concrete proof.")
r.font.size = Pt(8.8)
r.font.color.rgb = INK
r.font.name = "Segoe UI"

p(doc, "Project: A206211_LIUYULIN_NORIZAL_Project2  ·  APK: A206211_LIUYULIN_NORIZAL_Project2.apk  ·  "
       "SDG 3 — Good Health and Well-being (Malaysia)", 7.8, MUTED, italic=True, before=7, after=0)

out = ROOT / "A206211_LIUYULIN_NORIZAL_Project2_Demo_Guide.docx"
doc.save(out)
print("saved", out)
